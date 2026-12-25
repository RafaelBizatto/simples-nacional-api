package dev.calculasimples.domain.clients.receita;

import dev.calculasimples.domain.dto.ItemResult;
import dev.calculasimples.domain.dto.OperationResult;
import dev.calculasimples.domain.dto.RateResolution;
import dev.calculasimples.domain.dto.TotalResult;
import java.util.List;

public record ReceitaCalculationResponse(
    OperationResult oper,
    RateResolution resolucaoAliquotas,
    List<ItemResult> objetos,
    TotalResult total) {}
