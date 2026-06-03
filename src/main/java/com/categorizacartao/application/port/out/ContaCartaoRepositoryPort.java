package com.categorizacartao.application.port.out;

import com.categorizacartao.domain.entity.ContaCartao;

public interface ContaCartaoRepositoryPort {
    ContaCartao save(ContaCartao contaCartao);
}
