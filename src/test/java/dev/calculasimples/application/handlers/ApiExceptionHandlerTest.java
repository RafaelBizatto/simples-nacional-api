package dev.calculasimples.application.handlers;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

import dev.calculasimples.domain.dto.ErrorDetail;
import dev.calculasimples.domain.exceptions.ActivityNotFoundException;
import dev.calculasimples.domain.exceptions.RequestRejectedException;
import feign.FeignException;
import feign.RetryableException;
import java.util.List;
import org.junit.jupiter.api.Test;

class ApiExceptionHandlerTest {

  private final ApiExceptionHandler handler = new ApiExceptionHandler();

  @Test
  void should_return_the_status_and_errors_of_the_rejection() {
    var errors = List.of(new ErrorDetail("CRT inválido", "VSN-016", "#/CRT", "detalhe"));

    var problem =
        handler.handleRequestRejected(
            new RequestRejectedException(UNPROCESSABLE_ENTITY, "recusado", errors));

    assertThat(problem.getStatus()).isEqualTo(422);
    assertThat(problem.getDetail()).isEqualTo("recusado");
    assertThat(problem.getProperties()).containsEntry("errors", errors);
  }

  @Test
  void should_return_not_found_when_activity_dont_exists() {
    var problem = handler.handleActivityNotFound(new ActivityNotFoundException("99"));

    assertThat(problem.getStatus()).isEqualTo(404);
    assertThat(problem.getDetail()).contains("99");
  }

  @Test
  void should_return_service_unavailable_when_calculator_is_down() {
    var problem = handler.handleCalculatorUnavailable(mock(RetryableException.class));

    assertThat(problem.getStatus()).isEqualTo(503);
  }

  @Test
  void should_return_bad_gateway_when_calculator_fails() {
    var problem = handler.handleCalculatorFailure(mock(FeignException.class));

    assertThat(problem.getStatus()).isEqualTo(502);
  }
}
