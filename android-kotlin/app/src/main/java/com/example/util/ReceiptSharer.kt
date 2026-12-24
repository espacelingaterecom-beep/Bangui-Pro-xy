package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import com.example.data.MissionEntity
import com.example.ui.components.formatFcfa
import java.io.File
import java.io.FileOutputStream

object ReceiptSharer {
    fun buildTextSummary(mission: MissionEntity): String = buildString {
        appendLine("Reçu Bangui Pro’xy — ${mission.id}")
        appendLine("────────────────────────")
        appendLine("Client : ${mission.clientName}")
        appendLine("Artisan : ${mission.artisanName} (${mission.artisanTrade})")
        appendLine("Prestation : ${mission.description}")
        appendLine("Quartier : ${mission.quartier}")
        appendLine("Montant : ${formatFcfa(mission.effectivePriceFcfa)}")
        mission.paymentMethod?.let { appendLine("Mode : $it") }
        mission.paymentRef?.let { appendLine("Référence : $it") }
        mission.paymentConfirmedDate?.let { appendLine("Confirmé le : $it") }
        appendLine("────────────────────────")
        append("Document généré localement (simulation).")
    }

    fun shareAsText(context: Context, mission: MissionEntity) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "Reçu ${mission.id} — Bangui Pro’xy")
            putExtra(Intent.EXTRA_TEXT, buildTextSummary(mission))
        }
        context.startActivity(Intent.createChooser(intent, "Partager le reçu"))
    }

    fun shareAsPng(context: Context, mission: MissionEntity): Boolean {
        return runCatching {
            val bitmap = renderReceiptBitmap(mission)
            val receiptsDir = File(context.cacheDir, "receipts").apply { mkdirs() }
            val file = File(receiptsDir, "recu_${mission.id}.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            bitmap.recycle()

            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, "Reçu ${mission.id} — ${formatFcfa(mission.effectivePriceFcfa)}")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, "Partager l’image du reçu"))
            true
        }.getOrDefault(false)
    }

    private fun renderReceiptBitmap(mission: MissionEntity): Bitmap {
        val w = 900
        val h = 1120
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Background
        canvas.drawColor(Color.parseColor("#F5F7FC"))

        // Card container
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#D3DAEA")
            style = Paint.Style.STROKE
            strokeWidth = 3f
        }
        val cardRect = RectF(56f, 56f, w - 56f, h - 56f)
        canvas.drawRoundRect(cardRect, 40f, 40f, cardPaint)
        canvas.drawRoundRect(cardRect, 40f, 40f, borderPaint)

        // Header banner in Oubangui Blue
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#003082") }
        canvas.drawRoundRect(RectF(56f, 56f, w - 56f, 250f), 40f, 40f, headerPaint)
        canvas.drawRect(56f, 190f, w - 56f, 250f, headerPaint)

        // CAR flag stripe right under header
        val stripeY = 250f
        val stripeH = 14f
        val flagW = w - 112f
        val pBlue = Paint().apply { color = Color.parseColor("#003082") }
        val pWhite = Paint().apply { color = Color.WHITE }
        val pGreen = Paint().apply { color = Color.parseColor("#289728") }
        val pGold = Paint().apply { color = Color.parseColor("#FFCB00") }
        val pRed = Paint().apply { color = Color.parseColor("#D21034") }
        canvas.drawRect(56f, stripeY, 56f + flagW, stripeY + stripeH * 0.25f, pBlue)
        canvas.drawRect(56f, stripeY + stripeH * 0.25f, 56f + flagW, stripeY + stripeH * 0.5f, pWhite)
        canvas.drawRect(56f, stripeY + stripeH * 0.5f, 56f + flagW, stripeY + stripeH * 0.75f, pGreen)
        canvas.drawRect(56f, stripeY + stripeH * 0.75f, 56f + flagW, stripeY + stripeH, pGold)
        val midRed = flagW * 0.14f
        canvas.drawRect((w - midRed) / 2f, stripeY, (w + midRed) / 2f, stripeY + stripeH, pRed)

        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 48f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#FFCB00")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Bangui Pro’xy", w / 2f, 138f, brandPaint)
        canvas.drawText("REÇU OFFICIEL · ${mission.id}", w / 2f, 198f, subtitlePaint)

        // Confirmed Badge
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#D6F2D6") }
        val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0C3B0C")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawRoundRect(RectF(230f, 304f, w - 230f, 368f), 32f, 32f, badgePaint)
        canvas.drawText("✓ PAIEMENT CONFIRMÉ", w / 2f, 346f, badgeTextPaint)

        // Amount highlight
        val amountLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#56627F")
            textSize = 24f
            textAlign = Paint.Align.CENTER
        }
        val amountPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#003082")
            textSize = 62f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Montant payé", w / 2f, 434f, amountLabelPaint)
        canvas.drawText(formatFcfa(mission.effectivePriceFcfa), w / 2f, 502f, amountPaint)

        // Divider
        val divPaint = Paint().apply {
            color = Color.parseColor("#E3E9F5")
            strokeWidth = 3f
        }
        canvas.drawLine(110f, 548f, w - 110f, 548f, divPaint)

        // Details rows
        val keyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#56627F")
            textSize = 28f
        }
        val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0B1A3A")
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }

        val rows = buildList {
            add("Client" to mission.clientName)
            add("Artisan" to mission.artisanName)
            add("Métier" to mission.artisanTrade)
            add("Quartier" to mission.quartier)
            add("Mission" to mission.description.take(26))
            add("Mode" to (mission.paymentMethod ?: "-"))
            mission.paymentRef?.let { add("Référence" to it) }
            add("Confirmé le" to (mission.paymentConfirmedDate ?: "-"))
        }

        var y = 612f
        rows.forEach { (k, v) ->
            canvas.drawText(k, 110f, y, keyPaint)
            canvas.drawText(v, w - 110f, y, valPaint)
            y += 52f
        }

        // Footer
        val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#56627F")
            textSize = 22f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("Bangui Pro’xy — Le bon artisan, près de chez vous", w / 2f, h - 126f, footPaint)
        canvas.drawText("Reçu généré localement (simulation hors ligne)", w / 2f, h - 90f, footPaint)

        return bitmap
    }
}
