package com.categorizacartao.application.usecase;

import com.categorizacartao.application.port.in.ConsultarPropostaUseCase;
import com.categorizacartao.application.port.out.PropostaRepositoryPort;
import com.categorizacartao.domain.entity.Proposta;
import com.categorizacartao.domain.exception.PropostaNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ConsultarPropostaUseCaseImpl implements ConsultarPropostaUseCase {

    private final PropostaRepositoryPort propostaRepository;

    @Override
    public Proposta consultarProposta(Long id) {
        return propostaRepository.findById(id)
                .orElseThrow(() -> new PropostaNotFoundException("Proposta não encontrada com id: " + id));
    }
}
