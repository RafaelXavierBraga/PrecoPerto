package com.precoperto.service;

import com.precoperto.dto.ProdutoDTOs.ProdutoResponse;
import com.precoperto.entity.Produto;
import com.precoperto.entity.Supermercado;
import com.precoperto.entity.Usuario;
import com.precoperto.repository.ProdutoRepository;
import com.precoperto.repository.SupermercadoRepository;
import com.precoperto.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.locationtech.jts.geom.Point;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProdutoService {

    private final ProdutoRepository produtoRepository;
    private final SupermercadoRepository supermercadoRepository;
    private final UsuarioRepository usuarioRepository;

    private static final double RAIO_PADRAO_METROS = 5000;
    private static final double RAIO_TERRA_METROS = 6_371_000.0;

    /**
     * Busca produtos por similaridade de nome, em supermercados próximos.
     * Permite comparar o mesmo produto (ou similares) entre vários supermercados.
     * Retorna DTOs já com o nome do supermercado e a distância até o usuário.
     */
    @Transactional(readOnly = true)
    public List<ProdutoResponse> buscarPorNome(String termo, double lat, double lng, double raio) {
        return produtoRepository.buscarPorNomeProximos(termo, lat, lng, raio)
                .stream()
                .map(p -> toResponse(p, lat, lng))
                .toList();
    }

    /**
     * Busca produtos por código de barras, em supermercados próximos.
     */
    @Transactional(readOnly = true)
    public List<ProdutoResponse> buscarPorCodBarras(String codBarras, double lat, double lng, double raio) {
        return produtoRepository.buscarPorBarcodeProximos(codBarras, lat, lng, raio)
                .stream()
                .map(p -> toResponse(p, lat, lng))
                .toList();
    }

    /**
     * Registra o preço de um produto em um supermercado seguindo a política de upsert:
     * se já existir, naquele supermercado, um produto com o mesmo código de barras
     * (ou, na ausência de código, com o mesmo nome), o registro existente é atualizado
     * com o novo preço e demais dados; caso contrário, um novo produto é inserido.
     * Dessa forma mantém-se apenas o preço mais recente de cada produto por supermercado,
     * sem gerar duplicatas, e a busca por nome continua funcionando normalmente.
     */
    @Transactional
    public ProdutoResponse registrarProduto(
            String nome, String marca, String codBarras,
            String tipoVenda, BigDecimal quantidade, String unidadeMedida,
            BigDecimal preco, Long supermercadoId, String emailUsuario,
            MultipartFile foto
    ) throws IOException {

        Supermercado supermercado = supermercadoRepository.findById(supermercadoId)
                .orElseThrow(() -> new IllegalArgumentException("Supermercado não encontrado"));

        Usuario usuario = usuarioRepository.findByEmail(emailUsuario)
                .orElseThrow(() -> new IllegalArgumentException("Usuário não encontrado"));

        // ── Localiza um produto já existente neste supermercado (upsert) ──
        Produto produto = null;
        boolean temCodBarras = codBarras != null && !codBarras.isBlank();
        if (temCodBarras) {
            produto = produtoRepository
                    .findFirstBySupermercadoIdAndCodBarras(supermercadoId, codBarras)
                    .orElse(null);
        }
        if (produto == null) {
            // Sem código de barras (ou nenhum correspondente): tenta casar pelo nome,
            // preservando o funcionamento da busca por nome sem criar duplicatas.
            produto = produtoRepository
                    .findFirstBySupermercadoIdAndNomeIgnoreCase(supermercadoId, nome)
                    .orElse(null);
        }

        if (produto == null) {
            // INSERT: produto novo neste supermercado
            produto = Produto.builder()
                    .supermercado(supermercado)
                    .build();
        }

        // Atualiza/define os campos (UPDATE no upsert, ou preenchimento no insert)
        produto.setNome(nome);
        produto.setMarca(marca);
        produto.setCodBarras(temCodBarras ? codBarras : produto.getCodBarras());
        produto.setTipoVenda(tipoVenda != null ? tipoVenda : "UNIDADE");
        produto.setQuantidade(quantidade != null ? quantidade : BigDecimal.ONE);
        produto.setUnidadeMedida(unidadeMedida != null ? unidadeMedida : "UN");
        produto.setPreco(preco);
        produto.setUsuario(usuario);   // registra o último usuário a atualizar o preço

        if (foto != null && !foto.isEmpty()) {
            produto.setFotoUrl(salvarFoto(foto));
        }

        Produto salvo = produtoRepository.save(produto);
        // Sem coordenada do usuário no momento do registro, a distância não se aplica.
        return toResponse(salvo, null, null);
    }

    /**
     * Lista todos os supermercados cadastrados (populados pelo admin).
     */
    @Transactional(readOnly = true)
    public List<Supermercado> listarSupermercados() {
        return supermercadoRepository.findAll();
    }

    // ─── Mapeamento e utilidades ──────────────────────────────────────────

    private ProdutoResponse toResponse(Produto p, Double lat, Double lng) {
        Supermercado s = p.getSupermercado();
        Double distancia = null;
        if (lat != null && lng != null && s.getLocalizacao() != null) {
            Point ponto = s.getLocalizacao();   // X = longitude, Y = latitude
            distancia = distanciaHaversine(lat, lng, ponto.getY(), ponto.getX());
        }
        return new ProdutoResponse(
                p.getId(), p.getNome(), p.getMarca(), p.getCodBarras(), p.getFotoUrl(),
                p.getTipoVenda(), p.getQuantidade(), p.getUnidadeMedida(), p.getPreco(),
                s.getId(), s.getNome(), distancia, p.getAtualizadoEm()
        );
    }

    /** Distância em metros entre dois pontos geográficos (fórmula de Haversine). */
    private double distanciaHaversine(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        return RAIO_TERRA_METROS * (2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a)));
    }

    private String salvarFoto(MultipartFile foto) throws IOException {
        String dir = "uploads/produtos";
        Files.createDirectories(Paths.get(dir));
        String nomeArquivo = UUID.randomUUID() + "_" + foto.getOriginalFilename();
        Path destino = Paths.get(dir, nomeArquivo);
        Files.copy(foto.getInputStream(), destino, StandardCopyOption.REPLACE_EXISTING);
        return "/uploads/produtos/" + nomeArquivo;
    }
}
