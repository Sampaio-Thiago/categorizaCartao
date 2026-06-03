package com.categorizacartao.adapter.in.web.dto;

import com.categorizacartao.domain.enums.TipoBeneficio;
import com.categorizacartao.domain.enums.TipoOferta;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
@Schema(description = "Dados para submissão de proposta de cartão")
public class PropostaRequest {

    @NotBlank(message = "Nome do cliente é obrigatório")
    @Schema(description = "Nome completo do cliente", example = "João da Silva")
    private String nomeCliente;

    @NotBlank(message = "CPF é obrigatório")
    @Pattern(regexp = "\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}", message = "CPF deve estar no formato 000.000.000-00")
    @Schema(description = "CPF do cliente", example = "123.456.789-00")
    private String cpf;

    @NotNull(message = "Renda é obrigatória")
    @Positive(message = "Renda deve ser positiva")
    @Schema(description = "Renda mensal em reais", example = "5000.00")
    private BigDecimal renda;

    @PositiveOrZero(message = "Investimentos não podem ser negativos")
    @Schema(description = "Total de investimentos em reais (necessário para Oferta B)", example = "10000.00")
    private BigDecimal investimentos;

    @PositiveOrZero(message = "Tempo de conta não pode ser negativo")
    @Schema(description = "Tempo de conta corrente em anos (necessário para Oferta C)", example = "3")
    private Integer tempoContaCorrenteAnos;

    @NotNull(message = "Tipo de oferta é obrigatório")
    @Schema(description = "Oferta de cartão desejada", example = "A")
    private TipoOferta tipoOferta;

    @NotEmpty(message = "Selecione ao menos um benefício")
    @Schema(description = "Lista de benefícios desejados", example = "[\"CASHBACK\", \"SALA_VIP\"]")
    private List<TipoBeneficio> beneficiosSolicitados;
}
