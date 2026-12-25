# simples-nacional-api

API em Java que calcula quanto de **CBS** e **IBS** uma empresa do **Simples Nacional** deve em cada nota.
A conta é feita pela
[calculadora oficial da Receita Federal](https://github.com/ReceitaFederal/calculadora-rtc-simples-nacional),
que roda junto, na sua máquina.

## O problema

A Reforma Tributária do Consumo (LC 214/2025) criou dois tributos: a CBS, federal, e o IBS, de estados e
municípios. A Receita publicou uma calculadora aberta para eles, mas usá-la direto exige gerar o banco, compilar
o projeto com Java 25 e conhecer detalhes da resposta. O principal: ela devolve sucesso (HTTP 200) mesmo quando
algum item da nota não foi calculado.

Este projeto cuida dessa parte e entrega uma API menor, com erros previsíveis.

| Quem | Faz o quê |
|---|---|
| Este projeto | Recebe a nota, valida o básico, chama a calculadora, aponta itens sem cálculo e padroniza erros |
| Calculadora da Receita | Aplica as regras fiscais e faz a conta |
| Banco SQLite da Receita | Guarda atividades, classificações e vigências usadas na conta |

Nenhuma regra fiscal foi reescrita aqui.

## Como funciona

```mermaid
sequenceDiagram
    participant V as Seu sistema
    participant A as API (este projeto)
    participant R as Calculadora da Receita
    participant B as SQLite (somente leitura)
    V->>A: POST /calculos
    A->>A: valida campos obrigatórios
    A->>R: envia a operação
    R->>B: consulta regras da data
    R-->>A: resultado por item
    A->>A: separa itens sem cálculo
    A-->>V: tributos, totais e calculoCompleto
```

### Fluxo 1: calcular os tributos de uma nota

`POST /calculos`

Você envia a data, o tipo do documento, o regime da empresa, as alíquotas efetivas e os itens.

```bash
curl -H 'Content-Type: application/json' \
  -d @src/test/resources/json/requests/calculation-request.json \
  http://127.0.0.1:8080/api/v1/simples-nacional/calculos
```

Para uma venda de R$ 1.000,00 no Anexo I, com CBS de 1,1612% e IBS de 0,0129%, a resposta (resumida) é:

```json
{
  "calculoCompleto": true,
  "itensNaoCalculados": [],
  "itens": [
    {
      "nObj": 1,
      "estadoItem": "CALCULADO",
      "tribCalc": { "vBC": "1000.00", "vCBSSN": "11.61", "vIBSSN": "0.13", "totalItem": "11.74" }
    }
  ],
  "total": { "vCBSSNtot": "11.61", "vIBSSNtot": "0.13", "totalTributos": "11.74" }
}
```

A resposta completa também traz a memória de cálculo em texto e a regra que escolheu cada alíquota.

### Fluxo 2: consultar as atividades do Simples

`GET /atividades?data=2027-03-15` lista as atividades vigentes na data. `GET /atividades/09?data=2027-03-15`
busca uma só.

Serve para descobrir o código que vai em `cAtivSN` no cálculo, o anexo de cada atividade e em quais documentos
ela é aceita. Filtros opcionais da lista: `anexos`, `tpDoc` e `cClassTrib`.

### Fluxo 3: preparar a calculadora e o banco

`make receita` baixa os dois repositórios da Receita em commits fixos, cria o SQLite rodando só as migrations
oficiais e empacota a calculadora. Não há dump nem carga manual de dados.

### Fluxo 4: subir o ambiente local

`make subir` usa Terraform com o provider Docker para criar 2 redes, 2 imagens e 2 containers.

- A API atende só em `127.0.0.1`. A calculadora não publica porta.
- Os containers não têm saída para a internet.
- Não usa AWS nem outra nuvem. O estado do Terraform fica em arquivo local.

## O que vem da Receita

Este repositório não contém código da Receita. `make receita` baixa os projetos dela, e eles são usados sem alteração:

| Repositório da Receita | O que é usado |
|---|---|
| [calculadora-rtc-simples-nacional](https://github.com/ReceitaFederal/calculadora-rtc-simples-nacional) | A aplicação inteira, em container próprio. É ela que faz a conta |
| [calculadora-rtc-regime-regular](https://github.com/ReceitaFederal/calculadora-rtc-regime-regular) | Só a pasta `flyway/`, com as migrations que criam o banco |

Da calculadora, a API chama três endpoints: cálculo não assistido, lista de atividades e busca de atividade.
Os nomes dos campos seguem o contrato dela, e as alíquotas do JSON de exemplo vieram dos testes dela.

O restante foi feito aqui: a API, o tratamento de erros, o aviso de itens sem cálculo, os testes, o script de
preparação, os Dockerfiles e o Terraform.

## Como rodar

Requisitos: JDK 21, JDK 25 (só para compilar a calculadora), Maven, Docker, Terraform 1.9+ e `make`.
A internet é usada só na preparação, para baixar código, dependências e imagens.

```bash
make receita    # uma vez, ou ao atualizar a calculadora
make subir      # confirme com "yes"
make derrubar   # remove tudo o que o Terraform criou
```

Rode os comandos na pasta do projeto. Se o JDK 25 não for encontrado, defina `JAVA25_HOME`.

## Cuidados ao integrar

- **Confira `calculoCompleto`, não só o HTTP 200.** Itens sem cálculo aparecem em `itensNaoCalculados`, com o
  motivo em `motivoEstado` ou `erros`.
- **As alíquotas efetivas são entrada.** A calculadora não as apura pela receita dos últimos 12 meses (RBT12).
  Elas vêm do PGDAS-D e vão em `aliquotasEfetivas`.
- **O resultado não substitui a apuração oficial** feita no PGDAS-D.
- **Nada é gravado.** A API não guarda as notas nem os resultados.
- **Não há autenticação.** O projeto foi feito para uso local; não o exponha na rede como está.

| Status | Quando |
|---|---|
| 400 | Campo obrigatório ausente ou JSON inválido |
| 404 | Atividade não existe na data |
| 422 | A Receita recusou a operação (lista em `errors`) |
| 502 | Resposta inesperada da calculadora |
| 503 | Calculadora fora do ar |

## Principais campos

Os nomes seguem o leiaute oficial dos documentos fiscais.

| Campo | Significado |
|---|---|
| `tpDoc` | Tipo do documento: `55` NF-e, `65` NFC-e, `91` NFS-e, entre outros |
| `CRT` | Regime da empresa em NF-e e NFC-e: `1` é Simples Nacional |
| `opSimpNac` | Situação no Simples em NFS-e: `3` é ME ou EPP optante |
| `cAtivSN` | Código da atividade no Simples (Fluxo 2) |
| `cClassTrib` | Classificação tributária do item |
| `ncm` / `nbs` | Código do produto / do serviço. Use um ou outro |
| `vBC` | Base de cálculo |
| `vCBSSN` / `vIBSSN` | Valor de CBS / de IBS |

## Estrutura do código

```text
application/  controllers e tratamento de erros HTTP
domain/       usecases (um por classe), dto, clients, enumerations, exceptions
infra/        cliente Feign da Receita, decoder de erros e configuração
```

## Testes

`make testar` roda os testes unitários e falha se a cobertura de linhas ou branches ficar abaixo de 90%.
O relatório fica em `target/site/jacoco/index.html`.

## Atualizar a calculadora

Troque `SIMPLES_COMMIT` e `REGULAR_COMMIT` em `scripts/preparar-receita.sh` e rode `make receita subir`.

## Licença

[MIT](LICENSE). Os projetos da Receita também são MIT, com direitos da Receita Federal do Brasil.

Projeto pessoal, sem vínculo com a Receita Federal.
