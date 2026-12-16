package com.ute.movilstore.ui.hardware.red

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

enum class EstadoRed_mp { CONECTADO_WIFI, CONECTADO_DATOS, SIN_CONEXION }

class ConectividadRepository_mp(context: Context) {

    private val conectividadManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    fun estadoActual(): EstadoRed_mp {
        val red = conectividadManager.activeNetwork ?: return EstadoRed_mp.SIN_CONEXION
        val caps = conectividadManager.getNetworkCapabilities(red) ?: return EstadoRed_mp.SIN_CONEXION
        return when {
            caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> EstadoRed_mp.CONECTADO_WIFI
            caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> EstadoRed_mp.CONECTADO_DATOS
            else -> EstadoRed_mp.SIN_CONEXION
        }
    }

    fun conectividadFlow(): Flow<EstadoRed_mp> = callbackFlow {
        trySend(estadoActual())

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                val caps = conectividadManager.getNetworkCapabilities(network)
                val estado = when {
                    caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
                        -> EstadoRed_mp.CONECTADO_WIFI
                    caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
                        -> EstadoRed_mp.CONECTADO_DATOS
                    else -> EstadoRed_mp.CONECTADO_DATOS
                }
                trySend(estado)
            }

            override fun onLost(network: Network) {
                trySend(EstadoRed_mp.SIN_CONEXION)
            }

            override fun onCapabilitiesChanged(
                network: Network,
                networkCapabilities: NetworkCapabilities
            ) {
                val estado = when {
                    networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ->
                        EstadoRed_mp.CONECTADO_WIFI
                    networkCapabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ->
                        EstadoRed_mp.CONECTADO_DATOS
                    else -> EstadoRed_mp.SIN_CONEXION
                }
                trySend(estado)
            }
        }

        val peticion = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        conectividadManager.registerNetworkCallback(peticion, callback)

        awaitClose {
            conectividadManager.unregisterNetworkCallback(callback)
        }
    }.distinctUntilChanged()
}