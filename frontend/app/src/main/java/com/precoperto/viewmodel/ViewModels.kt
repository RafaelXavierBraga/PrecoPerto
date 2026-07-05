package com.precoperto.viewmodel

import android.location.Location
import androidx.lifecycle.*
import com.precoperto.model.*
import com.precoperto.repository.*
import com.precoperto.security.TokenManager
import com.precoperto.util.LocationHelper
import kotlinx.coroutines.launch
import java.io.File

// ─── BuscarViewModel ─────────────────────────────────────
class BuscarViewModel(
    private val produtoRepo: ProdutoRepository,
    private val locationHelper: LocationHelper
) : ViewModel() {

    enum class Ordenacao { DISTANCIA, PRECO, CUSTO_BENEFICIO }

    // Lista bruta vinda da busca; a lista exibida deriva dela conforme a ordenação.
    private var resultadoBruto: List<Produto> = emptyList()
    private var ordenacaoAtual = Ordenacao.DISTANCIA
    private var ultimaConsulta: String = ""
    private var ultimoCodigo: Boolean = false

    private val _produtos = MutableLiveData<List<Produto>>()
    val produtos: LiveData<List<Produto>> = _produtos

    private val _localizacao = MutableLiveData<Location?>()
    val localizacao: LiveData<Location?> = _localizacao

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _erro = MutableLiveData<String?>()
    val erro: LiveData<String?> = _erro

    fun buscarLocalizacao() = viewModelScope.launch {
        _localizacao.value = locationHelper.getLocalizacao()
    }

    fun buscarPorNome(query: String) = viewModelScope.launch {
        if (query.isBlank()) return@launch
        ultimaConsulta = query
        ultimoCodigo = false
        val loc = _localizacao.value
        val lat = loc?.latitude ?: COORD_PADRAO_LAT
        val lng = loc?.longitude ?: COORD_PADRAO_LNG
        _loading.value = true
        when (val result = produtoRepo.buscarPorNome(query, lat, lng)) {
            is Result.Success -> aplicarResultado(result.data)
            is Result.Error   -> _erro.value = result.message
        }
        _loading.value = false
    }

    fun buscarPorBarcode(codigo: String) = viewModelScope.launch {
        ultimaConsulta = codigo
        ultimoCodigo = true
        val loc = _localizacao.value
        val lat = loc?.latitude ?: COORD_PADRAO_LAT
        val lng = loc?.longitude ?: COORD_PADRAO_LNG
        _loading.value = true
        when (val result = produtoRepo.buscarPorBarcode(codigo, lat, lng)) {
            is Result.Success -> aplicarResultado(result.data)
            is Result.Error   -> _erro.value = result.message
        }
        _loading.value = false
    }

    fun definirOrdenacao(ordenacao: Ordenacao) {
        ordenacaoAtual = ordenacao
        _produtos.value = ordenar(resultadoBruto)
    }

    private fun aplicarResultado(dados: List<Produto>) {
        resultadoBruto = dados
        _produtos.value = ordenar(dados)
    }

    private fun ordenar(lista: List<Produto>): List<Produto> = when (ordenacaoAtual) {
        Ordenacao.DISTANCIA ->
            lista.sortedBy { it.distanciaMetros ?: Double.MAX_VALUE }
        Ordenacao.PRECO ->
            lista.sortedBy { it.preco }
        Ordenacao.CUSTO_BENEFICIO ->
            lista.sortedBy { it.precoPorUnidadeBase() }
    }

    fun limparErro() { _erro.value = null }

    companion object {
        // Coordenadas aproximadas (Serra/ES) usadas quando o GPS ainda não está disponível.
        private const val COORD_PADRAO_LAT = -20.128
        private const val COORD_PADRAO_LNG = -40.308
    }
}

// ─── RegistrarViewModel ──────────────────────────────────
class RegistrarViewModel(
    private val produtoRepo: ProdutoRepository,
    private val locationHelper: LocationHelper
) : ViewModel() {

    private val _supermercados = MutableLiveData<List<Supermercado>>()
    val supermercados: LiveData<List<Supermercado>> = _supermercados

    private val _produtoSalvo = MutableLiveData<Boolean>()
    val produtoSalvo: LiveData<Boolean> = _produtoSalvo

    private val _localizacao = MutableLiveData<Location?>()
    val localizacao: LiveData<Location?> = _localizacao

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _erro = MutableLiveData<String?>()
    val erro: LiveData<String?> = _erro

    fun carregarSupermercados() = viewModelScope.launch {
        when (val result = produtoRepo.listarSupermercados()) {
            is Result.Success -> _supermercados.value = result.data
            is Result.Error   -> _erro.value = result.message
        }
    }

    fun capturarLocalizacao() = viewModelScope.launch {
        _localizacao.value = locationHelper.getLocalizacao()
    }

    fun registrarProduto(
        nome: String,
        marca: String?,
        codBarras: String?,
        tipoVenda: String,
        quantidade: Double,
        unidadeMedida: String,
        preco: Double,
        supermercadoId: Long,
        fotoFile: File?
    ) = viewModelScope.launch {
        _loading.value = true
        when (val result = produtoRepo.criarProduto(
            nome, marca, codBarras, tipoVenda, quantidade,
            unidadeMedida, preco, supermercadoId, fotoFile
        )) {
            is Result.Success -> _produtoSalvo.value = true
            is Result.Error   -> _erro.value = result.message
        }
        _loading.value = false
    }

    fun limparErro() { _erro.value = null }
}

// ─── PerfilViewModel ─────────────────────────────────────
class PerfilViewModel(
    private val authRepo: AuthRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _usuario = MutableLiveData<Usuario?>()
    val usuario: LiveData<Usuario?> = _usuario

    private val _logado = MutableLiveData(false)
    val logado: LiveData<Boolean> = _logado

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _erro = MutableLiveData<String?>()
    val erro: LiveData<String?> = _erro

    fun verificarLogin() = viewModelScope.launch {
        val logado = tokenManager.isLogado()
        _logado.value = logado
        if (logado) {
            _usuario.value = Usuario(
                nome  = tokenManager.getNome() ?: "",
                email = tokenManager.getEmail() ?: ""
            )
        }
    }

    fun login(email: String, senha: String) = viewModelScope.launch {
        _loading.value = true
        when (val result = authRepo.login(email, senha)) {
            is Result.Success -> {
                tokenManager.salvarToken(result.data.token, result.data.nome, result.data.email)
                _usuario.value = Usuario(result.data.nome, result.data.email)
                _logado.value = true
            }
            is Result.Error -> _erro.value = result.message
        }
        _loading.value = false
    }

    fun registrar(nome: String, email: String, senha: String) = viewModelScope.launch {
        _loading.value = true
        when (val result = authRepo.registrar(nome, email, senha)) {
            is Result.Success -> {
                tokenManager.salvarToken(result.data.token, result.data.nome, result.data.email)
                _usuario.value = Usuario(result.data.nome, result.data.email)
                _logado.value = true
            }
            is Result.Error -> _erro.value = result.message
        }
        _loading.value = false
    }

    fun logout() = viewModelScope.launch {
        tokenManager.logout()
        _usuario.value = null
        _logado.value = false
    }

    fun limparErro() { _erro.value = null }
}
