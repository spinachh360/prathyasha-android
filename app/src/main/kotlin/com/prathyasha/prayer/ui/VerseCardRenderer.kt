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
import android.util.LruCache
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.prathyasha.prayer.data.AppLanguage
import com.prathyasha.prayer.data.DailyVerse
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import kotlin.math.max

/**
 * On-device verse-card rendering in three export formats
 * ([VerseCardFormat]: Status 1080×1920, Feed 1080×1350, Wide 1200×630)
 * and sharing as JPEG.
 *
 * Backgrounds are loaded dynamically from `assets/cards/` — never from
 * drawable resources — so the 90 `card_bg_*.webp` files light up with no
 * code change. The same portrait background is crop-filled into each
 * format at render time (v1 focal anchor per format; per-image focal
 * points are v2). If the folder is missing/empty or a file fails to
 * decode, templates render on brand-colour backgrounds instead.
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
    private const val FOREST_DEEP_SCRIM = 0x990D2219.toInt() // ForestDeep at 60%

    /**
     * Decoded backgrounds (thumbnails + card art) cached by file+sample
     * size, ~8 MB. Cached bitmaps are shared: callers must NOT recycle
     * bitmaps returned by [decodeBackground] / [renderPreview].
     */
    private val backgroundCache = object : LruCache<String, Bitmap>(8 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int =
            (value.byteCount / 1024).coerceAtLeast(1)
    }

    /** Rendered display-size previews, ~12 MB; full-size renders are not cached. */
    private val previewCache = object : LruCache<String, Bitmap>(12 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int =
            (value.byteCount / 1024).coerceAtLeast(1)
    }

    private const val JPEG_QUALITY = 85
    private const val JPEG_TARGET_BYTES = 300 * 1024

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
            val cacheKey = "$fileName@$sample"
            backgroundCache.get(cacheKey)?.let { return it }
            val options = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = context.assets.open(path).use {
                BitmapFactory.decodeStream(it, null, options)
            }
            if (decoded != null) backgroundCache.put(cacheKey, decoded)
            decoded
        } catch (e: Exception) {
            null
        }
    }

    /** Renders the card in [format]. Call off the main thread. */
    fun render(
        context: Context,
        verse: DailyVerse,
        language: AppLanguage,
        template: VerseCardTemplate,
        backgroundFileName: String?,
        format: VerseCardFormat = VerseCardFormat.FEED
    ): Bitmap {
        val w = format.widthPx
        val h = format.heightPx
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        val background = backgroundFileName?.let { decodeBackground(context, it, w, h) }
        val verseText = "“${verse.verse.get(language)}”"
        val reference = "— ${verse.reference.get(language)}"
        val label = if (language == AppLanguage.ML) "ഇന്നത്തെ വചനം" else "DAILY REFLECTION"

        when (template) {
            VerseCardTemplate.FULL_ART ->
                drawFullArt(canvas, format, background, verseText, reference)
            VerseCardTemplate.CREAM_MINIMAL ->
                drawCreamMinimal(canvas, format, background, label, verseText, reference)
            VerseCardTemplate.DARK_GREEN_GOLD ->
                drawDarkGreenGold(canvas, format, background, label, verseText, reference)
        }
        // Background bitmaps come from the LRU cache; never recycle them.
        return bitmap
    }

    /**
     * Display-size preview (max ~720 px wide) instead of holding the
     * full export bitmap (up to 1080x1920) in memory while browsing.
     * The share flow renders full-size on demand via [render].
     * Call off the main thread.
     */
    fun renderPreview(
        context: Context,
        verse: DailyVerse,
        language: AppLanguage,
        template: VerseCardTemplate,
        backgroundFileName: String?,
        format: VerseCardFormat = VerseCardFormat.FEED
    ): Bitmap {
        val cacheKey = "${verse.id}|$language|$template|$format|$backgroundFileName"
        previewCache.get(cacheKey)?.let { return it }
        val scale = minOf(1f, PREVIEW_MAX_WIDTH_PX.toFloat() / format.widthPx)
        val w = (format.widthPx * scale).toInt().coerceAtLeast(1)
        val h = (format.heightPx * scale).toInt().coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.scale(scale, scale)
        val background = backgroundFileName?.let { decodeBackground(context, it, w, h) }
        val verseText = "\u201c${verse.verse.get(language)}\u201d"
        val reference = "\u2014 ${verse.reference.get(language)}"
        val label = if (language == AppLanguage.ML) {
            "ഇന്നത്തെ വചനം"
        } else {
            "DAILY REFLECTION"
        }
        when (template) {
            VerseCardTemplate.FULL_ART ->
                drawFullArt(canvas, format, background, verseText, reference)
            VerseCardTemplate.CREAM_MINIMAL ->
                drawCreamMinimal(canvas, format, background, label, verseText, reference)
            VerseCardTemplate.DARK_GREEN_GOLD ->
                drawDarkGreenGold(canvas, format, background, label, verseText, reference)
        }
        previewCache.put(cacheKey, bitmap)
        return bitmap
    }

    private const val PREVIEW_MAX_WIDTH_PX = 720

    /**
     * Writes [bitmap] as a JPEG under `cacheDir/cards/` at quality 85,
     * stepping quality down until it is near/below ~300 KB so WhatsApp
     * forwards stay fast and recompress less destructively.
     * Call off the main thread.
     */
    fun writeCardJpeg(context: Context, bitmap: Bitmap): File {
        val dir = File(context.cacheDir, VerseCardSpec.ASSETS_DIR).apply { mkdirs() }
        val file = File(dir, "prathyasha-verse-card.jpg")
        var quality = JPEG_QUALITY
        while (true) {
            val bytes = ByteArrayOutputStream().use { out ->
                check(bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)) {
                    "JPEG compression failed"
                }
                out.toByteArray()
            }
            if (bytes.size <= JPEG_TARGET_BYTES || quality <= 55) {
                FileOutputStream(file).use { it.write(bytes) }
                return file
            }
            quality -= 10
        }
    }

    /** Legacy PNG writer kept for any other callers; share flow uses JPEG. */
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

    /** Opens the Android share sheet for a written card JPEG. Main thread only. */
    fun shareCardFile(context: Context, file: File, caption: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    // ------------------------------------------------------------------ art

    /** Horizontal text margin; tighter on the short wide card. */
    private fun margin(format: VerseCardFormat): Float =
        if (format.isWide) 64f else 96f

    private fun drawFullArt(
        canvas: Canvas,
        format: VerseCardFormat,
        background: Bitmap?,
        verseText: String,
        reference: String
    ) {
        val w = format.widthPx.toFloat()
        val h = format.heightPx.toFloat()
        val margin = margin(format)
        if (background != null) {
            drawCropFill(canvas, background, RectF(0f, 0f, w, h), format.cropAnchorY)
        } else {
            drawVerticalGradient(canvas, FOREST_MID, FOREST_DEEP, RectF(0f, 0f, w, h))
        }
        // Backgrounds are mostly soft pastel/cream, so pick the text theme
        // from the background's own luminance: dark ink on light grounds,
        // white on dark grounds. Scrim only strong enough for contrast,
        // deepening toward the footer safe zone.
        val light = background != null && VerseCardContrast.isLightBackground(
            averageLuminance(background)
        )
        val scrim = Paint().apply {
            shader = if (light) {
                LinearGradient(
                    0f, 0f, 0f, h,
                    intArrayOf(0x40FAF6EE, 0x66FAF6EE, 0x40FAF6EE),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
            } else {
                LinearGradient(
                    0f, 0f, 0f, h,
                    intArrayOf(
                        0x590D2219, 0x330D2219, 0x330D2219, 0xCC0D2219.toInt()
                    ),
                    floatArrayOf(0f, 0.3f, 0.62f, 1f),
                    Shader.TileMode.CLAMP
                )
            }
        }
        canvas.drawRect(0f, 0f, w, h, scrim)

        val brandColor = if (light) GOLD_ON_CREAM else GOLD
        val verseColor = if (light) INK else WHITE
        val footerColor = if (light) MUTED else CREAM

        drawBrand(canvas, format, brandColor)

        val align = if (format.isWide) Layout.Alignment.ALIGN_NORMAL
        else Layout.Alignment.ALIGN_CENTER
        val verseLayout = verseLayout(
            verseText, verseColor, format,
            maxHeight = h * if (format.isWide) 0.52f else 0.48f,
            align = align
        )
        val verseTop = if (format.isWide) {
            h * 0.30f
        } else {
            (h - verseLayout.height) / 2f - 40f
        }
        if (!format.isWide) {
            drawGoldRule(canvas, format, centerY = verseTop - 56f, color = brandColor)
        }
        drawLayout(canvas, verseLayout, margin, verseTop)
        drawReference(
            canvas, format, reference,
            top = verseTop + verseLayout.height + if (format.isWide) 34f else 56f,
            color = brandColor, alignLeft = format.isWide
        )
        drawFooter(canvas, format, color = footerColor)
    }

    private fun drawCreamMinimal(
        canvas: Canvas,
        format: VerseCardFormat,
        background: Bitmap?,
        label: String,
        verseText: String,
        reference: String
    ) {
        val w = format.widthPx.toFloat()
        val h = format.heightPx.toFloat()
        val margin = margin(format)
        canvas.drawColor(CREAM)
        val bandFraction = when (format) {
            VerseCardFormat.STATUS -> 0.34f
            VerseCardFormat.FEED -> 0.40f
            VerseCardFormat.WIDE -> 0.30f
        }
        val bandHeight = h * bandFraction
        val band = RectF(0f, 0f, w, bandHeight)
        if (background != null) {
            drawCropFill(canvas, background, band, format.cropAnchorY)
        } else {
            drawVerticalGradient(canvas, FOREST_PRIMARY, FOREST_MID, band)
        }
        // Thin gold divider under the artwork band.
        canvas.drawRect(0f, bandHeight, w, bandHeight + 6f, Paint().apply { color = GOLD })

        val labelY = bandHeight + if (format.isWide) 52f else 92f
        drawCenteredText(
            canvas, format, label, y = labelY, size = if (format.isWide) 26f else 32f,
            color = GOLD_ON_CREAM, bold = true, letterSpacing = 0.18f
        )
        val verseTop = labelY + if (format.isWide) 24f else 58f
        val footerReserve = if (format.isWide) 96f else 150f
        val verseLayout = verseLayout(
            verseText, INK, format,
            maxHeight = (h - footerReserve - verseTop).coerceAtLeast(120f),
            align = Layout.Alignment.ALIGN_CENTER
        )
        drawLayout(canvas, verseLayout, margin, verseTop)
        drawReference(
            canvas, format, reference,
            top = verseTop + verseLayout.height + if (format.isWide) 26f else 48f,
            color = FOREST_PRIMARY, alignLeft = false
        )
        drawFooter(canvas, format, color = MUTED)
    }

    private fun drawDarkGreenGold(
        canvas: Canvas,
        format: VerseCardFormat,
        background: Bitmap?,
        label: String,
        verseText: String,
        reference: String
    ) {
        val w = format.widthPx.toFloat()
        val h = format.heightPx.toFloat()
        val margin = margin(format)
        canvas.drawColor(FOREST_DEEP)
        if (background != null) {
            // Artwork dimmed well behind the text so cream type stays readable.
            val dimmed = Paint().apply { alpha = 80 }
            drawCropFill(canvas, background, RectF(0f, 0f, w, h), format.cropAnchorY, dimmed)
            canvas.drawColor(FOREST_DEEP_SCRIM)
        }
        // Gold frame, inset scaled to the short side so wide stays airy.
        val inset = if (format.isWide) 24f else 40f
        val frame = Paint().apply {
            color = GOLD
            style = Paint.Style.STROKE
            strokeWidth = 3f
            isAntiAlias = true
        }
        canvas.drawRect(inset, inset, w - inset, h - inset, frame)
        canvas.drawRect(
            inset + 14f, inset + 14f, w - inset - 14f, h - inset - 14f,
            frame.apply { strokeWidth = 1.5f }
        )

        drawBrand(canvas, format, GOLD)
        val align = if (format.isWide) Layout.Alignment.ALIGN_NORMAL
        else Layout.Alignment.ALIGN_CENTER
        val verseLayout = verseLayout(
            verseText, CREAM, format,
            maxHeight = h * if (format.isWide) 0.46f else 0.46f,
            align = align
        )
        val verseTop = if (format.isWide) {
            h * 0.32f
        } else {
            (h - verseLayout.height) / 2f - 20f
        }
        if (!format.isWide) {
            drawGoldRule(canvas, format, centerY = verseTop - 52f, color = GOLD)
        }
        drawLayout(canvas, verseLayout, margin, verseTop)
        drawReference(
            canvas, format, reference,
            top = verseTop + verseLayout.height + if (format.isWide) 30f else 52f,
            color = GOLD, alignLeft = format.isWide
        )
        drawFooter(canvas, format, color = GOLD)
    }

    // -------------------------------------------------------------- helpers

    /**
     * Crop-fills [dest] from [bitmap]; [anchorY] (0..1) positions the crop
     * window within the spare vertical range (v1 focal anchor).
     */
    private fun drawCropFill(
        canvas: Canvas,
        bitmap: Bitmap,
        dest: RectF,
        anchorY: Float,
        paint: Paint? = null
    ) {
        val scale = max(dest.width() / bitmap.width, dest.height() / bitmap.height)
        val srcWidth = dest.width() / scale
        val srcHeight = dest.height() / scale
        val left = (bitmap.width - srcWidth) / 2f
        val top = (bitmap.height - srcHeight) * anchorY.coerceIn(0f, 1f)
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

    /**
     * Verse text auto-shrunk until it fits [maxHeight] and the format's
     * line cap. Line spacing leaves room for tall Malayalam glyphs.
     */
    private fun verseLayout(
        text: String,
        color: Int,
        format: VerseCardFormat,
        maxHeight: Float,
        align: Layout.Alignment
    ): StaticLayout {
        val margin = margin(format)
        var size = if (format.isWide) 58f else 66f
        val minSize = if (format.isWide) 30f else 36f
        while (true) {
            val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                textSize = size
                // Elegant serif for the verse itself (Canva-template feel);
                // Malayalam falls back to the system Malayalam font.
                typeface = Typeface.create("serif", Typeface.BOLD)
            }
            val layout = StaticLayout.Builder
                .obtain(text, 0, text.length, paint, (format.widthPx - 2 * margin).toInt())
                .setAlignment(align)
                .setLineSpacing(0f, 1.45f) // Malayalam vowel signs/conjuncts need the room
                .setIncludePad(true)
                .build()
            if ((layout.height <= maxHeight && layout.lineCount <= format.maxVerseLines) ||
                size <= minSize
            ) {
                return layout
            }
            size -= 4f
        }
    }

    private fun drawLayout(canvas: Canvas, layout: StaticLayout, left: Float, top: Float) {
        canvas.save()
        canvas.translate(left, top)
        layout.draw(canvas)
        canvas.restore()
    }

    /** Brand top-left: short gold rule over പ്രത്യാശ, inside the safe zone. */
    private fun drawBrand(canvas: Canvas, format: VerseCardFormat, color: Int) {
        val margin = margin(format)
        val top = if (format.isWide) 44f else 84f
        val rule = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeWidth = 4f
        }
        canvas.drawLine(margin, top, margin + 60f, top, rule)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            textSize = if (format.isWide) 30f else 36f
            textAlign = Paint.Align.LEFT
            typeface = Typeface.create("sans-serif", Typeface.BOLD)
        }
        canvas.drawText("പ്രത്യാശ", margin, top + if (format.isWide) 44f else 54f, paint)
    }

    private fun drawReference(
        canvas: Canvas,
        format: VerseCardFormat,
        reference: String,
        top: Float,
        color: Int,
        alignLeft: Boolean
    ) {
        val margin = margin(format)
        val size = if (format.isWide) 34f else 42f
        if (alignLeft) {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color
                textSize = size
                textAlign = Paint.Align.LEFT
                typeface = Typeface.create("sans-serif", Typeface.BOLD)
            }
            val maxWidth = format.widthPx - 2 * margin
            val measured = paint.measureText(reference)
            if (measured > maxWidth) paint.textSize = size * (maxWidth / measured)
            canvas.drawText(reference, margin, top + size, paint)
        } else {
            drawCenteredText(canvas, format, reference, y = top + size, size = size, color = color, bold = true)
        }
    }

    private fun drawCenteredText(
        canvas: Canvas,
        format: VerseCardFormat,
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
        val maxWidth = format.widthPx - 2 * margin(format)
        val measured = paint.measureText(text)
        if (measured > maxWidth) {
            paint.textSize = size * (maxWidth / measured)
        }
        canvas.drawText(text, format.widthPx / 2f, y, paint)
    }

    private fun drawGoldRule(canvas: Canvas, format: VerseCardFormat, centerY: Float, color: Int) {
        val cx = format.widthPx / 2f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.color = color
            strokeWidth = 3f
        }
        val half = 70f
        canvas.drawLine(cx - half, centerY, cx - 18f, centerY, paint)
        canvas.drawLine(cx + 18f, centerY, cx + half, centerY, paint)
        // Small diamond between the two rules.
        val diamond = android.graphics.Path().apply {
            moveTo(cx, centerY - 9f)
            lineTo(cx + 9f, centerY)
            lineTo(cx, centerY + 9f)
            lineTo(cx - 9f, centerY)
            close()
        }
        canvas.drawPath(diamond, Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color })
    }

    private fun drawFooter(canvas: Canvas, format: VerseCardFormat, color: Int) {
        val bottom = if (format.isWide) 36f else 72f
        drawCenteredText(
            canvas, format, VerseCardSpec.FOOTER, y = format.heightPx - bottom,
            size = if (format.isWide) 22f else 30f, color = color, bold = false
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
    fun thumbnailRequestPx(): Int = 180
}
