package com.example.data

import android.content.Context
import android.graphics.*
import android.net.Uri
import java.util.concurrent.ConcurrentHashMap

object ScenarioImageGenerator {

    private val cache = ConcurrentHashMap<String, Bitmap>()

    fun resolveBitmap(context: Context, keyOrUri: String): Bitmap? {
        if (keyOrUri.isBlank()) return null
        if (keyOrUri.startsWith("content://") || keyOrUri.startsWith("file://")) {
            return decodeUriSafely(context, Uri.parse(keyOrUri))
        }
        return getScenarioBitmap(keyOrUri)
    }

    fun getScenarioBitmap(key: String): Bitmap {
        return cache.getOrPut(key) {
            when (key) {
                "scenario_power_wire" -> drawSnappedPowerWire()
                "scenario_pothole" -> drawMainRoadPothole()
                "scenario_curb_puddle" -> drawSmallCurbPuddle()
                "scenario_waste_bin" -> drawOverflowingWasteBin()
                "scenario_coffee_mug" -> drawIndoorCoffeeMug()
                "demo_wayanad_landslide" -> drawWayanadLandslide()
                "demo_kochi_drain" -> drawBlockedDrain()
                "repaired_asphalt_road" -> drawCleanResurfacedRoad()
                else -> drawCleanResurfacedRoad()
            }
        }
    }

