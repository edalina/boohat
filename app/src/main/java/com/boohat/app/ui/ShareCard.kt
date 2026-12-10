package com.boohat.app.ui

import android.Manifest
import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.TextPaint
import android.text.TextUtils
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.boohat.app.data.ExerciseRecords
import com.boohat.app.data.RecordKind
import com.boohat.app.data.WorkoutWithExercises
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/** What goes on a share card, already formatted for display. */
data class ShareCardContent(
    val title: String,
    val date: String,
    val stats: List<Pair<String, String>>,
    val records: List<Pair<String, String>>,
) {
    companion object {
        fun from(w: WorkoutWithExercises, records: List<ExerciseRecords>): ShareCardContent {
            val working = w.exercises.flatMap { it.sets }.filter { it.done && !it.isWarmup }
            val volume = working.sumOf { (it.weight ?: 0.0) * (it.reps ?: 0) }
            return ShareCardContent(
                title = w.workout.name,
                date = formatDateTime(w.workout.startedAt),
                stats = listOf(
                    "TIME" to formatDuration((w.workout.endedAt ?: w.workout.startedAt) - w.workout.startedAt),
                    "VOLUME" to formatVolume(volume),
                    "SETS" to "${working.size}",
                ),
                records = records.map { it.exerciseName to describeRecords(it) },
            )
        }

        /** e.g. "Heaviest 85 kg · Best 1RM 96 kg" in the unit that exercise was logged in. */
        fun describeRecords(r: ExerciseRecords): String = r.records.joinToString(" · ") { rec ->
            val unit = unitLabel(r.useLbs)
            when (rec.kind) {
                RecordKind.HEAVIEST -> "Heaviest ${formatWeight(rec.value, r.useLbs)} $unit"
                RecordKind.BEST_1RM -> "Best 1RM ${formatNumber(toDisplay(rec.value, r.useLbs).roundToInt().toDouble())} $unit"
                RecordKind.MOST_REPS -> "Most reps ${rec.value.roundToInt()}"
                RecordKind.BEST_VOLUME -> "Best volume ${formatVolume(rec.value, r.useLbs)}"
            }
        }
    }
}

/**
 * Draws the share card: a 1080 × 1350 (4:5, fits Instagram and chat apps) image with the photo, or a
 * plain dark background, and the workout details over a dark fade at the bottom.
 */
object ShareCardRenderer {
    const val WIDTH = 1080
    const val HEIGHT = 1350
    private const val MAX_RECORDS = 4

    private const val WHITE = 0xFFF2F2F2.toInt()
    private const val GREY = 0xFFB8B8B8.toInt()

    /** [accent] is the chosen accent colour (as an ARGB int); the card itself is always dark. */
    fun render(content: ShareCardContent, photo: Bitmap?, showStats: Boolean, showRecords: Boolean, accent: Int): Bitmap {
        val card = Bitmap.createBitmap(WIDTH, HEIGHT, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(card)
        drawBackground(canvas, photo, accent)

        val pad = 72f
        val textWidth = WIDTH - 2 * pad
        val bold = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        fun paint(size: Float, color: Int, typeface: Typeface = Typeface.DEFAULT, spacing: Float = 0f) =
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = size; this.color = color; this.typeface = typeface; letterSpacing = spacing
            }

        val datePaint = paint(32f, accent, bold, 0.04f)
        val titlePaint = paint(84f, WHITE, Typeface.create(Typeface.DEFAULT, Typeface.BOLD))
        val statValuePaint = paint(52f, WHITE, bold)
        val statLabelPaint = paint(26f, GREY, bold, 0.12f)
        val headerPaint = paint(28f, accent, bold, 0.12f)
        val recordNamePaint = paint(36f, WHITE, bold)
        val recordDetailPaint = paint(30f, GREY)

        val records = if (showRecords) content.records else emptyList()
        val shownRecords = records.take(MAX_RECORDS)
        val extra = records.size - shownRecords.size

        // Lay the text out from the bottom up so it always sits just above the bottom edge.
        val gap = 44f
        var height = 0f
        height += 40f + 12f // date
        height += 96f // title
        if (showStats) height += gap + 64f + 8f + 30f
        if (shownRecords.isNotEmpty()) {
            height += gap + 32f + 18f + shownRecords.size * (42f + 36f + 18f)
            if (extra > 0) height += 36f
        }
        val top = HEIGHT - 84f - height

        // Dark fade behind the text so it reads on any photo.
        val fadeTop = max(0f, top - 260f)
        canvas.drawRect(
            0f, fadeTop, WIDTH.toFloat(), HEIGHT.toFloat(),
            Paint().apply {
                shader = LinearGradient(
                    0f, fadeTop, 0f, top + 120f,
                    0x00000000, 0xD9000000.toInt(), Shader.TileMode.CLAMP,
                )
            },
        )

        var y = top
        fun line(text: String, p: TextPaint, lineHeight: Float, x: Float = pad, width: Float = textWidth) {
            y += lineHeight
            canvas.drawText(TextUtils.ellipsize(text, p, width, TextUtils.TruncateAt.END).toString(), x, y - p.descent(), p)
        }

        line(content.date.uppercase(), datePaint, 40f)
        y += 12f
        line(content.title, titlePaint, 96f)

        if (showStats) {
            y += gap
            val column = textWidth / content.stats.size
            val valueBase = y + 64f
            val labelBase = valueBase + 8f + 30f
            content.stats.forEachIndexed { i, (label, value) ->
                val x = pad + i * column
                val v = TextUtils.ellipsize(value, statValuePaint, column - 24f, TextUtils.TruncateAt.END).toString()
                canvas.drawText(v, x, valueBase - statValuePaint.descent(), statValuePaint)
                canvas.drawText(label, x, labelBase - statLabelPaint.descent(), statLabelPaint)
            }
            y = labelBase
        }

        if (shownRecords.isNotEmpty()) {
            y += gap
            line(if (records.size == 1) "NEW RECORD" else "${records.size} NEW RECORDS", headerPaint, 32f)
            y += 18f
            val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
            for ((name, detail) in shownRecords) {
                val blockTop = y + 6f
                line(name, recordNamePaint, 42f, pad + 28f, textWidth - 28f)
                line(detail, recordDetailPaint, 36f, pad + 28f, textWidth - 28f)
                canvas.drawRoundRect(RectF(pad, blockTop, pad + 8f, y), 4f, 4f, barPaint)
                y += 18f
            }
            if (extra > 0) line("+ $extra more", recordDetailPaint, 36f, pad + 28f)
        }
        return card
    }

