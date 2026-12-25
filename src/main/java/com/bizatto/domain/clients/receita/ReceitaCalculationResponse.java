package com.bizatto.domain.clients.receita;

import com.bizatto.domain.dto.ItemResult;
import com.bizatto.domain.dto.OperationResult;
import com.bizatto.domain.dto.RateResolution;
import com.bizatto.domain.dto.TotalResult;
import java.util.List;

public record ReceitaCalculationResponse(
    OperationResult oper,
    RateResolution resolucaoAliquotas,
    List<ItemResult> objetos,
    TotalResult total) {}
