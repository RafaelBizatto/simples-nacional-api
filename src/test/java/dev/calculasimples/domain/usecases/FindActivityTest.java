package dev.calculasimples.domain.usecases;

import static dev.calculasimples.test.helpers.ActivityTestHelper.buildActivity;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

import dev.calculasimples.domain.exceptions.ActivityNotFoundException;
import dev.calculasimples.infra.clients.receita.ReceitaClient;
import feign.FeignException;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class FindActivityTest {

  private static final LocalDate DATE = LocalDate.of(2027, 3, 15);

  @Mock private ReceitaClient receitaClient;
  @InjectMocks private FindActivity findActivity;

  @Test
  void should_find_activity_by_code() {
    var activity = buildActivity("01");
    given(receitaClient.findActivity("01", DATE)).willReturn(activity);

    assertThat(findActivity.execute("01", DATE)).isEqualTo(activity);
  }

  @Test
  void when_activity_dont_exists_should_throw_an_exception() {
    given(receitaClient.findActivity("99", DATE)).willThrow(FeignException.NotFound.class);

    assertThatThrownBy(() -> findActivity.execute("99", DATE))
        .isInstanceOf(ActivityNotFoundException.class)
        .hasMessageContaining("99");
  }
}
