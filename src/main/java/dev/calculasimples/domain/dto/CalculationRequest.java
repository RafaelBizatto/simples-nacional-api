package dev.calculasimples.domain.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/** Operação a calcular. Os nomes dos campos seguem o leiaute oficial (NT 2026.005 e NFS-e). */
public record CalculationRequest(
    @NotBlank String id,
    @NotNull LocalDate data,
    @NotBlank String tpDoc,
    String CRT,
    String tpRegimeIBSCBS,
    String opSimpNac,
    String regApIBSCBSSN,
    String regApTribSN,
    String tpEnteGov,
    EffectiveRates aliquotasEfetivas,
    @NotEmpty List<@Valid @NotNull ItemRequest> itens) {}
