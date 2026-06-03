package com.categorizacartao.adapter.out.persistence.jpa;

import com.categorizacartao.application.port.out.PropostaRepositoryPort;
import com.categorizacartao.domain.entity.Proposta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PropostaJpaRepository extends JpaRepository<Proposta, Long>, PropostaRepositoryPort {
}
