package dev.calculasimples.infra.clients.receita;

import static dev.calculasimples.test.helpers.JsonTestHelper.MAPPER;
import static dev.calculasimples.test.helpers.JsonTestHelper.getContentAsString;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.node.ObjectNode;
import dev.calculasimples.domain.clients.receita.ReceitaCalculationRequest;
import dev.calculasimples.domain.dto.CalculationRequest;
import dev.calculasimples.test.helpers.JsonTestHelper;
import feign.Feign;
import feign.Request;
import feign.Response;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.cloud.openfeign.support.ResponseEntityDecoder;
import org.springframework.cloud.openfeign.support.SpringDecoder;
import org.springframework.cloud.openfeign.support.SpringEncoder;
import org.springframework.cloud.openfeign.support.SpringMvcContract;
import org.springframework.format.support.DefaultFormattingConversionService;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;

class ReceitaClientTest {

  private static final LocalDate DATE = LocalDate.of(2027, 3, 15);

  private Request sentRequest;

  @Test
  void should_send_the_calculation_in_the_official_layout() throws Exception {
    var client = buildClient(200, getContentAsString("responses/calculation-response.json"));
    var request = JsonTestHelper.read("requests/calculation-request.json", CalculationRequest.class);

    var response = client.calculate(ReceitaCalculationRequest.of(request));

    var expected =
        (ObjectNode) MAPPER.readTree(getContentAsString("requests/calculation-request.json"));
    expected.put("versao", "3.0.0");
    assertThat(MAPPER.readTree(sentRequest.body())).isEqualTo(expected);
    assertThat(sentRequest.url())
        .isEqualTo(
            "http://receita/api/calculadora/observabilidade/simples-nacional/nao-assistido");
    assertThat(response.total().vCBSSNtot()).isEqualByComparingTo("11.61");
    assertThat(response.objetos()).hasSize(2);
  }

  @Test
  void should_list_activities_sending_only_the_given_filters() {
    var client = buildClient(200, "[{\"codigo\": \"01\"}]");

    var activities = client.listActivities(DATE, List.of("I", "III"), "55", null);

    assertThat(activities).extracting("codigo").containsExactly("01");
    assertThat(sentRequest.url())
        .isEqualTo(
            "http://receita/api/calculadora/simples-nacional/atividades"
                + "?data=2027-03-15&anexos=I&anexos=III&tpDoc=55");
  }

  @Test
  void should_find_activity_by_code() {
    var client = buildClient(200, "{\"codigo\": \"09\", \"sujeitaFatorR\": true}");

    var activity = client.findActivity("09", DATE);

    assertThat(activity.sujeitaFatorR()).isTrue();
    assertThat(sentRequest.url())
        .isEqualTo(
            "http://receita/api/calculadora/simples-nacional/atividades/09?data=2027-03-15");
  }

  private ReceitaClient buildClient(int status, String body) {
    var converters = new HttpMessageConverters(new MappingJackson2HttpMessageConverter(MAPPER));
    return Feign.builder()
        .contract(new SpringMvcContract(List.of(), new DefaultFormattingConversionService()))
        .encoder(new SpringEncoder(() -> converters))
        .decoder(new ResponseEntityDecoder(new SpringDecoder(() -> converters)))
        .client(
            (request, options) -> {
              sentRequest = request;
              return Response.builder()
                  .request(request)
                  .status(status)
                  .headers(Map.of("Content-Type", List.of("application/json")))
                  .body(body, UTF_8)
                  .build();
            })
        .target(ReceitaClient.class, "http://receita/api");
  }
}
