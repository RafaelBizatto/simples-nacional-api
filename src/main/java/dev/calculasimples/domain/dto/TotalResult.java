package dev.calculasimples.domain.dto;

import static com.fasterxml.jackson.annotation.JsonFormat.Shape.STRING;

import com.fasterxml.jackson.annotation.JsonFormat;
import java.math.BigDecimal;

public record TotalResult(
    @JsonFormat(shape = STRING) BigDecimal vRBSNtot,
    @JsonFormat(shape = STRING) BigDecimal vBC,
    @JsonFormat(shape = STRING) BigDecimal vIBSSNtot,
    @JsonFormat(shape = STRING) BigDecimal vIBSSNtotPendSusp,
    @JsonFormat(shape = STRING) BigDecimal vCBSSNtot,
    @JsonFormat(shape = STRING) BigDecimal vCBSSNtotPendSusp,
    @JsonFormat(shape = STRING) BigDecimal totalIs,
    @JsonFormat(shape = STRING) BigDecimal totalTributos) {}
