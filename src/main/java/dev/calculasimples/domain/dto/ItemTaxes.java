package dev.calculasimples.domain.dto;

import static com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;

public record ItemTaxes(
    @JsonFormat(shape = STRING) BigDecimal vRBSNitem,
    Integer tpRBSN,
    String tpRBSNDescricao,
    @JsonFormat(shape = STRING) BigDecimal vBC,
    @JsonFormat(shape = STRING) BigDecimal pIBSSN,
    @JsonFormat(shape = STRING) BigDecimal vIBSSN,
    @JsonFormat(shape = STRING) BigDecimal vIBSPendSusp,
    @JsonFormat(shape = STRING) BigDecimal pCBSSN,
    @JsonFormat(shape = STRING) BigDecimal vCBSSN,
    @JsonFormat(shape = STRING) BigDecimal vCBSPendSusp,
    SelectiveTax IS,
    @JsonFormat(shape = STRING) BigDecimal totalItem,
    CalculationMemory memoriaCalculo) {

  public record SelectiveTax(@JsonFormat(shape = STRING) BigDecimal valor) {}

  public record CalculationMemory(String cbs, String ibs) {}
}
