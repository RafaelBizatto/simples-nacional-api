.PHONY: testar empacotar

testar:
	mvn verify

empacotar:
	mvn package -DskipTests
