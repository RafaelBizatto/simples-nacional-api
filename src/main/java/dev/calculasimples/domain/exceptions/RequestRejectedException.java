package dev.calculasimples.domain.exceptions;

import dev.calculasimples.domain.dto.ErrorDetail;
import java.util.List;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/** A calculadora da Receita recusou os dados enviados. */
@Getter
public class RequestRejectedException extends RuntimeException {

  private final HttpStatus status;
  private final transient List<ErrorDetail> errors;

  public RequestRejectedException(HttpStatus status, String message, List<ErrorDetail> errors) {
    super(message);
    this.status = status;
    this.errors = errors;
  }
}
