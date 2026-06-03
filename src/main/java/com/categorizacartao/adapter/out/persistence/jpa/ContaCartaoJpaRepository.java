package com.categorizacartao.adapter.out.persistence.jpa;

import com.categorizacartao.application.port.out.ContaCartaoRepositoryPort;
import com.categorizacartao.domain.entity.ContaCartao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ContaCartaoJpaRepository extends JpaRepository<ContaCartao, Long>, ContaCartaoRepositoryPort {
}
