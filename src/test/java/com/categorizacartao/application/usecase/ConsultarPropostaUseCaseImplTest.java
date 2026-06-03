package com.categorizacartao.application.usecase;

import com.categorizacartao.application.port.out.PropostaRepositoryPort;
import com.categorizacartao.domain.entity.Proposta;
import com.categorizacartao.domain.enums.StatusProposta;
import com.categorizacartao.domain.enums.TipoOferta;
import com.categorizacartao.domain.exception.PropostaNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ConsultarPropostaUseCaseImpl")
class ConsultarPropostaUseCaseImplTest {

    @Mock private PropostaRepositoryPort propostaRepository;
    @InjectMocks private ConsultarPropostaUseCaseImpl useCase;

    @Test
    @DisplayName("deve retornar a proposta quando o ID existir")
    void idExistente_deveRetornarProposta() {
        Proposta proposta = Proposta.builder()
                .id(1L)
                .nomeCliente("Ana Silva")
                .tipoOferta(TipoOferta.A)
                .status(StatusProposta.APROVADA)
                .build();

        when(propostaRepository.findById(1L)).thenReturn(Optional.of(proposta));

        Proposta resultado = useCase.consultarProposta(1L);

        assertThat(resultado.getId()).isEqualTo(1L);
        assertThat(resultado.getNomeCliente()).isEqualTo("Ana Silva");
        assertThat(resultado.getStatus()).isEqualTo(StatusProposta.APROVADA);
    }

    @Test
    @DisplayName("deve lançar PropostaNotFoundException quando o ID não existir")
    void idInexistente_deveLancarExcecao() {
        when(propostaRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> useCase.consultarProposta(99L))
                .isInstanceOf(PropostaNotFoundException.class)
                .hasMessageContaining("99");
    }
}
