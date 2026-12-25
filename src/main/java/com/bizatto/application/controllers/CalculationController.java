package com.bizatto.application.controllers;

import com.bizatto.domain.dto.CalculationRequest;
import com.bizatto.domain.dto.CalculationResponse;
import com.bizatto.domain.usecases.CalculateTaxes;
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
