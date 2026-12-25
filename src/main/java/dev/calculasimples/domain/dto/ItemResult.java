package dev.calculasimples.domain.dto;

import dev.calculasimples.domain.enumerations.ItemStatus;
import java.util.List;

public record ItemResult(
    Integer nObj,
    ItemStatus estadoItem,
    StatusReason motivoEstado,
    ItemTaxes tribCalc,
    List<ErrorDetail> erros) {

  public record StatusReason(String codigo, String descricao) {}
}
