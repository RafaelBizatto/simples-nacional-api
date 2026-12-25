package dev.calculasimples.domain.usecases;

import dev.calculasimples.domain.clients.receita.ReceitaCalculationRequest;
import dev.calculasimples.domain.dto.CalculationRequest;
import dev.calculasimples.domain.dto.CalculationResponse;
import dev.calculasimples.infra.clients.receita.ReceitaClient;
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
