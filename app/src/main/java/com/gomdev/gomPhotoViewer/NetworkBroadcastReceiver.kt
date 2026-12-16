package com.gomdev.gomPhotoViewer

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkInfo
import android.net.wifi.WifiManager
import android.widget.Toast

/**
 * Created by gomdev on 15. 5. 26..
 */
class NetworkBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action

        if (action == WifiManager.NETWORK_STATE_CHANGED_ACTION) {
            val networkInfo = intent.getParcelableExtra<NetworkInfo>(WifiManager.EXTRA_NETWORK_INFO)
            if (networkInfo != null && networkInfo.isConnected) {
                // Wifi is connected
                Toast.makeText(context, "Wifi disconnected!!!", Toast.LENGTH_SHORT).show()
            }
        } else if (action == ConnectivityManager.CONNECTIVITY_ACTION) {
            val noConnectivity = intent.getBooleanExtra(ConnectivityManager.EXTRA_NO_CONNECTIVITY, false)

            if (noConnectivity) {
                Toast.makeText(context, "No Connection!!!", Toast.LENGTH_SHORT).show()
            } else {
                val networkInfo = intent.getParcelableExtra<NetworkInfo>(WifiManager.EXTRA_NETWORK_INFO)

                val networkType = intent.getIntExtra(ConnectivityManager.EXTRA_NETWORK_TYPE, ConnectivityManager.TYPE_DUMMY)
                if (networkType == ConnectivityManager.TYPE_MOBILE) {
                    if (networkInfo != null && networkInfo.isConnected) {
                        Toast.makeText(context, "Mobile connected!!!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Mobile disconnected!!!", Toast.LENGTH_SHORT).show()
                    }
                } else if (networkType == ConnectivityManager.TYPE_WIFI) {
                    if (networkInfo != null && networkInfo.isConnected) {
                        Toast.makeText(context, "Wifi connected!!!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Wifi disconnected!!!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }
}
