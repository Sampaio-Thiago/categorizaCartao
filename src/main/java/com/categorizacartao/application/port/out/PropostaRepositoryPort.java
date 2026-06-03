package com.categorizacartao.application.port.out;

import com.categorizacartao.domain.entity.Proposta;

import java.util.Optional;

public interface PropostaRepositoryPort {
    Proposta save(Proposta proposta);
    Optional<Proposta> findById(Long id);
}
