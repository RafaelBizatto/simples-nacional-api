package dev.calculasimples.domain.usecases;

import dev.calculasimples.domain.dto.Activity;
import dev.calculasimples.domain.exceptions.ActivityNotFoundException;
import dev.calculasimples.infra.clients.receita.ReceitaClient;
import feign.FeignException;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class FindActivity {
  private ReceitaClient receitaClient;

  public Activity execute(String code, LocalDate date) {
    try {
      return receitaClient.findActivity(code, date);
    } catch (FeignException.NotFound e) {
      throw new ActivityNotFoundException(code);
    }
  }
}
