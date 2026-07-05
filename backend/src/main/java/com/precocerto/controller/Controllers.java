package com.precoperto.controller;

import com.precoperto.dto.AuthDTOs.*;
import com.precoperto.dto.ProdutoDTOs.ProdutoResponse;
import com.precoperto.entity.*;
import com.precoperto.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

// ─── AuthController ──────────────────────────────────────
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
class AuthController {

    private final AuthService authService;

    @PostMapping("/registrar")
    public ResponseEntity<AuthResponse> registrar(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(authService.registrar(request));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}

// ─── SupermercadoController ──────────────────────────────
@RestController
@RequestMapping("/api/supermercados")
@RequiredArgsConstructor
class SupermercadoController {

    private final ProdutoService produtoService;

    // GET /api/supermercados — lista os supermercados (populados pelo admin)
    @GetMapping
    public ResponseEntity<List<Supermercado>> listar() {
        return ResponseEntity.ok(produtoService.listarSupermercados());
    }
}

// ─── ProdutoController ───────────────────────────────────
@RestController
@RequestMapping("/api/produtos")
@RequiredArgsConstructor
class ProdutoController {

    private final ProdutoService produtoService;

    // GET /api/produtos/buscar?q=leite&lat=-20.13&lng=-40.31&raio=5000
    // Busca por similaridade de nome em supermercados próximos.
    @GetMapping("/buscar")
    public ResponseEntity<List<ProdutoResponse>> buscar(
            @RequestParam String q,
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "5000") double raio
    ) {
        return ResponseEntity.ok(produtoService.buscarPorNome(q, lat, lng, raio));
    }

    // GET /api/produtos/barcode/7891234000001?lat=&lng=&raio=
    @GetMapping("/barcode/{codigo}")
    public ResponseEntity<List<ProdutoResponse>> buscarPorBarcode(
            @PathVariable String codigo,
            @RequestParam double lat,
            @RequestParam double lng,
            @RequestParam(defaultValue = "5000") double raio
    ) {
        return ResponseEntity.ok(produtoService.buscarPorCodBarras(codigo, lat, lng, raio));
    }

    // POST /api/produtos — registra produto + preço (exige JWT)
    @PostMapping
    public ResponseEntity<ProdutoResponse> registrar(
            @RequestParam String nome,
            @RequestParam(required = false) String marca,
            @RequestParam(required = false) String codBarras,
            @RequestParam(defaultValue = "UNIDADE") String tipoVenda,
            @RequestParam(defaultValue = "1") BigDecimal quantidade,
            @RequestParam(defaultValue = "UN") String unidadeMedida,
            @RequestParam BigDecimal preco,
            @RequestParam Long supermercadoId,
            @RequestParam(required = false) MultipartFile foto,
            Authentication auth
    ) throws IOException {
        String email = auth.getName();
        return ResponseEntity.ok(
                produtoService.registrarProduto(
                        nome, marca, codBarras, tipoVenda, quantidade,
                        unidadeMedida, preco, supermercadoId, email, foto
                )
        );
    }
}
