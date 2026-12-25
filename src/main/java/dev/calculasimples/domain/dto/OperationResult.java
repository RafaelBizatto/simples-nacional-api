package dev.calculasimples.domain.dto;

import java.time.LocalDate;

public record OperationResult(
    LocalDate data,
    String tpDoc,
    String CRT,
    String tpRegimeIBSCBS,
    String opSimpNac,
    String regApIBSCBSSN,
    String regApTribSN,
    String tpEnteGov,
    String regimeApuracao) {}
