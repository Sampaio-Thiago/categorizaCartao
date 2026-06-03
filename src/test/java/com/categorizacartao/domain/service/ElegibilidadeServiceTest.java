package com.categorizacartao.domain.service;

import com.categorizacartao.domain.enums.TipoBeneficio;
import com.categorizacartao.domain.enums.TipoOferta;
import com.categorizacartao.domain.exception.PropostaException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@DisplayName("ElegibilidadeService")
class ElegibilidadeServiceTest {

    private final ElegibilidadeService service = new ElegibilidadeService();

    @Nested
    @DisplayName("validarConflitoBeneficios")
    class ValidarConflito {

        @Test
        @DisplayName("deve lançar exceção quando CASHBACK e PONTOS forem solicitados juntos")
        void cashbackEPontos_deveLancarExcecao() {
            var beneficios = List.of(TipoBeneficio.CASHBACK, TipoBeneficio.PONTOS);

            assertThatThrownBy(() -> service.validarConflitoBeneficios(beneficios))
                    .isInstanceOf(PropostaException.class)
                    .hasMessageContaining("mutuamente exclusivos");
        }

        @Test
        @DisplayName("não deve lançar quando apenas CASHBACK for solicitado")
        void apenasCashback_naoDeveLancar() {
            assertThatCode(() -> service.validarConflitoBeneficios(List.of(TipoBeneficio.CASHBACK)))
                    .doesNotThrowAnyException();
        }

        @Test
        @DisplayName("não deve lançar quando apenas PONTOS for solicitado")
        void apenasPontos_naoDeveLancar() {
            assertThatCode(() -> service.validarConflitoBeneficios(List.of(TipoBeneficio.PONTOS)))
                    .doesNotThrowAnyException();
        }
    }

    @Nested
    @DisplayName("validarElegibilidadeOferta — Oferta A")
    class OfertaA {

        @Test
        @DisplayName("deve aprovar quando renda for acima de R$ 1.000")
        void rendaSuficiente_deveAprovar() {
            var resultado = service.validarElegibilidadeOferta(TipoOferta.A, new BigDecimal("1500"), null, null);
            assertThat(resultado.elegivel()).isTrue();
        }

        @Test
        @DisplayName("deve rejeitar quando renda for exatamente R$ 1.000 (limite não incluso)")
        void rendaExatamenteNoLimite_deveRejeitar() {
            var resultado = service.validarElegibilidadeOferta(TipoOferta.A, new BigDecimal("1000"), null, null);
            assertThat(resultado.elegivel()).isFalse();
        }

        @Test
        @DisplayName("deve rejeitar quando renda for abaixo de R$ 1.000")
        void rendaInsuficiente_deveRejeitar() {
            var resultado = service.validarElegibilidadeOferta(TipoOferta.A, new BigDecimal("999"), null, null);
            assertThat(resultado.elegivel()).isFalse();
            assertThat(resultado.motivo()).contains("Oferta A");
        }
    }

    @Nested
    @DisplayName("validarElegibilidadeOferta — Oferta B")
    class OfertaB {

        @Test
        @DisplayName("deve aprovar quando renda > R$ 15.000 e investimentos > R$ 5.000")
        void criteriosAtendidos_deveAprovar() {
            var resultado = service.validarElegibilidadeOferta(TipoOferta.B, new BigDecimal("20000"), new BigDecimal("6000"), null);
            assertThat(resultado.elegivel()).isTrue();
        }

        @Test
        @DisplayName("deve rejeitar quando renda for insuficiente")
        void rendaInsuficiente_deveRejeitar() {
            var resultado = service.validarElegibilidadeOferta(TipoOferta.B, new BigDecimal("10000"), new BigDecimal("6000"), null);
            assertThat(resultado.elegivel()).isFalse();
        }

        @Test
        @DisplayName("deve rejeitar quando investimentos forem insuficientes")
        void investimentoInsuficiente_deveRejeitar() {
            var resultado = service.validarElegibilidadeOferta(TipoOferta.B, new BigDecimal("20000"), new BigDecimal("3000"), null);
            assertThat(resultado.elegivel()).isFalse();
        }

        @Test
        @DisplayName("deve rejeitar quando investimentos não forem informados")
        void semInvestimento_deveRejeitar() {
            var resultado = service.validarElegibilidadeOferta(TipoOferta.B, new BigDecimal("20000"), null, null);
            assertThat(resultado.elegivel()).isFalse();
            assertThat(resultado.motivo()).contains("Oferta B");
        }
    }

