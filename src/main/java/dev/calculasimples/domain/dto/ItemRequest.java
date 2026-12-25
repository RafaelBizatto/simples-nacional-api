package dev.calculasimples.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ItemRequest(
    @NotNull Integer numero,
    String cAtivSN,
    @NotBlank String cClassTrib,
    String nbs,
    String ncm,
    @NotBlank String baseCalculo,
    String valorImpostoSeletivo,
    String tribISSQN,
    String tpRetISSQN,
    String tpBM) {}