    private fun drawBackground(canvas: Canvas, photo: Bitmap?, accent: Int) {
        if (photo == null) {
            canvas.drawRect(
                0f, 0f, WIDTH.toFloat(), HEIGHT.toFloat(),
                Paint().apply {
                    shader = LinearGradient(0f, 0f, 0f, HEIGHT.toFloat(), 0xFF2A2A2A.toInt(), 0xFF0E0E0E.toInt(), Shader.TileMode.CLAMP)
                },
            )
            // A bold orange stripe so the plain card still has some character.
            canvas.drawRect(0f, 0f, WIDTH.toFloat(), 16f, Paint().apply { color = accent })
            return
        }
        // Centre-crop the photo to fill the card.
        val scale = max(WIDTH.toFloat() / photo.width, HEIGHT.toFloat() / photo.height)
        val srcW = (WIDTH / scale).roundToInt().coerceAtMost(photo.width)
        val srcH = (HEIGHT / scale).roundToInt().coerceAtMost(photo.height)
        val left = (photo.width - srcW) / 2
        val topY = (photo.height - srcH) / 2
        canvas.drawBitmap(
            photo,
            Rect(left, topY, left + srcW, topY + srcH),
            Rect(0, 0, WIDTH, HEIGHT),
            Paint(Paint.FILTER_BITMAP_FLAG or Paint.ANTI_ALIAS_FLAG),
        )
    }
}

/** Loading photos and handing finished cards to other apps. */
object ShareCardFiles {
    private const val AUTHORITY = "com.boohat.app.files"

    private fun shareDir(context: Context) = File(context.cacheDir, "share").apply { mkdirs() }

    /** A fresh, empty file the camera app can write a photo into. */
    fun newCameraUri(context: Context): Uri {
        shareDir(context).listFiles { f -> f.name.startsWith("camera-") }?.forEach { it.delete() }
        val file = File(shareDir(context), "camera-${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, AUTHORITY, file)
    }

    /** Decodes a photo at about card size, turned the right way up. Null if it can't be read. */
    fun loadPhoto(context: Context, uri: Uri): Bitmap? = runCatching { decodePhoto(context, uri) }.getOrNull()

    private fun decodePhoto(context: Context, uri: Uri): Bitmap? {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (min(bounds.outWidth, bounds.outHeight) / (sample * 2) >= ShareCardRenderer.WIDTH) sample *= 2
        val bitmap = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: return null
        val rotation = resolver.openInputStream(uri)?.use {
            when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
        return if (rotation == 0f) bitmap
        else Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, Matrix().apply { postRotate(rotation) }, true)
    }

    /** Opens the phone's share menu with the card as a JPEG. */
    fun share(context: Context, card: Bitmap) {
        val file = File(shareDir(context), "boohat-workout.jpg")
        file.outputStream().use { card.compress(Bitmap.CompressFormat.JPEG, 92, it) }
        val uri = FileProvider.getUriForFile(context, AUTHORITY, file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "image/jpeg"
            putExtra(Intent.EXTRA_STREAM, uri)
            clipData = ClipData.newRawUri("Workout", uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(send, "Share workout"))
    }

    /** Android 9 and older need the storage permission to save into the gallery. */
    fun needsStoragePermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED

    /** Saves the card to Pictures/Boohat so it shows in the gallery. Returns false if it failed. */
    fun saveToGallery(context: Context, card: Bitmap): Boolean = runCatching { writeToGallery(context, card) }.getOrDefault(false)

    private fun writeToGallery(context: Context, card: Bitmap): Boolean {
        val name = "Boohat-${System.currentTimeMillis()}.jpg"
        val resolver = context.contentResolver
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, name)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/Boohat")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
            resolver.openOutputStream(uri)?.use { card.compress(Bitmap.CompressFormat.JPEG, 95, it) } ?: return false
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } else {
            @Suppress("DEPRECATION")
            val dir = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "Boohat").apply { mkdirs() }
            val file = File(dir, name)
            file.outputStream().use { card.compress(Bitmap.CompressFormat.JPEG, 95, it) }
            @Suppress("DEPRECATION")
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DATA, file.absolutePath)
                put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            }
            resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
        }
        return true
    }
}