    fun decodeUriSafely(context: Context, uri: Uri, maxDim: Int = 1024): Bitmap? {
        return try {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, opts)
            }
            var sampleSize = 1
            while (opts.outWidth / sampleSize > maxDim || opts.outHeight / sampleSize > maxDim) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            }
        } catch (_: Exception) {
            null
        }
    }

    private fun createCanvasBitmap(w: Int = 640, h: Int = 440): Pair<Bitmap, Canvas> {
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        return bmp to Canvas(bmp)
    }

    private fun drawSkyAndPalms(canvas: Canvas, w: Float, h: Float, skyTop: Int, skyBot: Int) {
        val skyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, 0f, 0f, h * 0.48f, skyTop, skyBot, Shader.TileMode.CLAMP)
        }
        canvas.drawRect(0f, 0f, w, h * 0.48f, skyPaint)

        // Tropical green foliage strip
        val treePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#166534") }
        for (i in 0..8) {
            canvas.drawCircle(i * 85f + 20f, h * 0.43f + (i % 2) * 10f, 48f, treePaint)
        }
        val brightFoliage = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#15803D") }
        for (i in 0..7) {
            canvas.drawCircle(i * 95f + 50f, h * 0.45f, 36f, brightFoliage)
        }
    }

    private fun drawSnappedPowerWire(): Bitmap {
        val (bmp, c) = createCanvasBitmap()
        val w = bmp.width.toFloat()
        val h = bmp.height.toFloat()
        drawSkyAndPalms(c, w, h, Color.parseColor("#CBD5E1"), Color.parseColor("#E2E8F0"))

        // Small bakery storefront on left
        val shopPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FEF3C7") }
        c.drawRect(18f, 115f, 195f, 235f, shopPaint)
        val roofPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0284C7") }
        c.drawRect(12f, 108f, 202f, 132f, roofPaint)
        val signText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; textSize = 15f; isFakeBoldText = true
        }
        c.drawText("ANIL BAKERY - WARD 14", 24f, 125f, signText)

        // Wet dark asphalt road
        val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, h * 0.48f, 0f, h, Color.parseColor("#334155"), Color.parseColor("#1E293B"), Shader.TileMode.CLAMP)
        }
        c.drawRect(0f, h * 0.48f, w, h, roadPaint)

        // Wet glossy puddles on road
        val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#5593C5FD") }
        c.drawOval(RectF(90f, 280f, 520f, 395f), sheenPaint)

        // Concrete KSEB utility pole
        val polePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#94A3B8") }
        c.drawRect(475f, 24f, 496f, 275f, polePaint)
        c.drawRect(435f, 58f, 536f, 68f, polePaint)

        // Snapped hanging black overhead power cable
        val wirePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            style = Paint.Style.STROKE
            strokeWidth = 6f
            strokeCap = Paint.Cap.ROUND
        }
        val wirePath = Path().apply {
            moveTo(445f, 65f)
            cubicTo(390f, 175f, 360f, 325f, 235f, 345f)
            quadTo(170f, 355f, 130f, 330f)
        }
        c.drawPath(wirePath, wirePaint)

        // Bright electric sparks at wet road contact
        val glowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#99FACC15") }
        c.drawCircle(235f, 345f, 30f, glowPaint)
        val sparkCore = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FEF08A") }
        c.drawCircle(235f, 345f, 14f, sparkCore)
        val arcPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#F97316"); strokeWidth = 3.5f; style = Paint.Style.STROKE
        }
        for (a in 0 until 8) {
            val rad = Math.toRadians(a * 45.0)
            c.drawLine(
                235f + (Math.cos(rad) * 12).toFloat(),
                345f + (Math.sin(rad) * 12).toFloat(),
                235f + (Math.cos(rad) * 34).toFloat(),
                345f + (Math.sin(rad) * 34).toFloat(),
                arcPaint
            )
        }
        return bmp
    }

    private fun drawMainRoadPothole(): Bitmap {
        val (bmp, c) = createCanvasBitmap()
        val w = bmp.width.toFloat()
        val h = bmp.height.toFloat()
        drawSkyAndPalms(c, w, h, Color.parseColor("#7DD3FC"), Color.parseColor("#E0F2FE"))

        // Asphalt street
        val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, h * 0.45f, 0f, h, Color.parseColor("#475569"), Color.parseColor("#1E293B"), Shader.TileMode.CLAMP)
        }
        c.drawRect(0f, h * 0.45f, w, h, roadPaint)

        // Broken white lane dashes
        val lanePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E2E8F0"); strokeWidth = 6f }
        c.drawLine(40f, 240f, 160f, 240f, lanePaint)
        c.drawLine(470f, 240f, 600f, 240f, lanePaint)

        // Jagged broken asphalt rim of huge pothole
        val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0F172A") }
        val potholeRim = Path().apply {
            moveTo(155f, 295f)
            lineTo(220f, 255f)
            lineTo(355f, 250f)
            lineTo(465f, 285f)
            lineTo(490f, 355f)
            lineTo(390f, 395f)
            lineTo(215f, 385f)
            lineTo(145f, 345f)
            close()
        }
        c.drawPath(potholeRim, rimPaint)

        // Muddy water inside deep pothole
        val mudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(315f, 325f, 155f, Color.parseColor("#92400E"), Color.parseColor("#451A03"), Shader.TileMode.CLAMP)
        }
        c.drawOval(RectF(168f, 268f, 472f, 382f), mudPaint)

        // Water ripples
        val ripplePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#88FDE68A"); style = Paint.Style.STROKE; strokeWidth = 2.5f
        }
        c.drawOval(RectF(230f, 295f, 410f, 350f), ripplePaint)
        c.drawOval(RectF(265f, 308f, 370f, 336f), ripplePaint)
        return bmp
    }

    private fun drawSmallCurbPuddle(): Bitmap {
        val (bmp, c) = createCanvasBitmap()
        val w = bmp.width.toFloat()
        val h = bmp.height.toFloat()
        drawSkyAndPalms(c, w, h, Color.parseColor("#38BDF8"), Color.parseColor("#F0F9FF"))

        // Clean dry sunny road
        val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#64748B") }
        c.drawRect(0f, h * 0.45f, w, h, roadPaint)

        // Dry crisp yellow lane marking
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FACC15"); strokeWidth = 6f }
        c.drawLine(0f, h * 0.68f, w, h * 0.68f, linePaint)

        // Concrete curb on bottom edge
        val curbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#CBD5E1") }
        c.drawRect(0f, h * 0.85f, w, h, curbPaint)

        // Tiny shallow clear puddle only by the curb
        val puddlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#9938BDF8") }
        c.drawOval(RectF(210f, h * 0.80f, 385f, h * 0.87f), puddlePaint)
        return bmp
    }

    private fun drawOverflowingWasteBin(): Bitmap {
        val (bmp, c) = createCanvasBitmap()
        val w = bmp.width.toFloat()
        val h = bmp.height.toFloat()
        drawSkyAndPalms(c, w, h, Color.parseColor("#BAE6FD"), Color.parseColor("#F8FAFC"))

        // Compound wall & clinic sign
        val wallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F1F5F9") }
        c.drawRect(0f, 125f, w, 240f, wallPaint)
        val clinicText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F766E"); textSize = 18f; isFakeBoldText = true
        }
        c.drawText("WARD 19 HEALTH CENTRE", 36f, 165f, clinicText)

        // Sidewalk + concrete roadside drain
        val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#475569") }
        c.drawRect(0f, 240f, w, h, roadPaint)
        val drainPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1E293B") }
        c.drawRect(0f, 345f, w, 405f, drainPaint)

        // Green municipal dumpster bin
        val binPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#15803D") }
        c.drawRoundRect(RectF(215f, 195f, 435f, 350f), 12f, 12f, binPaint)

        // Overflowing colorful trash bags & spilled litter into drain
        val bagColors = listOf("#0F172A", "#2563EB", "#DC2626", "#F59E0B", "#E2E8F0", "#1E293B")
        val bagPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val positions = listOf(
            245f to 192f, 310f to 178f, 375f to 190f,
            195f to 335f, 255f to 362f, 345f to 372f, 455f to 342f, 495f to 368f
        )
        positions.forEachIndexed { idx, (cx, cy) ->
            bagPaint.color = Color.parseColor(bagColors[idx % bagColors.size])
            c.drawCircle(cx, cy, 28f + (idx % 3) * 6f, bagPaint)
        }
        return bmp
    }

    private fun drawIndoorCoffeeMug(): Bitmap {
        val (bmp, c) = createCanvasBitmap()
        val w = bmp.width.toFloat()
        val h = bmp.height.toFloat()

        // Warm indoor wall
        val wallPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FEF9C3") }
        c.drawRect(0f, 0f, w, h * 0.56f, wallPaint)

        // Polished wooden study desk
        val deskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, h * 0.56f, 0f, h, Color.parseColor("#92400E"), Color.parseColor("#78350F"), Shader.TileMode.CLAMP)
        }
        c.drawRect(0f, h * 0.56f, w, h, deskPaint)

        // Notebook on desk
        val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        c.drawRoundRect(RectF(60f, 275f, 240f, 395f), 8f, 8f, notePaint)

        // Ceramic white coffee mug
        val handlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE; style = Paint.Style.STROKE; strokeWidth = 18f
        }
        c.drawArc(RectF(365f, 210f, 445f, 310f), -90f, 180f, false, handlePaint)
        val mugPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#F8FAFC") }
        c.drawRoundRect(RectF(255f, 185f, 395f, 355f), 20f, 20f, mugPaint)
        val coffeePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#451A03") }
        c.drawOval(RectF(265f, 175f, 385f, 212f), coffeePaint)

        // Gentle steam lines
        val steamPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#99FFFFFF"); style = Paint.Style.STROKE; strokeWidth = 5f
        }
        c.drawLine(305f, 155f, 300f, 105f, steamPaint)
        c.drawLine(340f, 150f, 348f, 95f, steamPaint)
        return bmp
    }

    private fun drawWayanadLandslide(): Bitmap {
        val (bmp, c) = createCanvasBitmap()
        val w = bmp.width.toFloat()
        val h = bmp.height.toFloat()
        drawSkyAndPalms(c, w, h, Color.parseColor("#64748B"), Color.parseColor("#94A3B8"))

        // Steep Western Ghats hill slope on right
        val hillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#14532D") }
        val hill = Path().apply {
            moveTo(220f, h * 0.55f); lineTo(w, 40f); lineTo(w, h * 0.65f); close()
        }
        c.drawPath(hill, hillPaint)

        // Ghat highway
        val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#334155") }
        c.drawRect(0f, h * 0.52f, w, h, roadPaint)

        // Landslide mud & boulders covering lanes
        val mudPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#78350F") }
        val slide = Path().apply {
            moveTo(260f, 215f); lineTo(w, 130f); lineTo(w, h); lineTo(90f, h); lineTo(160f, 300f); close()
        }
        c.drawPath(slide, mudPaint)

        val boulderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#57534E") }
        c.drawCircle(350f, 325f, 44f, boulderPaint)
        c.drawCircle(445f, 295f, 52f, boulderPaint)
        c.drawCircle(245f, 368f, 36f, boulderPaint)
        return bmp
    }

    private fun drawBlockedDrain(): Bitmap {
        val (bmp, c) = createCanvasBitmap()
        val w = bmp.width.toFloat()
        val h = bmp.height.toFloat()
        drawSkyAndPalms(c, w, h, Color.parseColor("#93C5FD"), Color.parseColor("#E0F2FE"))
        val roadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#475569") }
        c.drawRect(0f, h * 0.45f, w, h, roadPaint)
        val gratePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1E293B") }
        c.drawRect(140f, 280f, 500f, 380f, gratePaint)
        val siltPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#92400E") }
        c.drawOval(RectF(170f, 295f, 465f, 370f), siltPaint)
        return bmp
    }

    private fun drawCleanResurfacedRoad(): Bitmap {
        val (bmp, c) = createCanvasBitmap()
        val w = bmp.width.toFloat()
        val h = bmp.height.toFloat()

        // Bright sunlit Kerala morning sky
        drawSkyAndPalms(c, w, h, Color.parseColor("#0EA5E9"), Color.parseColor("#E0F2FE"))

        // Warm morning sun glow
        val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#FEF08A") }
        c.drawCircle(545f, 68f, 34f, sunPaint)

        // Freshly resurfaced smooth dark asphalt carriageway
        val asphaltPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(0f, h * 0.46f, 0f, h, Color.parseColor("#334155"), Color.parseColor("#1E293B"), Shader.TileMode.CLAMP)
        }
        c.drawRect(0f, h * 0.46f, w, h, asphaltPaint)

        // Clean concrete curbs on both sides
        val curbPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#E2E8F0") }
        c.drawRect(0f, h * 0.46f, w, h * 0.50f, curbPaint)
        c.drawRect(0f, h * 0.90f, w, h, curbPaint)

        // Crisp newly painted white thermoplastic lane dashes
        val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; strokeWidth = 10f }
        c.drawLine(45f, h * 0.70f, 165f, h * 0.70f, dashPaint)
        c.drawLine(255f, h * 0.70f, 385f, h * 0.70f, dashPaint)
        c.drawLine(475f, h * 0.70f, 595f, h * 0.70f, dashPaint)

        // Clean sunlit sheen signifying unobstructed repaired road
        val glintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#22FFFFFF") }
        c.drawOval(RectF(120f, 240f, 520f, 370f), glintPaint)
        return bmp
    }
}
