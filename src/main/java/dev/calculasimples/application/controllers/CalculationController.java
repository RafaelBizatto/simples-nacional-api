package dev.calculasimples.application.controllers;

import dev.calculasimples.domain.dto.CalculationRequest;
import dev.calculasimples.domain.dto.CalculationResponse;
import dev.calculasimples.domain.usecases.CalculateTaxes;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/simples-nacional/calculos")
public class CalculationController {
  private CalculateTaxes calculateTaxes;

  @PostMapping
  public CalculationResponse calculate(@Valid @RequestBody CalculationRequest request) {
    return calculateTaxes.execute(request);
  }
}
