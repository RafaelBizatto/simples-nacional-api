.PHONY: testar empacotar receita

testar:
	mvn verify

empacotar:
	mvn package -DskipTests

receita:
	./scripts/preparar-receita.sh
