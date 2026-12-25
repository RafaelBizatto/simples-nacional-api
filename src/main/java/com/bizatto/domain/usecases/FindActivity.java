package com.bizatto.domain.usecases;

import com.bizatto.domain.dto.Activity;
import com.bizatto.domain.exceptions.ActivityNotFoundException;
import com.bizatto.infra.clients.receita.ReceitaClient;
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
