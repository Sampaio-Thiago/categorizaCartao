package com.categorizacartao.domain.service;

public record ResultadoElegibilidade(boolean elegivel, String motivo) {

    public static ResultadoElegibilidade aprovado() {
        return new ResultadoElegibilidade(true, null);
    }

    public static ResultadoElegibilidade rejeitado(String motivo) {
        return new ResultadoElegibilidade(false, motivo);
    }
}