    @Nested
    @DisplayName("validarElegibilidadeOferta — Oferta C")
    class OfertaC {

        @Test
        @DisplayName("deve aprovar quando renda > R$ 50.000 e conta corrente > 2 anos")
        void criteriosAtendidos_deveAprovar() {
            var resultado = service.validarElegibilidadeOferta(TipoOferta.C, new BigDecimal("60000"), null, 5);
            assertThat(resultado.elegivel()).isTrue();
        }

        @Test
        @DisplayName("deve rejeitar quando renda for insuficiente")
        void rendaInsuficiente_deveRejeitar() {
            var resultado = service.validarElegibilidadeOferta(TipoOferta.C, new BigDecimal("40000"), null, 5);
            assertThat(resultado.elegivel()).isFalse();
        }

        @Test
        @DisplayName("deve rejeitar quando tempo de conta for exatamente 2 anos (limite não incluso)")
        void tempoContaExatamenteNoLimite_deveRejeitar() {
            var resultado = service.validarElegibilidadeOferta(TipoOferta.C, new BigDecimal("60000"), null, 2);
            assertThat(resultado.elegivel()).isFalse();
        }

        @Test
        @DisplayName("deve rejeitar quando tempo de conta for insuficiente")
        void tempoContaInsuficiente_deveRejeitar() {
            var resultado = service.validarElegibilidadeOferta(TipoOferta.C, new BigDecimal("60000"), null, 1);
            assertThat(resultado.elegivel()).isFalse();
            assertThat(resultado.motivo()).contains("Oferta C");
        }

        @Test
        @DisplayName("deve rejeitar quando tempo de conta não for informado")
        void semTempoContaInformado_deveRejeitar() {
            var resultado = service.validarElegibilidadeOferta(TipoOferta.C, new BigDecimal("60000"), null, null);
            assertThat(resultado.elegivel()).isFalse();
        }
    }

    @Nested
    @DisplayName("filtrarBeneficiosElegiveis")
    class FiltrarBeneficios {

        @Test
        @DisplayName("Oferta A — deve remover SALA_VIP e SEGURO_VIAGEM")
        void ofertaA_deveRemoverBeneficiosExclusivos() {
            var solicitados = List.of(TipoBeneficio.CASHBACK, TipoBeneficio.SALA_VIP, TipoBeneficio.SEGURO_VIAGEM);
            var resultado = service.filtrarBeneficiosElegiveis(TipoOferta.A, solicitados);
            assertThat(resultado).containsExactly(TipoBeneficio.CASHBACK);
        }

        @Test
        @DisplayName("Oferta B — deve permitir SALA_VIP mas não SEGURO_VIAGEM")
        void ofertaB_devePermitirSalaVipMasNaoSeguro() {
            var solicitados = List.of(TipoBeneficio.CASHBACK, TipoBeneficio.SALA_VIP, TipoBeneficio.SEGURO_VIAGEM);
            var resultado = service.filtrarBeneficiosElegiveis(TipoOferta.B, solicitados);
            assertThat(resultado).containsExactlyInAnyOrder(TipoBeneficio.CASHBACK, TipoBeneficio.SALA_VIP);
            assertThat(resultado).doesNotContain(TipoBeneficio.SEGURO_VIAGEM);
        }

        @Test
        @DisplayName("Oferta C — deve permitir todos os benefícios")
        void ofertaC_devePermitirTodos() {
            var solicitados = List.of(TipoBeneficio.PONTOS, TipoBeneficio.SALA_VIP, TipoBeneficio.SEGURO_VIAGEM);
            var resultado = service.filtrarBeneficiosElegiveis(TipoOferta.C, solicitados);
            assertThat(resultado).containsExactlyInAnyOrder(TipoBeneficio.PONTOS, TipoBeneficio.SALA_VIP, TipoBeneficio.SEGURO_VIAGEM);
        }

        @Test
        @DisplayName("deve retornar lista vazia quando nenhum benefício for elegível")
        void nenhumElegivel_deveRetornarListaVazia() {
            var solicitados = List.of(TipoBeneficio.SALA_VIP, TipoBeneficio.SEGURO_VIAGEM);
            var resultado = service.filtrarBeneficiosElegiveis(TipoOferta.A, solicitados);
            assertThat(resultado).isEmpty();
        }
    }
}
