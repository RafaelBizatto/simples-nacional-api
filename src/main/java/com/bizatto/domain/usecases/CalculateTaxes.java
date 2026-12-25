package com.bizatto.domain.usecases;

import com.bizatto.domain.clients.receita.ReceitaCalculationRequest;
import com.bizatto.domain.dto.CalculationRequest;
import com.bizatto.domain.dto.CalculationResponse;
import com.bizatto.infra.clients.receita.ReceitaClient;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class CalculateTaxes {
  private ReceitaClient receitaClient;

  public CalculationResponse execute(CalculationRequest request) {
    var response = receitaClient.calculate(ReceitaCalculationRequest.of(request));
    return CalculationResponse.from(response);
  }
}
