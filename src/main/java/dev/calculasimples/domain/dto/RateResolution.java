package dev.calculasimples.domain.dto;

import static com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;
import java.util.List;

public record RateResolution(
    Boolean fatorR, Boolean indSublimite, List<ItemRate> itens, List<String> avisos) {

  public record ItemRate(
      Integer numero,
      String cAtivSN,
      String anexoAplicado,
      String tipoAliquota,
      String regraAliquota,
      @JsonFormat(shape = STRING) BigDecimal pIBSSN,
      @JsonFormat(shape = STRING) BigDecimal pCBSSN,
      String motivo,
      List<String> avisos) {}
}
