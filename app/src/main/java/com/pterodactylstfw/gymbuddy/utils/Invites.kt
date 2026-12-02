package com.pterodactylstfw.gymbuddy.utils

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.android.installreferrer.api.InstallReferrerClient
import com.android.installreferrer.api.InstallReferrerStateListener
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

/**
 * Invitatii: linkul duce in Play Store cu referrer=invite=<uid>. Dupa instalare, Play ne da inapoi
 * referrer-ul o singura data, iar aplicatia deschide profilul celui care a invitat.
 * shortcut: daca aplicatia e deja instalata, linkul deschide doar Play Store; pentru deschidere directa e nevoie de App Links pe un domeniu propriu.
 */
object Invites {
    private const val PREFS = "invites"
    private const val KEY_CHECKED = "referrer_checked"

    fun link(context: Context, uid: String): String =
        "https://play.google.com/store/apps/details?id=${context.packageName}&referrer=" + Uri.encode("invite=$uid")

    fun share(context: Context, uid: String, username: String) {
        val text = "Train with me on GymBuddy! Add me: @$username\n${link(context, uid)}"
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(intent, "Invite friends"))
    }

    /** Uid-ul celui care a invitat, doar la primul apel dupa instalare; altfel null. */
    suspend fun consumeInviter(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (prefs.getBoolean(KEY_CHECKED, false)) return null
        val referrer = readReferrer(context)
        // marcam ca verificat doar daca Play a raspuns, ca sa reincercam la urmatoarea pornire
        if (referrer != null) prefs.edit().putBoolean(KEY_CHECKED, true).apply()
        return referrer?.let { parseInviter(it) }
    }

    fun parseInviter(referrer: String): String? =
        referrer.split("&").map { it.split("=", limit = 2) }
            .firstOrNull { it.size == 2 && it[0] == "invite" }
            ?.get(1)?.takeIf { it.isNotBlank() && it.all { c -> c.isLetterOrDigit() } }

    private suspend fun readReferrer(context: Context): String? = suspendCancellableCoroutine { cont ->
        val client = InstallReferrerClient.newBuilder(context).build()
        client.startConnection(object : InstallReferrerStateListener {
            override fun onInstallReferrerSetupFinished(responseCode: Int) {
                val result = if (responseCode == InstallReferrerClient.InstallReferrerResponse.OK) {
                    runCatching { client.installReferrer.installReferrer }.getOrNull() ?: ""
                } else null
                client.endConnection()
                if (cont.isActive) cont.resume(result)
            }

            override fun onInstallReferrerServiceDisconnected() {
                if (cont.isActive) cont.resume(null)
            }
        })
    }
}
