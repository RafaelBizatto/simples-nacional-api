package com.bizatto.domain.clients.receita;

import com.bizatto.domain.dto.ErrorDetail;
import java.util.List;

public record ReceitaErrorResponse(String detail, List<ErrorDetail> errors) {}
