package com.precoperto.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Objetos de transferência de dados (DTOs) relacionados a produtos.
 *
 * No modelo atual, cada produto pertence a um único supermercado (Supermercado 1:N Produto)
 * e o preço é um atributo do próprio produto. A resposta inclui os dados de embalagem
 * (forma de venda, quantidade e unidade de medida), o preço, o supermercado ao qual o
 * produto pertence e a distância, em metros, entre o usuário e esse supermercado.
 */
public class ProdutoDTOs {

    @Getter
    @AllArgsConstructor
    public static class ProdutoResponse {
        private Long id;
        private String nome;
        private String marca;
        private String codBarras;
        private String fotoUrl;
        private String tipoVenda;        // UNIDADE | PESO | PACOTE
        private BigDecimal quantidade;   // ex.: 400 (g), 1 (un), 1 (kg)
        private String unidadeMedida;    // UN | G | KG | ML | L
        private BigDecimal preco;
        private Long supermercadoId;
        private String supermercadoNome;
        private Double distanciaMetros;  // distância até o supermercado, calculada no servidor
        private LocalDateTime atualizadoEm;
    }
}
