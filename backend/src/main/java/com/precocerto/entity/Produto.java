package com.precoperto.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "produtos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Produto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(length = 100)
    private String marca;

    @Column(name = "cod_barras", length = 30)
    private String codBarras;

    @Column(name = "foto_url", length = 500)
    private String fotoUrl;

    // --- Forma de venda / embalagem ---
    // tipo_venda: UNIDADE | PESO | PACOTE
    @Column(name = "tipo_venda", nullable = false, length = 20)
    private String tipoVenda;

    // quantidade da embalagem (ex: 400 para 400g, 1 para 1 unidade)
    @Column(nullable = false, precision = 10, scale = 3)
    private BigDecimal quantidade;

    // unidade_medida: UN | G | KG | ML | L
    @Column(name = "unidade_medida", nullable = false, length = 5)
    private String unidadeMedida;

    // --- Preço (substitui a antiga entidade Preco) ---
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    // --- Relacionamentos ---
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "supermercado_id", nullable = false)
    private Supermercado supermercado;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @UpdateTimestamp
    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;
}
