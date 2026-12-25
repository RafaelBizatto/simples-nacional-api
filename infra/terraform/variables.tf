variable "docker_host" {
  description = "Socket do Docker local. O Makefile preenche com o contexto Docker ativo."
  type        = string
  default     = "unix:///var/run/docker.sock"

  validation {
    condition     = startswith(var.docker_host, "unix://")
    error_message = "Só é permitido Docker local: docker_host precisa começar com unix://."
  }
}

variable "porta_api" {
  description = "Porta da API em 127.0.0.1."
  type        = number
  default     = 8080
}
