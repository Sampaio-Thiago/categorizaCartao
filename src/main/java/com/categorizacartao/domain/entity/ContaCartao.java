package com.categorizacartao.domain.entity;

import com.categorizacartao.domain.enums.TipoOferta;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "contas_cartao")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ContaCartao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "proposta_id", nullable = false)
    private Proposta proposta;

    @Column(nullable = false, unique = true)
    private String numeroCartao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoOferta oferta;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime dataAbertura = LocalDateTime.now();

    @OneToMany(mappedBy = "contaCartao", cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    @Builder.Default
    private List<BeneficioAtivado> beneficiosAtivados = new ArrayList<>();
}
