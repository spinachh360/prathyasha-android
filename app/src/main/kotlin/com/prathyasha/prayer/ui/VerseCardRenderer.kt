package com.prathyasha.prayer.ui

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.DailyVerse
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.math.max
import kotlin.math.min

/**
 * On-device verse-card rendering (1080×1350 PNG) and sharing.
 *
 * Backgrounds are loaded dynamically from `assets/cards/` — never from
 * drawable resources — so the 90 `card_bg_*.webp` files Robin uploads later
 * light up with no code change. If the folder is missing/empty or a file
 * fails to decode, templates render on brand-colour backgrounds instead.
 * Everything is offline; no INTERNET permission is involved.
 */
object VerseCardRenderer {

    // Brand colours (mirrors ui/theme/Color.kt; Canvas needs raw ARGB ints).
    private const val FOREST_PRIMARY = 0xFF1B4332.toInt()
    private const val FOREST_MID = 0xFF2D6A4F.toInt()
    private const val FOREST_DEEP = 0xFF0D2219.toInt()
    private const val CREAM = 0xFFFAF6EE.toInt()
    private const val INK = 0xFF1C231F.toInt()
    private const val MUTED = 0xFF46524B.toInt()
    private const val GOLD = 0xFFE2C07A.toInt() // DarkSacredGold — for dark grounds
    private const val GOLD_ON_CREAM = 0xFF8A6520.toInt() // SacredGold — AA on cream
    private const val WHITE = 0xFFFFFFFF.toInt()

    private const val W = VerseCardSpec.WIDTH_PX
    private const val H = VerseCardSpec.HEIGHT_PX
    private const val MARGIN = 96f

    /** Sorted background file names present in `assets/cards/` (may be empty). */
    fun listBackgrounds(context: Context): List<String> = try {
        VerseCardSpec.sortBackgrounds(
            context.assets.list(VerseCardSpec.ASSETS_DIR)?.toList().orEmpty()
        )
    } catch (e: IOException) {
        emptyList()
    }

