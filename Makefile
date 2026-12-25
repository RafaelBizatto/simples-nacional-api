TF := terraform -chdir=infra/terraform
export TF_VAR_docker_host ?= $(or $(DOCKER_HOST),$(shell docker context inspect --format '{{.Endpoints.docker.Host}}'))

.PHONY: testar empacotar receita subir derrubar

testar:
	mvn verify

empacotar:
	mvn package -DskipTests

receita:
	./scripts/preparar-receita.sh

subir: empacotar
	$(TF) init
	$(TF) apply

derrubar:
	$(TF) destroy
