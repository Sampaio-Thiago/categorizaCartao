package com.categorizacartao.adapter.in.web;

import com.categorizacartao.adapter.in.web.dto.PropostaRequest;
import com.categorizacartao.adapter.in.web.dto.PropostaResponse;
import com.categorizacartao.application.port.in.ConsultarPropostaUseCase;
import com.categorizacartao.application.port.in.ProcessarPropostaUseCase;
import com.categorizacartao.application.port.in.PropostaCommand;
import com.categorizacartao.domain.entity.BeneficioAtivado;
import com.categorizacartao.domain.entity.Proposta;
import com.categorizacartao.domain.enums.TipoBeneficio;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/propostas")
@RequiredArgsConstructor
@Tag(name = "Propostas", description = "Gestão de propostas de cartão de crédito")
public class PropostaController {

    private final ProcessarPropostaUseCase processarPropostaUseCase;
    private final ConsultarPropostaUseCase consultarPropostaUseCase;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Submeter proposta de cartão",
               description = "Recebe os dados do cliente, valida elegibilidade e ativa os benefícios cabíveis")
    public PropostaResponse enviarProposta(@Valid @RequestBody PropostaRequest request) {
        PropostaCommand command = toCommand(request);
        Proposta proposta = processarPropostaUseCase.processarProposta(command);
        return toResponse(proposta);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar status de proposta",
               description = "Retorna o status atual e o histórico de eventos de uma proposta")
    public PropostaResponse consultarProposta(@PathVariable Long id) {
        Proposta proposta = consultarPropostaUseCase.consultarProposta(id);
        return toResponse(proposta);
    }

    private PropostaCommand toCommand(PropostaRequest request) {
        return new PropostaCommand(
                request.getNomeCliente(),
                request.getCpf(),
                request.getRenda(),
                request.getInvestimentos(),
                request.getTempoContaCorrenteAnos(),
                request.getTipoOferta(),
                request.getBeneficiosSolicitados()
        );
    }

    private PropostaResponse toResponse(Proposta proposta) {
        List<TipoBeneficio> beneficiosAtivados = proposta.getContaCartao() != null
                ? proposta.getContaCartao().getBeneficiosAtivados().stream()
                        .map(BeneficioAtivado::getTipoBeneficio)
                        .collect(Collectors.toList())
                : Collections.emptyList();

        List<PropostaResponse.EventoDto> historico = proposta.getEventos().stream()
                .map(e -> PropostaResponse.EventoDto.builder()
                        .descricao(e.getDescricao())
                        .timestamp(e.getTimestamp())
                        .build())
                .collect(Collectors.toList());

        return PropostaResponse.builder()
                .id(proposta.getId())
                .nomeCliente(proposta.getNomeCliente())
                .cpfMascarado("***.***.***-**")
                .tipoOferta(proposta.getTipoOferta())
                .status(proposta.getStatus())
                .motivoRejeicao(proposta.getMotivoRejeicao())
                .numeroCartao(proposta.getContaCartao() != null
                        ? proposta.getContaCartao().getNumeroCartao()
                        : null)
                .beneficiosAtivados(beneficiosAtivados)
                .historico(historico)
                .dataCriacao(proposta.getDataCriacao())
                .build();
    }
}
