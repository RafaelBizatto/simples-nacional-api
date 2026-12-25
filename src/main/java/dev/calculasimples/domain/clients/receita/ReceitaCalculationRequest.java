package dev.calculasimples.domain.clients.receita;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import dev.calculasimples.domain.dto.CalculationRequest;

public record ReceitaCalculationRequest(
    String versao, @JsonUnwrapped CalculationRequest operacao) {

  private static final String PAYLOAD_VERSION = "3.0.0";

  public static ReceitaCalculationRequest of(CalculationRequest request) {
    return new ReceitaCalculationRequest(PAYLOAD_VERSION, request);
  }
}
