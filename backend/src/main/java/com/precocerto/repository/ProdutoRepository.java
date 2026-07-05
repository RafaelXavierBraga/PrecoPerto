package com.precoperto.repository;

import com.precoperto.entity.Produto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    /**
     * Localiza um produto já cadastrado em um supermercado pelo código de barras.
     * Usado na operação de upsert quando o produto possui código EAN-13.
     */
    Optional<Produto> findFirstBySupermercadoIdAndCodBarras(Long supermercadoId, String codBarras);

    /**
     * Localiza um produto já cadastrado em um supermercado pelo nome (sem diferenciar
     * maiúsculas de minúsculas). Usado no upsert quando o produto não tem código de barras,
     * de modo que a busca por nome continue funcionando sem gerar registros duplicados.
     */
    Optional<Produto> findFirstBySupermercadoIdAndNomeIgnoreCase(Long supermercadoId, String nome);

    /**
     * Busca produtos por similaridade de nome em supermercados dentro de um raio.
     * Usa pg_trgm (similarity) para encontrar nomes parecidos, mesmo com pequenas
     * diferenças de digitação, sem depender do código de barras (que pode ser nulo).
     * Ordena por proximidade do supermercado (ST_Distance).
     */
    @Query(value = """
        SELECT p.* FROM produtos p
        INNER JOIN supermercados s ON s.id = p.supermercado_id
        WHERE (
            p.nome ILIKE '%' || :termo || '%'
            OR similarity(p.nome, :termo) > 0.3
        )
        AND ST_DWithin(
            s.localizacao::geography,
            ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography,
            :raioMetros
        )
        ORDER BY
            similarity(p.nome, :termo) DESC,
            ST_Distance(
                s.localizacao::geography,
                ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography
            ) ASC
        """, nativeQuery = true)
    List<Produto> buscarPorNomeProximos(
            @Param("termo") String termo,
            @Param("lat") double lat,
            @Param("lng") double lng,
            @Param("raioMetros") double raioMetros
    );

    /**
     * Busca produtos por código de barras em supermercados dentro de um raio,
     * ordenados por proximidade. Usado quando o usuário escaneia um código.
     */
    @Query(value = """
        SELECT p.* FROM produtos p
        INNER JOIN supermercados s ON s.id = p.supermercado_id
        WHERE p.cod_barras = :codBarras
        AND ST_DWithin(
            s.localizacao::geography,
            ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography,
            :raioMetros
        )
        ORDER BY ST_Distance(
            s.localizacao::geography,
            ST_SetSRID(ST_MakePoint(:lng, :lat), 4326)::geography
        ) ASC
        """, nativeQuery = true)
    List<Produto> buscarPorBarcodeProximos(
            @Param("codBarras") String codBarras,
            @Param("lat") double lat,
            @Param("lng") double lng,
            @Param("raioMetros") double raioMetros
    );
}
