package com.categorizacartao.application.port.in;

import com.categorizacartao.domain.entity.Proposta;

public interface ConsultarPropostaUseCase {
    Proposta consultarProposta(Long id);
}
