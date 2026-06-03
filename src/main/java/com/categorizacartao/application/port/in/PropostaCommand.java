package com.categorizacartao.application.port.in;

import com.categorizacartao.domain.enums.TipoBeneficio;
import com.categorizacartao.domain.enums.TipoOferta;

import java.math.BigDecimal;
import java.util.List;

public record PropostaCommand(
        String nomeCliente,
        String cpf,
        BigDecimal renda,
        BigDecimal investimentos,
        Integer tempoContaCorrenteAnos,
        TipoOferta tipoOferta,
        List<TipoBeneficio> beneficiosSolicitados
) {}
