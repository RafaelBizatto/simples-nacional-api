package dev.calculasimples.application.controllers;

import static dev.calculasimples.test.helpers.ActivityTestHelper.buildActivity;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import dev.calculasimples.application.handlers.ApiExceptionHandler;
import dev.calculasimples.domain.usecases.FindActivity;
import dev.calculasimples.domain.usecases.ListActivities;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(MockitoExtension.class)
class ActivityControllerTest {

  private static final String CONTEXT_ROOT = "/api/v1/simples-nacional/atividades";
  private static final LocalDate DATE = LocalDate.of(2027, 3, 15);

  @Mock private ListActivities listActivities;
  @Mock private FindActivity findActivity;
  @InjectMocks private ActivityController controller;

  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    mockMvc =
        MockMvcBuilders.standaloneSetup(controller)
            .setControllerAdvice(new ApiExceptionHandler())
            .build();
  }

  @Test
  void should_list_activities_with_filters() throws Exception {
    given(listActivities.execute(DATE, List.of("I", "III"), "55", "000001"))
        .willReturn(List.of(buildActivity("01")));

    mockMvc
        .perform(
            get(CONTEXT_ROOT + "?data=2027-03-15&anexos=I,III&tpDoc=55&cClassTrib=000001"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$[0].codigo").value("01"));
  }

  @Test
  void should_find_activity_by_code() throws Exception {
    given(findActivity.execute("01", DATE)).willReturn(buildActivity("01"));

    mockMvc
        .perform(get(CONTEXT_ROOT + "/01?data=2027-03-15"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.descricao").value("Revenda de mercadorias"));
  }

  @Test
  void when_date_is_missing_should_return_bad_request() throws Exception {
    mockMvc.perform(get(CONTEXT_ROOT)).andExpect(status().isBadRequest());

    then(listActivities).shouldHaveNoInteractions();
  }
}
