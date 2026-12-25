package dev.calculasimples.domain.dto;

import static com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL;

import com.fasterxml.jackson.annotation.JsonInclude;

/** O par sem redistribuição do ISS só existe nos anexos III, IV e V. */
@JsonInclude(NON_NULL)
public record AnnexRate(String pCBSSN, String pIBSSN, AnnexRate semRedistribuicaoISS) {}
