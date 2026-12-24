package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.data.ArtisanEntity
import com.example.ui.components.formatFcfa

/**
 * Zero-permission contact actions (Dialer, SMS, WhatsApp, Share sheet) compliant with Play policy.
 */
object ContactHelper {
    private fun sanitizeDigits(phone: String): String =
        phone.filter { it.isDigit() }.let { digits ->
            when {
                digits.startsWith("236") -> digits
                digits.length == 8 -> "236$digits"
                else -> digits
            }
        }

    fun dial(context: Context, phone: String): Boolean {
        val clean = phone.trim().ifBlank { return false }
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$clean")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchSafely(context, intent)
    }

    fun sendSms(context: Context, phone: String, message: String): Boolean {
        val clean = phone.trim().ifBlank { return false }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:$clean")).apply {
            putExtra("sms_body", message)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchSafely(context, intent)
    }

    fun openWhatsApp(context: Context, phone: String, message: String): Boolean {
        val digits = sanitizeDigits(phone)
        if (digits.isBlank()) return false
        val uri = Uri.parse("https://wa.me/$digits?text=${Uri.encode(message)}")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchSafely(context, intent)
    }

    fun shareArtisan(context: Context, artisan: ArtisanEntity): Boolean {
        val text = buildString {
            append("${artisan.name} — ${artisan.trade}\n")
            append("Quartier : ${artisan.quartier}, Bangui\n")
            append("Note : ${artisan.ratingAvg}/5 (${artisan.reviewCount} avis)\n")
            append("Tarif indicatif : ${formatFcfa(artisan.baseRateFcfa)}\n")
            if (artisan.phone.isNotBlank()) {
                append("Tél. : ${artisan.phone}\n")
            }
            if (artisan.bio.isNotBlank()) {
                append("\n${artisan.bio}\n")
            }
            append("\nTrouvé sur Bangui Pro’xy")
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "${artisan.name} — ${artisan.trade}")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        return runCatching {
            val chooser = Intent.createChooser(intent, "Partager la fiche").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
            true
        }.getOrDefault(false)
    }

    private fun launchSafely(context: Context, intent: Intent): Boolean =
        runCatching {
            context.startActivity(intent)
            true
        }.getOrDefault(false)
}
