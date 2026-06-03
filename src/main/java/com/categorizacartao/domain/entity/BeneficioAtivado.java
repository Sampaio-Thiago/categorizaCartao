package com.categorizacartao.domain.entity;

import com.categorizacartao.domain.enums.TipoBeneficio;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "beneficios_ativados")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BeneficioAtivado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conta_cartao_id", nullable = false)
    private ContaCartao contaCartao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoBeneficio tipoBeneficio;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime dataAtivacao = LocalDateTime.now();
}
