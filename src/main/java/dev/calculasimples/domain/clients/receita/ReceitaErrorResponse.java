package dev.calculasimples.domain.clients.receita;

import dev.calculasimples.domain.dto.ErrorDetail;
import java.util.List;

public record ReceitaErrorResponse(String detail, List<ErrorDetail> errors) {}
