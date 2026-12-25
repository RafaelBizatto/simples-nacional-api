locals {
  raiz = abspath("${path.module}/../..")

  arquivos_api     = ["target/simples-nacional-api.jar", "infra/docker/api.Dockerfile"]
  arquivos_receita = [".receita/build/api-simples-nacional.jar", ".receita/build/calculadora-pro.db", "infra/docker/receita.Dockerfile"]

  # As imagens JRE nem sempre trazem curl ou wget; o bash sempre está presente.
  checar_saude = "exec 3<>/dev/tcp/127.0.0.1/%s && printf 'GET %s HTTP/1.0\\r\\nHost: localhost\\r\\n\\r\\n' >&3 && grep -q '\"UP\"' <&3"
}

# Rede sem saída para a internet: a calculadora só conversa com a API.
resource "docker_network" "interna" {
  name     = "simples-nacional-interna"
  internal = true
}

# Rede usada apenas para publicar a porta da API em 127.0.0.1. Sem masquerade, não há saída para a internet.
resource "docker_network" "borda" {
  name = "simples-nacional-borda"

  options = {
    "com.docker.network.bridge.enable_ip_masquerade" = "false"
  }
}

resource "docker_image" "receita" {
  name = "simples-nacional-receita:local"

  build {
    context    = local.raiz
    dockerfile = "infra/docker/receita.Dockerfile"
  }

  triggers = { for arquivo in local.arquivos_receita : arquivo => filesha256("${local.raiz}/${arquivo}") }
}

resource "docker_image" "api" {
  name = "simples-nacional-api:local"

  build {
    context    = local.raiz
    dockerfile = "infra/docker/api.Dockerfile"
  }

  triggers = { for arquivo in local.arquivos_api : arquivo => filesha256("${local.raiz}/${arquivo}") }
}

resource "docker_container" "receita" {
  name         = "simples-nacional-receita"
  image        = docker_image.receita.image_id
  memory       = 768
  memory_swap  = 1536
  restart      = "unless-stopped"
  wait         = true
  wait_timeout = 180

  env = [
    "SPRING_PROFILES_ACTIVE=offline",
    # Por padrão a calculadora consulta a versão online da Receita; aqui ela consulta a si mesma.
    "VERSAO_URL=http://localhost:8082/api/versao",
  ]

  networks_advanced {
    name    = docker_network.interna.id
    aliases = ["receita"]
  }

  healthcheck {
    test         = ["CMD", "bash", "-c", format(local.checar_saude, "9103", "/health")]
    interval     = "5s"
    timeout      = "3s"
    start_period = "1m0s"
    retries      = 12
  }
}

resource "docker_container" "api" {
  name         = "simples-nacional-api"
  image        = docker_image.api.image_id
  memory       = 512
  memory_swap  = 1024
  restart      = "unless-stopped"
  wait         = true
  wait_timeout = 120
  depends_on   = [docker_container.receita]

  env = [
    "SERVER_ADDRESS=0.0.0.0",
    "RECEITA_ENDPOINT=http://receita:8082/api",
  ]

  networks_advanced {
    name = docker_network.borda.id
  }

  networks_advanced {
    name = docker_network.interna.id
  }

  ports {
    internal = 8080
    external = var.porta_api
    ip       = "127.0.0.1"
  }

  healthcheck {
    test         = ["CMD", "bash", "-c", format(local.checar_saude, "8080", "/actuator/health")]
    interval     = "5s"
    timeout      = "3s"
    start_period = "40s"
    retries      = 12
  }
}
