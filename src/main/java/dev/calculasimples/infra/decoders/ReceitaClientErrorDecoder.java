package dev.calculasimples.infra.decoders;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.UNPROCESSABLE_ENTITY;

import com.fasterxml.jackson.databind.ObjectMapper;
import dev.calculasimples.domain.clients.receita.ReceitaErrorResponse;
import dev.calculasimples.domain.exceptions.RequestRejectedException;
import feign.Response;
import feign.codec.ErrorDecoder;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;

@AllArgsConstructor
public class ReceitaClientErrorDecoder implements ErrorDecoder {
  private static final ErrorDecoder DEFAULT_DECODER = new ErrorDecoder.Default();
  private static final String DEFAULT_MESSAGE = "A calculadora da Receita recusou a requisição";

  private ObjectMapper objectMapper;

  @Override
  public Exception decode(String methodKey, Response response) {
    var status = HttpStatus.resolve(response.status());
    if (status != BAD_REQUEST && status != UNPROCESSABLE_ENTITY) {
      return DEFAULT_DECODER.decode(methodKey, response);
    }

    return readError(response)
        .map(error -> new RequestRejectedException(status, error.detail(), error.errors()))
        .orElseGet(() -> new RequestRejectedException(status, DEFAULT_MESSAGE, List.of()));
  }

  private Optional<ReceitaErrorResponse> readError(Response response) {
    if (response.body() == null) return Optional.empty();

    try (var body = response.body().asInputStream()) {
      return Optional.of(objectMapper.readValue(body, ReceitaErrorResponse.class));
    } catch (IOException e) {
      return Optional.empty();
    }
  }
}
