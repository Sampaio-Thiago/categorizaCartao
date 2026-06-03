package com.categorizacartao.application.port.in;

import com.categorizacartao.domain.entity.Proposta;

public interface ProcessarPropostaUseCase {
    Proposta processarProposta(PropostaCommand command);
}
