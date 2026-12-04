package com.example.bible.data.local

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.bible.domain.model.Verse
import java.io.File
import java.io.FileOutputStream

object VerseImageShareHelper {

    fun shareVerseAsImage(context: Context, verse: Verse, bookName: String) {
        try {
            val bitmap = generateVerseBitmap(verse, bookName)
            val file = File(context.cacheDir, "verset_partage.png")
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }

            val uri: Uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )

            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_TEXT,
                    "🕊️ \"${verse.text}\"\n— $bookName ${verse.chapter}:${verse.verseNumber}\n(La Sainte Bible • Louis Segond)",
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }

            val chooser = Intent.createChooser(intent, "Partager la carte du verset").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(context, "Erreur lors du partage de l'image", Toast.LENGTH_SHORT).show()
        }
    }

    private fun generateVerseBitmap(verse: Verse, bookName: String): Bitmap {
        val width = 1080
        val height = 1080
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // 1. Fond Vert Profond (#243B32)
        canvas.drawColor(Color.parseColor("#243B32"))

        // 2. Cadre Doré (#D5AA63)
        val borderPaint = Paint().apply {
            color = Color.parseColor("#D5AA63")
            style = Paint.Style.STROKE
            strokeWidth = 14f
        }
        canvas.drawRect(40f, 40f, (width - 40).toFloat(), (height - 40).toFloat(), borderPaint)

        // 3. En-tête (LA SAINTE BIBLE)
        val titlePaint = TextPaint().apply {
            color = Color.parseColor("#D5AA63")
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            flags = flags or Paint.ANTI_ALIAS_FLAG
        }
        canvas.drawText("LA SAINTE BIBLE • LOUIS SEGOND", (width / 2).toFloat(), 130f, titlePaint)

        // 4. Ligne de séparation dorée
        val linePaint = Paint().apply {
            color = Color.parseColor("#D5AA63")
            strokeWidth = 3f
        }
        canvas.drawLine(150f, 170f, (width - 150).toFloat(), 170f, linePaint)

        // 5. Texte du Verset
        val textPaint = TextPaint().apply {
            color = Color.parseColor("#FFFFFF")
            textSize = 50f
            typeface = Typeface.create(Typeface.SERIF, Typeface.NORMAL)
            flags = flags or Paint.ANTI_ALIAS_FLAG
        }

        val padding = 100
        val textWidth = width - (padding * 2)
        val textString = "“ ${verse.text} ”"

        val staticLayout = StaticLayout.Builder.obtain(textString, 0, textString.length, textPaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(14f, 1.25f)
            .build()

        canvas.save()
        val textHeight = staticLayout.height
        val startY = (height - textHeight) / 2f - 40f
        canvas.translate(padding.toFloat(), startY)
        staticLayout.draw(canvas)
        canvas.restore()

        // 6. Référence en bas (ex: Jean 3:16)
        val refPaint = TextPaint().apply {
            color = Color.parseColor("#D5AA63")
            textSize = 44f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
            flags = flags or Paint.ANTI_ALIAS_FLAG
        }
        val reference = "— $bookName ${verse.chapter}:${verse.verseNumber}"
        canvas.drawText(reference, (width / 2).toFloat(), (height - 150).toFloat(), refPaint)

        return bitmap
    }
}
