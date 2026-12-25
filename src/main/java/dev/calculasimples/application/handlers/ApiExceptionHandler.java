package dev.calculasimples.application.handlers;

import static org.springframework.http.HttpStatus.BAD_GATEWAY;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;

import dev.calculasimples.domain.dto.ErrorDetail;
import dev.calculasimples.domain.exceptions.ActivityNotFoundException;
import dev.calculasimples.domain.exceptions.RequestRejectedException;
import feign.FeignException;
import feign.RetryableException;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

  @ExceptionHandler(RequestRejectedException.class)
  public ProblemDetail handleRequestRejected(RequestRejectedException e) {
    return problem(e.getStatus(), e.getMessage(), e.getErrors());
  }

  @ExceptionHandler(ActivityNotFoundException.class)
  public ProblemDetail handleActivityNotFound(ActivityNotFoundException e) {
    return ProblemDetail.forStatusAndDetail(NOT_FOUND, e.getMessage());
  }

  @ExceptionHandler(RetryableException.class)
  public ProblemDetail handleCalculatorUnavailable(RetryableException e) {
    log.error("Calculadora da Receita indisponível", e);
    return ProblemDetail.forStatusAndDetail(
        SERVICE_UNAVAILABLE, "A calculadora da Receita está indisponível");
  }

  @ExceptionHandler(FeignException.class)
  public ProblemDetail handleCalculatorFailure(FeignException e) {
    log.error("Falha na calculadora da Receita", e);
    return ProblemDetail.forStatusAndDetail(
        BAD_GATEWAY, "A calculadora da Receita devolveu uma resposta inesperada");
  }

  @Override
  protected ResponseEntity<Object> handleMethodArgumentNotValid(
      MethodArgumentNotValidException e,
      HttpHeaders headers,
      HttpStatusCode status,
      WebRequest request) {
    var errors =
        e.getFieldErrors().stream()
            .map(
                field ->
                    new ErrorDetail(
                        "Campo inválido",
                        null,
                        toPointer(field.getField()),
                        field.getDefaultMessage()))
            .toList();
    return ResponseEntity.status(status)
        .body(problem(status, "Um ou mais campos são inválidos", errors));
  }

  /** Mesmo formato da Receita: itens[0].baseCalculo vira #/itens/0/baseCalculo. */
  private String toPointer(String field) {
    return "#/" + field.replace("].", "/").replace("[", "/").replace("]", "");
  }

  private ProblemDetail problem(HttpStatusCode status, String detail, List<ErrorDetail> errors) {
    var problem = ProblemDetail.forStatusAndDetail(status, detail);
    problem.setProperty("errors", errors);
    return problem;
  }
}
