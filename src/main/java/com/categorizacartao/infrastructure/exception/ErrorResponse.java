package com.categorizacartao.infrastructure.exception;

import java.util.List;

public record ErrorResponse(String mensagem, List<String> detalhes) {
    public ErrorResponse(String mensagem) {
        this(mensagem, null);
    }
}
