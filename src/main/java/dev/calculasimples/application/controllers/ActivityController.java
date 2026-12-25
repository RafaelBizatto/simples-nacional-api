package dev.calculasimples.application.controllers;

import static org.springframework.format.annotation.DateTimeFormat.ISO.DATE;

import dev.calculasimples.domain.dto.Activity;
import dev.calculasimples.domain.usecases.FindActivity;
import dev.calculasimples.domain.usecases.ListActivities;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@AllArgsConstructor
@RestController
@RequestMapping("/api/v1/simples-nacional/atividades")
public class ActivityController {
  private ListActivities listActivities;
  private FindActivity findActivity;

  @GetMapping
  public List<Activity> list(
      @RequestParam("data") @DateTimeFormat(iso = DATE) LocalDate date,
      @RequestParam(name = "anexos", required = false) List<String> annexes,
      @RequestParam(name = "tpDoc", required = false) String documentType,
      @RequestParam(name = "cClassTrib", required = false) String taxClassification) {
    return listActivities.execute(date, annexes, documentType, taxClassification);
  }

  @GetMapping("/{codigo}")
  public Activity find(
      @PathVariable("codigo") String code,
      @RequestParam("data") @DateTimeFormat(iso = DATE) LocalDate date) {
    return findActivity.execute(code, date);
  }
}
