package dev.calculasimples.domain.dto;

/** Alíquotas efetivas do contribuinte no período, em pontos percentuais, apuradas pelo PGDAS-D. */
public record EffectiveRates(
    Boolean fatorR,
    Boolean impedimentoSublimite,
    AnnexRate anexoI,
    AnnexRate anexoII,
    AnnexRate anexoIII,
    AnnexRate anexoIV,
    AnnexRate anexoV) {}
