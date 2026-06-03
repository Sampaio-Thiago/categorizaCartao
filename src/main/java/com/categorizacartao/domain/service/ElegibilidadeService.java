package com.categorizacartao.domain.service;

import com.categorizacartao.domain.enums.TipoBeneficio;
import com.categorizacartao.domain.enums.TipoOferta;
import com.categorizacartao.domain.exception.PropostaException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ElegibilidadeService {

    private static final BigDecimal RENDA_MINIMA_A = new BigDecimal("1000");
    private static final BigDecimal RENDA_MINIMA_B = new BigDecimal("15000");
    private static final BigDecimal INVESTIMENTO_MINIMO_B = new BigDecimal("5000");
    private static final BigDecimal RENDA_MINIMA_C = new BigDecimal("50000");
    private static final int TEMPO_MINIMO_CONTA_C = 2;

    public void validarConflitoBeneficios(List<TipoBeneficio> beneficios) {
        if (beneficios.contains(TipoBeneficio.CASHBACK) && beneficios.contains(TipoBeneficio.PONTOS)) {
            throw new PropostaException("CASHBACK e PONTOS são mutuamente exclusivos: escolha apenas um dos dois");
        }
    }

    public ResultadoElegibilidade validarElegibilidadeOferta(
            TipoOferta tipoOferta,
            BigDecimal renda,
            BigDecimal investimentos,
            Integer tempoContaCorrenteAnos) {

        boolean elegivel = switch (tipoOferta) {
            case A -> renda.compareTo(RENDA_MINIMA_A) > 0;
            case B -> renda.compareTo(RENDA_MINIMA_B) > 0
                    && investimentos != null
                    && investimentos.compareTo(INVESTIMENTO_MINIMO_B) > 0;
            case C -> renda.compareTo(RENDA_MINIMA_C) > 0
                    && tempoContaCorrenteAnos != null
                    && tempoContaCorrenteAnos > TEMPO_MINIMO_CONTA_C;
        };

        if (!elegivel) {
            return ResultadoElegibilidade.rejeitado(buildMotivoRejeicao(tipoOferta));
        }
        return ResultadoElegibilidade.aprovado();
    }

    public List<TipoBeneficio> filtrarBeneficiosElegiveis(TipoOferta oferta, List<TipoBeneficio> solicitados) {
        return solicitados.stream()
                .filter(b -> isBeneficioElegivel(b, oferta))
                .collect(Collectors.toList());
    }

    private boolean isBeneficioElegivel(TipoBeneficio beneficio, TipoOferta oferta) {
        return switch (beneficio) {
            case CASHBACK, PONTOS -> true;
            case SALA_VIP -> oferta == TipoOferta.B || oferta == TipoOferta.C;
            case SEGURO_VIAGEM -> oferta == TipoOferta.C;
        };
    }

    private String buildMotivoRejeicao(TipoOferta oferta) {
        return switch (oferta) {
            case A -> "Renda insuficiente para Oferta A (exigido: renda acima de R$ 1.000,00)";
            case B -> "Critérios não atendidos para Oferta B (exigido: renda acima de R$ 15.000,00 e investimentos acima de R$ 5.000,00)";
            case C -> "Critérios não atendidos para Oferta C (exigido: renda acima de R$ 50.000,00 e conta corrente há mais de 2 anos)";
        };
    }
}
