package dev.calculasimples.application.controllers;

import static dev.calculasimples.test.helpers.JsonTestHelper.getContentAsString;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.calculasimples.application.handlers.ApiExceptionHandler;
import dev.calculasimples.domain.clients.receita.ReceitaCalculationResponse;
import dev.calculasimples.domain.dto.CalculationRequest;
import dev.calculasimples.domain.dto.CalculationResponse;
import dev.calculasimples.domain.usecases.CalculateTaxes;
import dev.calculasimples.test.helpers.JsonTestHelper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class CalculationControllerTest {

  private static final String CONTEXT_ROOT = "/api/v1/simples-nacional/calculos";

  @Mock private CalculateTaxes calculateTaxes;
  @InjectMocks private CalculationController controller;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc =
        MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(new ApiExceptionHandler())
            .build();
  }

  @Test
  void should_calculate_taxes() throws Exception {
    var request = JsonTestHelper.read("requests/calculation-request.json", CalculationRequest.class);
    var receitaResponse =
        JsonTestHelper.read(
            "responses/calculation-response.json", ReceitaCalculationResponse.class);
    given(calculateTaxes.execute(request)).willReturn(CalculationResponse.from(receitaResponse));

    mockMvc
        .perform(
            post(CONTEXT_ROOT)
                .content(getContentAsString("requests/calculation-request.json"))
                .contentType(APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.calculoCompleto").value(false))
        .andExpect(jsonPath("$.itensNaoCalculados[0]").value(2))
        .andExpect(jsonPath("$.total.totalTributos").value("11.74"));
  }

  @Test
  void when_required_fields_are_missing_should_return_bad_request() throws Exception {
    mockMvc
        .perform(
            post(CONTEXT_ROOT)
                .content("{\"id\": \"op-1\", \"data\": \"2027-03-15\", \"tpDoc\": \"55\", \"itens\": []}")
                .contentType(APPLICATION_JSON))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors[0].pointer").value("#/itens"));

    then(calculateTaxes).shouldHaveNoInteractions();
  }

  @Test
  void when_item_field_is_missing_should_point_to_the_item() throws Exception {
    mockMvc
        .perform(
            post(CONTEXT_ROOT)
                .content(
                    getContentAsString("requests/calculation-request.json")
                        .replace("\"baseCalculo\": \"1000.00\",", ""))
                .contentType(APPLICATION_JSON))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.errors[0].pointer").value("#/itens/0/baseCalculo"));

    then(calculateTaxes).shouldHaveNoInteractions();
  }
}
