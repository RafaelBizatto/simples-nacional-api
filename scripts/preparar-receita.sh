#!/usr/bin/env bash
# Baixa a calculadora da Receita em versões fixas, gera o banco SQLite pelas migrations e empacota o JAR.
set -euo pipefail

SIMPLES_COMMIT=a926d5a76095ac0295a6612a9a54db7ffead2396
REGULAR_COMMIT=0d4b073da96db8d015e50736d1552bbc7623224e

cd "$(dirname "$0")/.."
raiz="$PWD/.receita"

if [[ -z "${JAVA25_HOME:-}" ]]; then
  for candidato in /opt/homebrew/opt/openjdk@25/libexec/openjdk.jdk/Contents/Home /usr/lib/jvm/*25*; do
    if [[ -x "$candidato/bin/javac" ]]; then JAVA25_HOME="$candidato"; break; fi
  done
fi
[[ -x "${JAVA25_HOME:-}/bin/javac" ]] || { echo "JDK 25 não encontrado. Defina JAVA25_HOME." >&2; exit 1; }

baixar() {
  local repo="$1" commit="$2" destino="$raiz/$1"
  if [[ ! -d "$destino/.git" ]]; then
    git init -q "$destino"
    git -C "$destino" remote add origin "https://github.com/ReceitaFederal/$repo.git"
  fi
  git -C "$destino" fetch -q --depth 1 origin "$commit"
  git -C "$destino" checkout -q --force "$commit"
}

baixar calculadora-rtc-simples-nacional "$SIMPLES_COMMIT" &
simples=$!
baixar calculadora-rtc-regime-regular "$REGULAR_COMMIT" &
regular=$!
wait "$simples"
wait "$regular"

projeto="$raiz/calculadora-rtc-simples-nacional"
rm -rf "$projeto/flyway" "$projeto/calculadora"
cp -R "$raiz/calculadora-rtc-regime-regular/flyway" "$projeto/flyway"
mkdir -p "$projeto/calculadora/db" "$raiz/build"

cd "$projeto"
JAVA_HOME="$JAVA25_HOME" mvn -B -ntp clean flyway:migrate package \
  -Dflyway.configFiles=./flyway/flyway-pro.conf -DskipTests

cp target/api-simples-nacional.jar calculadora/db/calculadora-pro.db "$raiz/build/"
echo "Pronto: $raiz/build"
