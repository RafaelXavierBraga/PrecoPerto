package com.precoperto.network.service

import com.precoperto.model.*
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ── Auth ──────────────────────────────────────────────
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/registrar")
    suspend fun registrar(@Body request: RegisterRequest): Response<AuthResponse>

    // ── Supermercados (cadastrados pelo admin) ────────────
    @GET("api/supermercados")
    suspend fun listarSupermercados(): Response<List<Supermercado>>

    // ── Produtos ──────────────────────────────────────────
    // A busca já retorna cada produto com o supermercado a que pertence,
    // seu preço e a distância até o usuário (modelo Supermercado 1:N Produto).
    @GET("api/produtos/buscar")
    suspend fun buscarProdutos(
        @Query("q") query: String,
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("raio") raio: Double = 5000.0
    ): Response<List<Produto>>

    @GET("api/produtos/barcode/{codigo}")
    suspend fun buscarPorBarcode(
        @Path("codigo") codigo: String,
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("raio") raio: Double = 5000.0
    ): Response<List<Produto>>

    // Registro de produto + preço em um supermercado (exige JWT).
    @Multipart
    @POST("api/produtos")
    suspend fun criarProduto(
        @Part("nome") nome: RequestBody,
        @Part("marca") marca: RequestBody?,
        @Part("codBarras") codBarras: RequestBody?,
        @Part("tipoVenda") tipoVenda: RequestBody,
        @Part("quantidade") quantidade: RequestBody,
        @Part("unidadeMedida") unidadeMedida: RequestBody,
        @Part("preco") preco: RequestBody,
        @Part("supermercadoId") supermercadoId: RequestBody,
        @Part foto: MultipartBody.Part?
    ): Response<Produto>
}
