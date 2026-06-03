package com.categorizacartao.adapter.out.persistence.jpa;

import com.categorizacartao.application.port.out.EventoRepositoryPort;
import com.categorizacartao.domain.entity.EventoProposta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface EventoPropostaJpaRepository extends JpaRepository<EventoProposta, Long>, EventoRepositoryPort {
}
