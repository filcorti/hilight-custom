package com.hilight.studio

import org.json.JSONObject
import kotlin.math.abs
import kotlin.math.max

/**
 * On-screen mirror of the helper's renderer, delegating directly to [com.hilight.core.Renderer]
 * so preview and hardware frames stay mathematically identical without duplicating pattern logic.
 */
object Renderer {

    private val core = com.hilight.core.Renderer()

    private class CachedConfig(val ambient: Ambient, val json: JSONObject)

    @Volatile
    private var cached: CachedConfig? = null

    fun frame(pattern: Pattern, tMs: Long, cfg: Ambient, colorOverride: Int? = null): IntArray {
        val n = LED_COUNT
        if (pattern == Pattern.RANDOM) {
            // Deterministic stand-in so the preview animates without flickering randomly.
            val out = IntArray(n)
            val step = tMs / max(120, cfg.randomIntervalMs).toLong()
            for (i in 0 until n) {
                val seed = if (cfg.randomPerLed) step * 31 + i else step
                out[i] = hsv(((seed * 47) % 360).toFloat(), cfg.randomSaturation)
            }
            val b = (cfg.brightness * cfg.maxBrightness).toDouble().coerceIn(0.0, 1.0)
            if (b < 1.0) for (i in 0 until n) out[i] = scale(out[i], b)
            return out
        }

        val effective = if (cfg.pattern == pattern && (colorOverride == null || cfg.color == colorOverride)) {
            cfg
        } else {
            cfg.copy(pattern = pattern, color = colorOverride ?: cfg.color)
        }
        val json = cached?.takeIf { it.ambient == effective }?.json
            ?: effective.toJson().also { cached = CachedConfig(effective, it) }

        return core.frame(json, tMs, n)
    }

    fun scale(color: Int, k: Double): Int {
        val kk = k.coerceIn(0.0, 1.0)
        val r = (((color shr 16) and 0xFF) * kk).toInt()
        val g = (((color shr 8) and 0xFF) * kk).toInt()
        val b = ((color and 0xFF) * kk).toInt()
        return (0xFF shl 24) or (r shl 16) or (g shl 8) or b
    }

    fun hsv(h: Float, s: Float = 1f, v: Float = 1f): Int {
        val c = v * s
        val x = c * (1 - abs((h / 60f) % 2 - 1))
        val m = v - c
        val (r, g, b) = when (((h / 60).toInt()) % 6) {
            0 -> Triple(c, x, 0f)
            1 -> Triple(x, c, 0f)
            2 -> Triple(0f, c, x)
            3 -> Triple(0f, x, c)
            4 -> Triple(x, 0f, c)
            else -> Triple(c, 0f, x)
        }
        return (0xFF shl 24) or
            (((r + m) * 255).toInt() shl 16) or
            (((g + m) * 255).toInt() shl 8) or
            ((b + m) * 255).toInt()
    }
}
