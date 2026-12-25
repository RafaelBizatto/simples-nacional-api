terraform {
  required_version = ">= 1.9"

  # Estado em arquivo local: nada é enviado para fora da máquina.
  backend "local" {}

  required_providers {
    docker = {
      source  = "kreuzwerker/docker"
      version = "~> 3.6"
    }
  }
}

provider "docker" {
  host = var.docker_host
}
