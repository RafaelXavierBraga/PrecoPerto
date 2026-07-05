package com.precoperto.ui.buscar

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.precoperto.network.RetrofitClient
import com.precoperto.repository.AuthRepository
import com.precoperto.repository.ProdutoRepository
import com.precoperto.security.TokenManager
import com.precoperto.util.LocationHelper
import com.precoperto.viewmodel.BuscarViewModel
import com.precoperto.viewmodel.PerfilViewModel
import com.precoperto.viewmodel.RegistrarViewModel

class BuscarViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val tokenManager = TokenManager(context)
        val api = RetrofitClient.create(tokenManager)
        val locationHelper = LocationHelper(context)
        @Suppress("UNCHECKED_CAST")
        return BuscarViewModel(ProdutoRepository(api), locationHelper) as T
    }
}

class RegistrarViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val tokenManager = TokenManager(context)
        val api = RetrofitClient.create(tokenManager)
        val locationHelper = LocationHelper(context)
        @Suppress("UNCHECKED_CAST")
        return RegistrarViewModel(ProdutoRepository(api), locationHelper) as T
    }
}

class PerfilViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val tokenManager = TokenManager(context)
        val api = RetrofitClient.create(tokenManager)
        @Suppress("UNCHECKED_CAST")
        return PerfilViewModel(AuthRepository(api), tokenManager) as T
    }
}
