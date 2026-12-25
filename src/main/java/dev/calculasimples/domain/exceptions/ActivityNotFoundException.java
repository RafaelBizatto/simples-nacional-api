package dev.calculasimples.domain.exceptions;

public class ActivityNotFoundException extends RuntimeException {

  public ActivityNotFoundException(String code) {
    super("Atividade do Simples Nacional não encontrada na data informada: " + code);
  }
}
