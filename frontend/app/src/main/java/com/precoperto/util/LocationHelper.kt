package com.precoperto.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.*
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class LocationHelper(context: Context) {

    private val fusedClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    suspend fun getLocalizacao(): Location? = suspendCancellableCoroutine { cont ->
        fusedClient.lastLocation
            .addOnSuccessListener { location -> cont.resume(location) }
            .addOnFailureListener { cont.resume(null) }
    }

    companion object {
        fun calcularDistanciaMetros(
            lat1: Double, lng1: Double,
            lat2: Double, lng2: Double
        ): Float {
            val resultado = FloatArray(1)
            Location.distanceBetween(lat1, lng1, lat2, lng2, resultado)
            return resultado[0]
        }

        fun formatarDistancia(metros: Double): String = when {
            metros < 1000 -> "${metros.toInt()}m"
            else -> String.format("%.1fkm", metros / 1000)
        }
    }
}
