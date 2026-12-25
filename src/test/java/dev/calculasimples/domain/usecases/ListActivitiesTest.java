package dev.calculasimples.domain.usecases;

import static dev.calculasimples.test.helpers.ActivityTestHelper.buildActivity;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;

import dev.calculasimples.infra.clients.receita.ReceitaClient;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ListActivitiesTest {

  private static final LocalDate DATE = LocalDate.of(2027, 3, 15);

  @Mock private ReceitaClient receitaClient;
  @InjectMocks private ListActivities listActivities;

  @Test
  void should_list_activities_with_the_given_filters() {
    var activities = List.of(buildActivity("01"));
    given(receitaClient.listActivities(DATE, List.of("I", "III"), "55", "000001"))
        .willReturn(activities);

    var result = listActivities.execute(DATE, List.of("I", "III"), "55", "000001");

    assertThat(result).isEqualTo(activities);
  }
}
