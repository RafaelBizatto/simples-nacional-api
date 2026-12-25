package com.bizatto.domain.usecases;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

import com.bizatto.domain.clients.receita.ReceitaCalculationRequest;
import com.bizatto.domain.clients.receita.ReceitaCalculationResponse;
import com.bizatto.domain.dto.CalculationRequest;
import com.bizatto.domain.exceptions.RequestRejectedException;
import com.bizatto.infra.clients.receita.ReceitaClient;
import com.bizatto.test.helpers.JsonTestHelper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CalculateTaxesTest {

  @Mock private ReceitaClient receitaClient;
  @InjectMocks private CalculateTaxes calculateTaxes;

  @Test
  void should_send_operation_to_receita_and_return_the_calculation() {
    var request = JsonTestHelper.read("requests/calculation-request.json", CalculationRequest.class);
    var receitaResponse =
        JsonTestHelper.read(
            "responses/calculation-response.json", ReceitaCalculationResponse.class);
    var receitaRequest = ArgumentCaptor.forClass(ReceitaCalculationRequest.class);
    given(receitaClient.calculate(receitaRequest.capture())).willReturn(receitaResponse);

    var response = calculateTaxes.execute(request);

    assertThat(receitaRequest.getValue().operacao()).isEqualTo(request);
    assertThat(receitaRequest.getValue().versao()).isEqualTo("3.0.0");
    assertThat(response.total()).isEqualTo(receitaResponse.total());
  }

  @Test
  void when_receita_rejects_the_operation_should_propagate_the_exception() {
    var request = JsonTestHelper.read("requests/calculation-request.json", CalculationRequest.class);
    var rejection = new RequestRejectedException(UNPROCESSABLE_ENTITY, "erro", List.of());
    given(receitaClient.calculate(ReceitaCalculationRequest.of(request))).willThrow(rejection);

    assertThatThrownBy(() -> calculateTaxes.execute(request)).isSameAs(rejection);
  }
}
