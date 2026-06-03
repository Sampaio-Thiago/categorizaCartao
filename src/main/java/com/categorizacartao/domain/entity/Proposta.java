package com.categorizacartao.domain.entity;

import com.categorizacartao.domain.enums.StatusProposta;
import com.categorizacartao.domain.enums.TipoBeneficio;
import com.categorizacartao.domain.enums.TipoOferta;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "propostas")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Proposta {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nomeCliente;

    @Column(nullable = false)
    private String cpf;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal renda;

    @Column(precision = 15, scale = 2)
    private BigDecimal investimentos;

    @Column
    private Integer tempoContaCorrenteAnos;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoOferta tipoOferta;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "beneficios_solicitados", joinColumns = @JoinColumn(name = "proposta_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "beneficio")
    @Builder.Default
    private List<TipoBeneficio> beneficiosSolicitados = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private StatusProposta status = StatusProposta.PENDENTE;

    @Column(length = 500)
    private String motivoRejeicao;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime dataCriacao = LocalDateTime.now();

    @OneToOne(mappedBy = "proposta", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private ContaCartao contaCartao;

    @OneToMany(mappedBy = "proposta", fetch = FetchType.EAGER)
    @OrderBy("timestamp ASC")
    @Builder.Default
    private List<EventoProposta> eventos = new ArrayList<>();
}
