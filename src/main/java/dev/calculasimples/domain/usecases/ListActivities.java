package dev.calculasimples.domain.usecases;

import dev.calculasimples.domain.dto.Activity;
import dev.calculasimples.infra.clients.receita.ReceitaClient;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class ListActivities {
  private ReceitaClient receitaClient;

  public List<Activity> execute(
      LocalDate date, List<String> annexes, String documentType, String taxClassification) {
    return receitaClient.listActivities(date, annexes, documentType, taxClassification);
  }
}
