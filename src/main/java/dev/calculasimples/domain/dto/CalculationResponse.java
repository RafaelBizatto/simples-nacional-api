package dev.calculasimples.domain.dto;

import static dev.calculasimples.domain.enumerations.ItemStatus.CALCULADO;

import dev.calculasimples.domain.clients.receita.ReceitaCalculationResponse;
import java.util.List;

public record CalculationResponse(
    boolean calculoCompleto,
    List<Integer> itensNaoCalculados,
    OperationResult operacao,
    List<ItemResult> itens,
    TotalResult total,
    RateResolution resolucaoAliquotas) {

  /** A Receita responde 200 mesmo quando há item sem cálculo; aqui isso fica explícito. */
  public static CalculationResponse from(ReceitaCalculationResponse response) {
    var notCalculated =
        response.objetos().stream()
            .filter(item -> item.estadoItem() != CALCULADO)
            .map(ItemResult::nObj)
            .toList();

    return new CalculationResponse(
        notCalculated.isEmpty(),
        notCalculated,
        response.oper(),
        response.objetos(),
        response.total(),
        response.resolucaoAliquotas());
  }
}
