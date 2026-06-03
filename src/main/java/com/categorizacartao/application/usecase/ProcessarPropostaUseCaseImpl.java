package com.categorizacartao.application.usecase;

import com.categorizacartao.application.port.in.ProcessarPropostaUseCase;
import com.categorizacartao.application.port.in.PropostaCommand;
import com.categorizacartao.application.port.out.ContaCartaoRepositoryPort;
import com.categorizacartao.application.port.out.EventoRepositoryPort;
import com.categorizacartao.application.port.out.PropostaRepositoryPort;
import com.categorizacartao.domain.entity.BeneficioAtivado;
import com.categorizacartao.domain.entity.ContaCartao;
import com.categorizacartao.domain.entity.EventoProposta;
import com.categorizacartao.domain.entity.Proposta;
import com.categorizacartao.domain.enums.StatusProposta;
import com.categorizacartao.domain.enums.TipoBeneficio;
import com.categorizacartao.domain.service.ElegibilidadeService;
import com.categorizacartao.domain.service.ResultadoElegibilidade;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
@Transactional
public class ProcessarPropostaUseCaseImpl implements ProcessarPropostaUseCase {

    private final PropostaRepositoryPort propostaRepository;
    private final ContaCartaoRepositoryPort contaCartaoRepository;
    private final EventoRepositoryPort eventoRepository;
    private final ElegibilidadeService elegibilidadeService;

    @Override
    public Proposta processarProposta(PropostaCommand command) {
        elegibilidadeService.validarConflitoBeneficios(command.beneficiosSolicitados());

        Proposta proposta = Proposta.builder()
                .nomeCliente(command.nomeCliente())
                .cpf(command.cpf())
                .renda(command.renda())
                .investimentos(command.investimentos())
                .tempoContaCorrenteAnos(command.tempoContaCorrenteAnos())
                .tipoOferta(command.tipoOferta())
                .beneficiosSolicitados(new ArrayList<>(command.beneficiosSolicitados()))
                .build();

        proposta = propostaRepository.save(proposta);
        registrarEvento(proposta, "Proposta recebida para Oferta " + command.tipoOferta());

        ResultadoElegibilidade resultado = elegibilidadeService.validarElegibilidadeOferta(
                command.tipoOferta(), command.renda(), command.investimentos(), command.tempoContaCorrenteAnos());

        if (!resultado.elegivel()) {
            proposta.setStatus(StatusProposta.REJEITADA);
            proposta.setMotivoRejeicao(resultado.motivo());
            registrarEvento(proposta, "Proposta rejeitada: " + resultado.motivo());
            return propostaRepository.save(proposta);
        }

        registrarEvento(proposta, "Elegibilidade para Oferta " + command.tipoOferta() + " confirmada");

        List<TipoBeneficio> beneficiosElegiveis = elegibilidadeService
                .filtrarBeneficiosElegiveis(command.tipoOferta(), command.beneficiosSolicitados());

        List<TipoBeneficio> beneficiosRemovidos = new ArrayList<>(command.beneficiosSolicitados());
        beneficiosRemovidos.removeAll(beneficiosElegiveis);
        if (!beneficiosRemovidos.isEmpty()) {
            registrarEvento(proposta, "Benefícios não elegíveis para esta oferta: " + beneficiosRemovidos);
        }

        ContaCartao contaCartao = ContaCartao.builder()
                .proposta(proposta)
                .numeroCartao(gerarNumeroCartao())
                .oferta(command.tipoOferta())
                .build();

        for (TipoBeneficio beneficio : beneficiosElegiveis) {
            contaCartao.getBeneficiosAtivados().add(BeneficioAtivado.builder()
                    .contaCartao(contaCartao)
                    .tipoBeneficio(beneficio)
                    .build());
        }

        contaCartao = contaCartaoRepository.save(contaCartao);
        registrarEvento(proposta, "Conta cartão criada: ****-****-****-" + contaCartao.getNumeroCartao().substring(contaCartao.getNumeroCartao().length() - 4));

        for (TipoBeneficio beneficio : beneficiosElegiveis) {
            registrarEvento(proposta, "Benefício ativado: " + beneficio);
        }

        proposta.setStatus(StatusProposta.APROVADA);
        proposta.setContaCartao(contaCartao);
        registrarEvento(proposta, "Proposta aprovada com sucesso");

        return propostaRepository.save(proposta);
    }

    private void registrarEvento(Proposta proposta, String descricao) {
        EventoProposta evento = EventoProposta.builder()
                .proposta(proposta)
                .descricao(descricao)
                .timestamp(LocalDateTime.now())
                .build();
        eventoRepository.save(evento);
        proposta.getEventos().add(evento);
    }

    private String gerarNumeroCartao() {
        Random random = new Random();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 16; i++) {
            if (i > 0 && i % 4 == 0) sb.append("-");
            sb.append(random.nextInt(10));
        }
        return sb.toString();
    }
}
