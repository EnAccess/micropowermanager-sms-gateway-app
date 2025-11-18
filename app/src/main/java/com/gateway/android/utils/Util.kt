package com.gateway.android.utils

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkRequest
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.core.content.ContextCompat.getSystemService
import com.gateway.android.BuildConfig


class Util {

    companion object {

        fun checkConnectivity(context: Context) {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager?

            val builder = NetworkRequest.Builder()

            connectivityManager!!.registerNetworkCallback(
                builder.build(),
                object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        SharedPreferencesWrapper.getInstance().networkState = 1
                    }

                    override fun onLost(network: Network) {
                        SharedPreferencesWrapper.getInstance().networkState = 0
                    }
                }
            )
        }

        fun copyDeviceToken(context: Context) {
            val clipboard =
                getSystemService(context, ClipboardManager::class.java) as ClipboardManager
            val deviceToken = "Android Version: " + Build.VERSION.RELEASE + "\n" +
                    "Android Api Level: " + Build.VERSION.SDK_INT + "\n" +
                    "Device: " + Build.MANUFACTURER + " " + Build.MODEL + "\n" +
                    "Application Version: " + BuildConfig.VERSION_NAME + "\n" +
                    "Device Token: " + SharedPreferencesWrapper.getInstance().deviceToken

            val clip = ClipData.newPlainText("Device Token", deviceToken)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "Copied to Clipboard", Toast.LENGTH_SHORT).show()
        }
        fun copyCounters(context: Context) {
            val clipboard =
                getSystemService(context, ClipboardManager::class.java) as ClipboardManager
            val sharedPreferences = SharedPreferencesWrapper.getInstance()
            val counters = "failedMessage Count: " + sharedPreferences.failedMessageCount+ "\n" +
                    "receivedMessage Count : " + sharedPreferences.receivedMessageCount + "\n" +
                    "receivedNotification Count: " + sharedPreferences.receivedNotificationCount + "\n" +
                    "catch Count: " + sharedPreferences.catchCount + "\n" +
                    "else Count: " + sharedPreferences.elseCount + "\n" +
                    "sentMessage Count: " + sharedPreferences.sentMessageCount

            val clip = ClipData.newPlainText("Device Token", counters)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(context, "Copied to Counter", Toast.LENGTH_SHORT).show()
        }
        fun openDiscordCommunity(context: Context) {
            val discordIntent = Intent(Intent.ACTION_VIEW)
            discordIntent.data = Uri.parse("https://discord.com/invite/sWTA2QTmS4")

            try {
                context.startActivity(discordIntent)
            } catch (e: Exception) {
                Log.e(context.javaClass.name, "Unable to open Discord link")
                Toast.makeText(context, "Unable to open link", Toast.LENGTH_SHORT).show()
            }
        }
    }
}