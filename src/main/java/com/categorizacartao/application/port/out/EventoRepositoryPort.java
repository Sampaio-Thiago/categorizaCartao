package com.categorizacartao.application.port.out;

import com.categorizacartao.domain.entity.EventoProposta;

public interface EventoRepositoryPort {
    EventoProposta save(EventoProposta evento);
}
