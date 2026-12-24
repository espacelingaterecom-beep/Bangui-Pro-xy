package com.example.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

enum class NetworkState {
    ONLINE,
    LIMITED,
    OFFLINE,
}

/**
 * Observes real device network connectivity via Android ConnectivityManager.
 */
object NetworkMonitor {
    fun currentState(context: Context): NetworkState {
        val cm = context.getSystemService(ConnectivityManager::class.java) ?: return NetworkState.OFFLINE
        val network = cm.activeNetwork ?: return NetworkState.OFFLINE
        val caps = cm.getNetworkCapabilities(network) ?: return NetworkState.OFFLINE
        return classify(caps)
    }

    fun observe(context: Context): Flow<NetworkState> = callbackFlow {
        val cm = context.getSystemService(ConnectivityManager::class.java)
        if (cm == null) {
            trySend(NetworkState.OFFLINE)
            close()
            return@callbackFlow
        }

        trySend(currentState(context))

        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(currentState(context))
            }

            override fun onLost(network: Network) {
                trySend(currentState(context))
            }

            override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
                trySend(classify(networkCapabilities))
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        runCatching { cm.registerNetworkCallback(request, callback) }
            .onFailure { trySend(currentState(context)) }

        awaitClose {
            runCatching { cm.unregisterNetworkCallback(callback) }
        }
    }.distinctUntilChanged()

    private fun classify(caps: NetworkCapabilities): NetworkState {
        val hasInternet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
        return when {
            hasInternet && validated -> NetworkState.ONLINE
            hasInternet -> NetworkState.LIMITED
            else -> NetworkState.OFFLINE
        }
    }
}
