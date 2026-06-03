package com.categorizacartao.adapter.in.web.dto;

import com.categorizacartao.domain.enums.StatusProposta;
import com.categorizacartao.domain.enums.TipoBeneficio;
import com.categorizacartao.domain.enums.TipoOferta;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@Schema(description = "Status e resultado da proposta de cartão")
public class PropostaResponse {

    @Schema(description = "Identificador da proposta")
    private Long id;

    @Schema(description = "Nome do cliente")
    private String nomeCliente;

    @Schema(description = "CPF mascarado do cliente")
    private String cpfMascarado;

    @Schema(description = "Oferta solicitada")
    private TipoOferta tipoOferta;

    @Schema(description = "Status atual da proposta")
    private StatusProposta status;

    @Schema(description = "Motivo da rejeição, quando aplicável")
    private String motivoRejeicao;

    @Schema(description = "Número do cartão gerado, quando aprovado")
    private String numeroCartao;

    @Schema(description = "Benefícios que foram efetivamente ativados")
    private List<TipoBeneficio> beneficiosAtivados;

    @Schema(description = "Histórico de eventos do processo")
    private List<EventoDto> historico;

    @Schema(description = "Data e hora de criação da proposta")
    private LocalDateTime dataCriacao;

    @Data
    @Builder
    public static class EventoDto {
        private String descricao;
        private LocalDateTime timestamp;
    }
}
