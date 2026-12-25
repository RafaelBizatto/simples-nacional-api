package dev.calculasimples.infra.clients.receita;

import static org.springframework.format.annotation.DateTimeFormat.ISO.DATE;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

import dev.calculasimples.domain.clients.receita.ReceitaCalculationRequest;
import dev.calculasimples.domain.clients.receita.ReceitaCalculationResponse;
import dev.calculasimples.domain.dto.Activity;
import dev.calculasimples.infra.configuration.ReceitaClientConfiguration;
import java.time.LocalDate;
import java.util.List;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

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

  @GetMapping(
      path = "/calculadora/simples-nacional/atividades",
      produces = APPLICATION_JSON_VALUE)
  List<Activity> listActivities(
      @RequestParam("data") @DateTimeFormat(iso = DATE) LocalDate date,
      @RequestParam(name = "anexos", required = false) List<String> annexes,
      @RequestParam(name = "tpDoc", required = false) String documentType,
      @RequestParam(name = "cClassTrib", required = false) String taxClassification);

  @GetMapping(
      path = "/calculadora/simples-nacional/atividades/{codigo}",
      produces = APPLICATION_JSON_VALUE)
  Activity findActivity(
      @PathVariable("codigo") String code,
      @RequestParam("data") @DateTimeFormat(iso = DATE) LocalDate date);
}
