package com.categorizacartao.application.usecase;

import com.categorizacartao.application.port.in.PropostaCommand;
import com.categorizacartao.application.port.out.ContaCartaoRepositoryPort;
import com.categorizacartao.application.port.out.EventoRepositoryPort;
import com.categorizacartao.application.port.out.PropostaRepositoryPort;
import com.categorizacartao.domain.entity.ContaCartao;
import com.categorizacartao.domain.entity.EventoProposta;
import com.categorizacartao.domain.entity.Proposta;
import com.categorizacartao.domain.enums.StatusProposta;
import com.categorizacartao.domain.enums.TipoBeneficio;
import com.categorizacartao.domain.enums.TipoOferta;
import com.categorizacartao.domain.exception.PropostaException;
import com.categorizacartao.domain.service.ElegibilidadeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProcessarPropostaUseCaseImpl")
class ProcessarPropostaUseCaseImplTest {

    @Mock private PropostaRepositoryPort propostaRepository;
    @Mock private ContaCartaoRepositoryPort contaCartaoRepository;
    @Mock private EventoRepositoryPort eventoRepository;

    private ProcessarPropostaUseCaseImpl useCase;

    @BeforeEach
    void setUp() {
        useCase = new ProcessarPropostaUseCaseImpl(
                propostaRepository,
                contaCartaoRepository,
                eventoRepository,
                new ElegibilidadeService()
        );
        lenient().when(propostaRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        lenient().when(eventoRepository.save(any())).thenAnswer(i -> i.getArgument(0));
    }

    @Nested
    @DisplayName("validação de conflito de benefícios")
    class ConflitosBeneficios {

        @Test
        @DisplayName("deve lançar exceção antes de persistir quando CASHBACK e PONTOS forem solicitados juntos")
        void cashbackEPontos_deveLancarExcecaoSemPersistir() {
            var command = commandOfertaA(List.of(TipoBeneficio.CASHBACK, TipoBeneficio.PONTOS));

            assertThatThrownBy(() -> useCase.processarProposta(command))
                    .isInstanceOf(PropostaException.class)
                    .hasMessageContaining("mutuamente exclusivos");

            verify(propostaRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("validação de elegibilidade")
    class Elegibilidade {

        @Test
        @DisplayName("deve salvar proposta como REJEITADA e não criar conta quando renda for insuficiente")
        void rendaInsuficiente_deveRejeitarSemCriarConta() {
            var command = new PropostaCommand("João", "123.456.789-00",
                    new BigDecimal("500"), null, null, TipoOferta.A, List.of(TipoBeneficio.CASHBACK));

            Proposta resultado = useCase.processarProposta(command);

            assertThat(resultado.getStatus()).isEqualTo(StatusProposta.REJEITADA);
            assertThat(resultado.getMotivoRejeicao()).isNotBlank();
            verify(contaCartaoRepository, never()).save(any());
        }

        @Test
        @DisplayName("deve salvar proposta como REJEITADA para Oferta B sem investimentos")
        void ofertaB_semInvestimentos_deveRejeitar() {
            var command = new PropostaCommand("João", "123.456.789-00",
                    new BigDecimal("20000"), null, null, TipoOferta.B, List.of(TipoBeneficio.CASHBACK));

            Proposta resultado = useCase.processarProposta(command);

            assertThat(resultado.getStatus()).isEqualTo(StatusProposta.REJEITADA);
            verify(contaCartaoRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("aprovação de proposta")
    class Aprovacao {

        @BeforeEach
        void setUpConta() {
            when(contaCartaoRepository.save(any())).thenAnswer(i -> {
                ContaCartao conta = i.getArgument(0);
                conta.setNumeroCartao("1234-5678-9012-3456");
                return conta;
            });
        }

        @Test
        @DisplayName("deve aprovar proposta e criar conta cartão para Oferta A elegível")
        void ofertaA_elegivel_deveAprovarECriarConta() {
            var command = commandOfertaA(List.of(TipoBeneficio.CASHBACK));

            Proposta resultado = useCase.processarProposta(command);

            assertThat(resultado.getStatus()).isEqualTo(StatusProposta.APROVADA);
            assertThat(resultado.getContaCartao()).isNotNull();
            verify(contaCartaoRepository).save(any());
        }

        @Test
        @DisplayName("deve ativar apenas CASHBACK para Oferta A quando SALA_VIP for solicitado")
        void ofertaA_comSalaVip_deveAtivarSomenenteCashback() {
            var command = commandOfertaA(List.of(TipoBeneficio.CASHBACK, TipoBeneficio.SALA_VIP));

            Proposta resultado = useCase.processarProposta(command);

            assertThat(resultado.getStatus()).isEqualTo(StatusProposta.APROVADA);
            var beneficiosAtivados = resultado.getContaCartao().getBeneficiosAtivados();
            assertThat(beneficiosAtivados).hasSize(1);
            assertThat(beneficiosAtivados.get(0).getTipoBeneficio()).isEqualTo(TipoBeneficio.CASHBACK);
        }

        @Test
        @DisplayName("deve ativar CASHBACK e SALA_VIP para Oferta B elegível")
        void ofertaB_elegivel_deveAtivarBeneficiosCabíveis() {
            var command = new PropostaCommand("Maria", "111.222.333-44",
                    new BigDecimal("20000"), new BigDecimal("8000"), null,
                    TipoOferta.B, List.of(TipoBeneficio.CASHBACK, TipoBeneficio.SALA_VIP));

            Proposta resultado = useCase.processarProposta(command);

            assertThat(resultado.getStatus()).isEqualTo(StatusProposta.APROVADA);
            var tipos = resultado.getContaCartao().getBeneficiosAtivados().stream()
                    .map(b -> b.getTipoBeneficio()).toList();
            assertThat(tipos).containsExactlyInAnyOrder(TipoBeneficio.CASHBACK, TipoBeneficio.SALA_VIP);
        }

        @Test
        @DisplayName("deve registrar eventos ao longo do fluxo de aprovação")
        void deveRegistrarEventos() {
            var command = commandOfertaA(List.of(TipoBeneficio.CASHBACK));

            useCase.processarProposta(command);

            verify(eventoRepository, atLeast(3)).save(any(EventoProposta.class));
        }
    }

    private PropostaCommand commandOfertaA(List<TipoBeneficio> beneficios) {
        return new PropostaCommand("João Silva", "123.456.789-00",
                new BigDecimal("2000"), null, null, TipoOferta.A, beneficios);
    }
}
