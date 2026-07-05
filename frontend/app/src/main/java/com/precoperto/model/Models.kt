package com.precoperto.model

/**
 * Produto no modelo atual: cada produto pertence a um único supermercado
 * (Supermercado 1:N Produto) e o preço é um atributo do próprio produto.
 * Os campos de embalagem (forma de venda, quantidade e unidade de medida)
 * especificam exatamente o que está sendo precificado — por exemplo, um pacote
 * de 400 g de pão de queijo congelado ou 1 kg de pão de queijo vendido a granel.
 *
 * O campo [distanciaMetros] é calculado pelo servidor a partir da localização
 * do usuário até o supermercado ao qual o produto pertence.
 */
data class Produto(
    val id: Long,
    val nome: String,
    val marca: String?,
    val codBarras: String?,
    val fotoUrl: String?,
    val tipoVenda: String,        // UNIDADE | PESO | PACOTE
    val quantidade: Double,       // ex.: 400 (g), 1 (un), 1 (kg)
    val unidadeMedida: String,    // UN | G | KG | ML | L
    val preco: Double,
    val supermercadoId: Long,
    val supermercadoNome: String,
    val distanciaMetros: Double?,
    val atualizadoEm: String?
) {
    /**
     * Preço normalizado para uma unidade base, usado no critério de custo-benefício:
     *  - peso (G/KG)  → R$ por quilograma
     *  - volume (ML/L) → R$ por litro
     *  - unidade (UN) → R$ por unidade
     * Quanto menor o valor, melhor o custo-benefício.
     */
    fun precoPorUnidadeBase(): Double {
        if (quantidade <= 0.0) return preco
        return when (unidadeMedida.uppercase()) {
            "G"  -> preco / (quantidade / 1000.0)   // por kg
            "KG" -> preco / quantidade              // por kg
            "ML" -> preco / (quantidade / 1000.0)   // por litro
            "L"  -> preco / quantidade              // por litro
            else -> preco / quantidade              // por unidade
        }
    }

    /** Rótulo da unidade base correspondente (kg, L ou un). */
    fun rotuloUnidadeBase(): String = when (unidadeMedida.uppercase()) {
        "G", "KG" -> "kg"
        "ML", "L" -> "L"
        else      -> "un"
    }

    /** Descrição amigável da embalagem, ex.: "400 g (pacote)" ou "1 kg (a granel)". */
    fun descricaoEmbalagem(): String {
        val qtd = if (quantidade % 1.0 == 0.0) quantidade.toInt().toString()
                  else quantidade.toString().trimEnd('0').trimEnd('.')
        val forma = when (tipoVenda.uppercase()) {
            "PESO"   -> "a granel"
            "PACOTE" -> "pacote"
            else     -> "unidade"
        }
        return "$qtd ${unidadeMedida.lowercase()} ($forma)"
    }
}

/** Supermercado, cadastrado pelo administrador do sistema. */
data class Supermercado(
    val id: Long,
    val nome: String,
    val endereco: String?
)

data class Usuario(
    val nome: String,
    val email: String
)

// Resposta do login/registro
data class AuthResponse(
    val token: String,
    val nome: String,
    val email: String
)

// Requisição de login
data class LoginRequest(
    val email: String,
    val senha: String
)

// Requisição de registro
data class RegisterRequest(
    val nome: String,
    val email: String,
    val senha: String
)
