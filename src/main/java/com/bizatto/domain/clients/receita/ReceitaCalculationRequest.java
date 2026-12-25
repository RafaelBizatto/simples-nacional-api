package com.bizatto.domain.clients.receita;

import com.bizatto.domain.dto.CalculationRequest;
import com.fasterxml.jackson.annotation.JsonUnwrapped;

public record ReceitaCalculationRequest(
    String versao, @JsonUnwrapped CalculationRequest operacao) {

  private static final String PAYLOAD_VERSION = "3.0.0";

  public static ReceitaCalculationRequest of(CalculationRequest request) {
    return new ReceitaCalculationRequest(PAYLOAD_VERSION, request);
  }
}