    /**
     * Decodes an asset background down-sampled toward [reqWidth]×[reqHeight],
     * or null if it is missing/corrupt (callers fall back to brand colours).
     */
    fun decodeBackground(
        context: Context,
        fileName: String,
        reqWidth: Int,
        reqHeight: Int
    ): Bitmap? {
        val path = "${VerseCardSpec.ASSETS_DIR}/$fileName"
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.assets.open(path).use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
            var sample = 1
            while (bounds.outWidth / (sample * 2) >= reqWidth &&
                bounds.outHeight / (sample * 2) >= reqHeight
            ) {
                sample *= 2
            }
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            context.assets.open(path).use { BitmapFactory.decodeStream(it, null, options) }
        } catch (e: Exception) {
            null
        }
    }

    /** Renders the full 1080×1350 card. Call off the main thread. */
    fun render(
        context: Context,
        verse: DailyVerse,
        language: AppLanguage,
        template: VerseCardTemplate,
        backgroundFileName: String?
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(W, H, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val background = backgroundFileName?.let { decodeBackground(context, it, W, H) }
        val verseText = "“${verse.verse.get(language)}”"
        val reference = "— ${verse.reference.get(language)}"
        val label = if (language == AppLanguage.ML) "ഇന്നത്തെ വചനം" else "DAILY REFLECTION"

        when (template) {
            VerseCardTemplate.FULL_ART ->
                drawFullArt(canvas, background, label, verseText, reference)
            VerseCardTemplate.CREAM_MINIMAL ->
                drawCreamMinimal(canvas, background, label, verseText, reference)
            VerseCardTemplate.DARK_GREEN_GOLD ->
                drawDarkGreenGold(canvas, background, label, verseText, reference)
        }
        background?.recycle()
        return bitmap
    }

    /** Writes [bitmap] as a PNG under `cacheDir/cards/`. Call off the main thread. */
    fun writeCardPng(context: Context, bitmap: Bitmap): File {
        val dir = File(context.cacheDir, VerseCardSpec.ASSETS_DIR).apply { mkdirs() }
        val file = File(dir, "prathyasha-verse-card.png")
        FileOutputStream(file).use { out ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                "PNG compression failed"
            }
        }
        return file
    }

    /** Opens the Android share sheet for a written card PNG. Main thread only. */
    fun shareCardFile(context: Context, file: File, caption: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    // ------------------------------------------------------------------ art

    private fun drawFullArt(
        canvas: Canvas,
        background: Bitmap?,
        label: String,
        verseText: String,
        reference: String
    ) {
        if (background != null) {
            drawCenterCrop(canvas, background, RectF(0f, 0f, W.toFloat(), H.toFloat()))
        } else {
            drawVerticalGradient(canvas, FOREST_MID, FOREST_DEEP, RectF(0f, 0f, W.toFloat(), H.toFloat()))
        }
        // v3 backgrounds are mostly soft pastel/cream, so pick the text
        // theme from the background's own luminance: dark ink on light
        // grounds, white on dark grounds. Verse sits centred (the verse
        // is the hero), with a soft scrim only strong enough for contrast.
        val light = background != null && VerseCardContrast.isLightBackground(
            averageLuminance(background)
        )
        val scrim = Paint().apply {
            shader = if (light) {
                LinearGradient(
                    0f, 0f, 0f, H.toFloat(),
                    intArrayOf(0x40FAF6EE, 0x66FAF6EE, 0x40FAF6EE),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
            } else {
                LinearGradient(
                    0f, 0f, 0f, H.toFloat(),
                    intArrayOf(
                        0x590D2219.toInt(), 0x330D2219, 0x330D2219, 0xCC0D2219.toInt()
                    ),
                    floatArrayOf(0f, 0.3f, 0.62f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
        }
        canvas.drawRect(0f, 0f, W.toFloat(), H.toFloat(), scrim)

        val labelColor = if (light) GOLD_ON_CREAM else GOLD
        val verseColor = if (light) INK else WHITE
        val referenceColor = if (light) GOLD_ON_CREAM else GOLD
        val footerColor = if (light) MUTED else CREAM

        drawCenteredText(canvas, label, y = 150f, size = 34f, color = labelColor, bold = true, letterSpacing = 0.18f)
        val verseLayout = verseLayout(verseText, verseColor, maxHeight = 640f)
        val verseTop = (H - verseLayout.height) / 2f - 60f
        drawGoldRule(canvas, centerY = verseTop - 64f, color = labelColor)
        drawLayout(canvas, verseLayout, verseTop)
        drawCenteredText(
            canvas, reference, y = verseTop + verseLayout.height + 96f,
            size = 42f, color = referenceColor, bold = true
        )
        drawFooter(canvas, color = footerColor)
    }

    private fun drawCreamMinimal(
        canvas: Canvas,
        background: Bitmap?,
        label: String,
        verseText: String,
        reference: String
    ) {
        canvas.drawColor(CREAM)
        val bandHeight = H * 0.40f
        val band = RectF(0f, 0f, W.toFloat(), bandHeight)
        if (background != null) {
            drawCenterCrop(canvas, background, band)
        } else {
            drawVerticalGradient(canvas, FOREST_PRIMARY, FOREST_MID, band)
        }
        // Thin gold divider under the artwork band.
        canvas.drawRect(0f, bandHeight, W.toFloat(), bandHeight + 6f, Paint().apply { color = GOLD })

        drawCenteredText(
            canvas, label, y = bandHeight + 92f, size = 32f,
            color = GOLD_ON_CREAM, bold = true, letterSpacing = 0.18f
        )
        val verseLayout = verseLayout(verseText, INK, maxHeight = 430f)
        val verseTop = bandHeight + 150f
        drawLayout(canvas, verseLayout, verseTop)
        drawCenteredText(
            canvas, reference, y = verseTop + verseLayout.height + 84f,
            size = 40f, color = FOREST_PRIMARY, bold = true
        )
        drawFooter(canvas, color = MUTED)
    }

    private fun drawDarkGreenGold(
        canvas: Canvas,
        background: Bitmap?,
        label: String,
        verseText: String,
        reference: String
    ) {
        canvas.drawColor(FOREST_DEEP)
        if (background != null) {
            // Artwork dimmed well behind the text so cream type stays readable.
            val dimmed = Paint().apply { alpha = 80 }
            drawCenterCrop(canvas, background, RectF(0f, 0f, W.toFloat(), H.toFloat()), dimmed)
            canvas.drawColor(0x990D2219.toInt())
        }
        // Gold frame.
        val frame = Paint().apply {
            color = GOLD
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }
        canvas.drawRect(40f, 40f, W - 40f, H - 40f, frame)
        canvas.drawRect(56f, 56f, W - 56f, H - 56f, frame.apply { strokeWidth = 1.5f })

        drawCenteredText(canvas, label, y = 190f, size = 34f, color = GOLD, bold = true, letterSpacing = 0.18f)
        drawGoldRule(canvas, centerY = 250f, color = GOLD)
        val verseLayout = verseLayout(verseText, CREAM, maxHeight = 620f)
        val verseTop = (H - verseLayout.height) / 2f - 40f
        drawLayout(canvas, verseLayout, verseTop)
        drawCenteredText(
            canvas, reference, y = verseTop + verseLayout.height + 96f,
            size = 42f, color = GOLD, bold = true
        )
        drawFooter(canvas, color = GOLD)
    }

    // -------------------------------------------------------------- helpers

    private fun drawCenterCrop(canvas: Canvas, bitmap: Bitmap, dest: RectF, paint: Paint? = null) {
        val scale = max(dest.width() / bitmap.width, dest.height() / bitmap.height)
        val srcWidth = dest.width() / scale
        val srcHeight = dest.height() / scale
        val left = (bitmap.width - srcWidth) / 2f
        val top = (bitmap.height - srcHeight) / 2f
        val src = Rect(
            left.toInt(), top.toInt(),
            (left + srcWidth).toInt().coerceAtMost(bitmap.width),
            (top + srcHeight).toInt().coerceAtMost(bitmap.height)
        )
        canvas.drawBitmap(bitmap, src, dest, paint ?: Paint(Paint.FILTER_BITMAP_FLAG))
    }

    private fun drawVerticalGradient(canvas: Canvas, topColor: Int, bottomColor: Int, rect: RectF) {
        val paint = Paint().apply {
            shader = LinearGradient(
                rect.left, rect.top, rect.left, rect.bottom,
                topColor, bottomColor, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(rect, paint)
    }

    /** Verse text auto-shrunk from 66px until it fits [maxHeight]. */
    private fun verseLayout(text: String, color: Int, maxHeight: Float): StaticLayout {
        var size = 66f
        while (true) {
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                textSize = size
                // Elegant serif for the verse itself (Canva-template feel);
                // Malayalam falls back to the system Malayalam font.
                typeface = Typeface.create("serif", Typeface.BOLD)
            }
            val layout = StaticLayout.Builder
                .obtain(text, 0, text.length, paint, (W - 2 * MARGIN).toInt())
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(0f, 1.28f)
                .setIncludePad(false)
                .build()
            if (layout.height <= maxHeight || size <= 36f) return layout
            size -= 4f
        }
    }

    private fun drawLayout(canvas: Canvas, layout: StaticLayout, top: Float) {
        canvas.save()
        canvas.translate(MARGIN, top)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun drawCenteredText(
        canvas: Canvas,
        text: String,
        y: Float,
        size: Float,
        color: Int,
        bold: Boolean,
        letterSpacing: Float = 0f
    ) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = size
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create("sans-serif", if (bold) Typeface.BOLD else Typeface.NORMAL)
            this.letterSpacing = letterSpacing
        }
        // Shrink long references/labels rather than letting them run off-card.
        val maxWidth = W - 2 * MARGIN
        val measured = paint.measureText(text)
        if (measured > maxWidth) {
            paint.textSize = size * (maxWidth / measured)
        }
        canvas.drawText(text, W / 2f, y, paint)
    }

    private fun drawGoldRule(canvas: Canvas, centerY: Float, color: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeWidth = 3f
        }
        val half = 70f
        canvas.drawLine(W / 2f - half, centerY, W / 2f - 18f, centerY, paint)
        canvas.drawLine(W / 2f + 18f, centerY, W / 2f + half, centerY, paint)
        // Small diamond between the two rules.
        val diamond = android.graphics.Path().apply {
            moveTo(W / 2f, centerY - 9f)
            lineTo(W / 2f + 9f, centerY)
            lineTo(W / 2f, centerY + 9f)
            lineTo(W / 2f - 9f, centerY)
            close()
        }
        canvas.drawPath(diamond, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }

    private fun drawFooter(canvas: Canvas, color: Int) {
        drawCenteredText(
            canvas, VerseCardSpec.FOOTER, y = H - 72f,
            size = 30f, color = color, bold = false
        )
    }

    /**
     * Average relative luminance of the background's central region (where
     * the verse sits), sampled on a coarse grid. Used to choose dark vs
     * light card text; see [VerseCardContrast].
     */
    private fun averageLuminance(bitmap: Bitmap): Double {
        val steps = 24
        var sum = 0.0
        var count = 0
        for (i in 0 until steps) {
            for (j in 0 until steps) {
                // Central 70% of the frame — edges (floral corners) excluded.
                val x = ((0.15 + 0.7 * i / (steps - 1)) * (bitmap.width - 1)).toInt()
                val y = ((0.15 + 0.7 * j / (steps - 1)) * (bitmap.height - 1)).toInt()
                val pixel = bitmap.getPixel(x, y)
                sum += VerseCardContrast.luminance(
                    android.graphics.Color.red(pixel),
                    android.graphics.Color.green(pixel),
                    android.graphics.Color.blue(pixel)
                )
                count++
            }
        }
        return if (count == 0) 0.0 else sum / count
    }

    /** Smallest width/height a thumbnail decode should target (picker grid). */
    fun thumbnailRequestPx(): Int = min(W, H) / 6
}
