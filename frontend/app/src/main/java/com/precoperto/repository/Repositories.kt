package com.precoperto.repository

import com.precoperto.model.*
import com.precoperto.network.service.ApiService
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

sealed class Result<out T> {
    data class Success<T>(val data: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}

class AuthRepository(private val api: ApiService) {

    suspend fun login(email: String, senha: String): Result<AuthResponse> = try {
        val response = api.login(LoginRequest(email, senha))
        if (response.isSuccessful && response.body() != null)
            Result.Success(response.body()!!)
        else
            Result.Error("Email ou senha inválidos")
    } catch (e: Exception) {
        Result.Error("Erro de conexão: ${e.localizedMessage}")
    }

    suspend fun registrar(nome: String, email: String, senha: String): Result<AuthResponse> = try {
        val response = api.registrar(RegisterRequest(nome, email, senha))
        if (response.isSuccessful && response.body() != null)
            Result.Success(response.body()!!)
        else
            Result.Error("Erro ao criar conta. Tente novamente.")
    } catch (e: Exception) {
        Result.Error("Erro de conexão: ${e.localizedMessage}")
    }
}

class ProdutoRepository(private val api: ApiService) {

    /** Busca por nome em supermercados próximos. Cada item já traz preço, supermercado e distância. */
    suspend fun buscarPorNome(
        query: String, lat: Double, lng: Double, raio: Double = 5000.0
    ): Result<List<Produto>> = try {
        val response = api.buscarProdutos(query, lat, lng, raio)
        if (response.isSuccessful)
            Result.Success(response.body() ?: emptyList())
        else
            Result.Error("Erro ao buscar produtos")
    } catch (e: Exception) {
        Result.Error("Erro de conexão: ${e.localizedMessage}")
    }

    /** Busca por código de barras em supermercados próximos. */
    suspend fun buscarPorBarcode(
        codigo: String, lat: Double, lng: Double, raio: Double = 5000.0
    ): Result<List<Produto>> = try {
        val response = api.buscarPorBarcode(codigo, lat, lng, raio)
        if (response.isSuccessful)
            Result.Success(response.body() ?: emptyList())
        else
            Result.Error("Erro ao buscar produto por código")
    } catch (e: Exception) {
        Result.Error("Erro de conexão: ${e.localizedMessage}")
    }

    suspend fun listarSupermercados(): Result<List<Supermercado>> = try {
        val response = api.listarSupermercados()
        if (response.isSuccessful)
            Result.Success(response.body() ?: emptyList())
        else
            Result.Error("Erro ao carregar supermercados")
    } catch (e: Exception) {
        Result.Error("Erro de conexão: ${e.localizedMessage}")
    }

    /** Registra um novo produto (com preço) em um supermercado. */
    suspend fun criarProduto(
        nome: String,
        marca: String?,
        codBarras: String?,
        tipoVenda: String,
        quantidade: Double,
        unidadeMedida: String,
        preco: Double,
        supermercadoId: Long,
        fotoFile: File?
    ): Result<Produto> = try {
        fun texto(v: String): RequestBody = v.toRequestBody("text/plain".toMediaTypeOrNull())

        val fotoPart = fotoFile?.let {
            val reqBody = it.asRequestBody("image/*".toMediaTypeOrNull())
            MultipartBody.Part.createFormData("foto", it.name, reqBody)
        }

        val response = api.criarProduto(
            nome = texto(nome),
            marca = marca?.let { texto(it) },
            codBarras = codBarras?.let { texto(it) },
            tipoVenda = texto(tipoVenda),
            quantidade = texto(quantidade.toString()),
            unidadeMedida = texto(unidadeMedida),
            preco = texto(preco.toString()),
            supermercadoId = texto(supermercadoId.toString()),
            foto = fotoPart
        )
        if (response.isSuccessful && response.body() != null)
            Result.Success(response.body()!!)
        else
            Result.Error("Erro ao salvar produto")
    } catch (e: Exception) {
        Result.Error("Erro de conexão: ${e.localizedMessage}")
    }
}
