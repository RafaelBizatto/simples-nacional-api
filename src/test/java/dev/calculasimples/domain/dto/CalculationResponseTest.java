package dev.calculasimples.domain.dto;

import static dev.calculasimples.domain.enumerations.ItemStatus.CALCULADO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.params.provider.EnumSource.Mode.EXCLUDE;

import dev.calculasimples.domain.clients.receita.ReceitaCalculationResponse;
import dev.calculasimples.domain.enumerations.ItemStatus;
import dev.calculasimples.test.helpers.JsonTestHelper;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class CalculationResponseTest {

  @Test
  void when_some_item_was_not_calculated_should_be_incomplete() {
    var receitaResponse =
        JsonTestHelper.read(
            "responses/calculation-response.json", ReceitaCalculationResponse.class);

    var response = CalculationResponse.from(receitaResponse);

    assertThat(response.calculoCompleto()).isFalse();
    assertThat(response.itensNaoCalculados()).containsExactly(2);
    assertThat(response.operacao()).isEqualTo(receitaResponse.oper());
    assertThat(response.itens()).isEqualTo(receitaResponse.objetos());
    assertThat(response.resolucaoAliquotas()).isEqualTo(receitaResponse.resolucaoAliquotas());
  }

  @Test
  void when_all_items_were_calculated_should_be_complete() {
    var response = CalculationResponse.from(buildResponseWithStatus(CALCULADO));

    assertThat(response.calculoCompleto()).isTrue();
    assertThat(response.itensNaoCalculados()).isEmpty();
  }

  @ParameterizedTest
  @EnumSource(value = ItemStatus.class, mode = EXCLUDE, names = "CALCULADO")
  void any_other_status_should_be_incomplete(ItemStatus status) {
    var response = CalculationResponse.from(buildResponseWithStatus(status));

    assertThat(response.calculoCompleto()).isFalse();
    assertThat(response.itensNaoCalculados()).containsExactly(1);
  }

  @Test
  void should_keep_decimal_places_as_text_in_json() throws Exception {
    var receitaResponse =
        JsonTestHelper.read(
            "responses/calculation-response.json", ReceitaCalculationResponse.class);

    var json = JsonTestHelper.MAPPER.valueToTree(CalculationResponse.from(receitaResponse));

    assertThat(json.at("/total/vRBSNtot").textValue()).isEqualTo("1000.00");
    assertThat(json.at("/itens/0/tribCalc/pCBSSN").textValue()).isEqualTo("1.1612");
  }

  private ReceitaCalculationResponse buildResponseWithStatus(ItemStatus status) {
    var item = new ItemResult(1, status, null, null, null);
    return new ReceitaCalculationResponse(null, null, List.of(item), null);
  }
}
