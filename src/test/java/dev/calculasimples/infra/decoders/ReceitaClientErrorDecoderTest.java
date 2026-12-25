package dev.calculasimples.infra.decoders;

import static dev.calculasimples.test.helpers.JsonTestHelper.MAPPER;
import static dev.calculasimples.test.helpers.JsonTestHelper.getContentAsString;
import static feign.Request.HttpMethod.POST;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import dev.calculasimples.domain.dto.ErrorDetail;
import dev.calculasimples.domain.exceptions.RequestRejectedException;
import feign.FeignException;
import feign.Request;
import feign.Response;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class ReceitaClientErrorDecoderTest {

  private static final String METHOD = "ReceitaClient#calculate";

  private final ReceitaClientErrorDecoder decoder = new ReceitaClientErrorDecoder(MAPPER);

  @ParameterizedTest
  @ValueSource(ints = {400, 422})
  void should_decode_rejection_with_its_errors(int status) {
    var body = getContentAsString("responses/rejection-response.json");

    var exception = decoder.decode(METHOD, buildResponse(status, body));

    assertThat(exception)
        .isInstanceOfSatisfying(
            RequestRejectedException.class,
            rejection -> {
              assertThat(rejection.getStatus().value()).isEqualTo(status);
              assertThat(rejection).hasMessage("O cálculo contém 1 erro(s).");
              assertThat(rejection.getErrors())
                  .containsExactly(
                      new ErrorDetail(
                          "CRT inválido", "VSN-016", "#/CRT", "CRT deve ser 1, 2, 3 ou 4"));
            });
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = "<html>erro</html>")
  void when_rejection_body_is_unreadable_should_use_default_message(String body) {
    var exception = decoder.decode(METHOD, buildResponse(422, body));

    assertThat(exception)
        .isInstanceOf(RequestRejectedException.class)
        .hasMessage("A calculadora da Receita recusou a requisição");
  }

  @Test
  void should_keep_not_found_as_feign_exception() {
    var exception = decoder.decode(METHOD, buildResponse(404, ""));

    assertThat(exception).isInstanceOf(FeignException.NotFound.class);
  }

  @Test
  void should_keep_server_error_as_feign_exception() {
    var exception = decoder.decode(METHOD, buildResponse(500, "{}"));

    assertThat(exception).isInstanceOf(FeignException.InternalServerError.class);
  }

  private Response buildResponse(int status, String body) {
    var request = Request.create(POST, "http://receita/api", Map.of(), null, UTF_8, null);
    return Response.builder().request(request).status(status).body(body, UTF_8).build();
  }
}
