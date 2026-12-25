package com.bizatto.infra.clients.receita;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import com.bizatto.domain.clients.receita.ReceitaCalculationRequest;
import com.bizatto.domain.clients.receita.ReceitaCalculationResponse;
import com.bizatto.infra.configuration.ReceitaClientConfiguration;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(
    contextId = "receita",
    value = "receita",
    url = "${integration.receita.endpoint}",
    configuration = ReceitaClientConfiguration.class)
public interface ReceitaClient {

  @PostMapping(
      path = "/calculadora/observabilidade/simples-nacional/nao-assistido",
      consumes = APPLICATION_JSON_VALUE,
      produces = APPLICATION_JSON_VALUE)
  ReceitaCalculationResponse calculate(@RequestBody ReceitaCalculationRequest request);
}
