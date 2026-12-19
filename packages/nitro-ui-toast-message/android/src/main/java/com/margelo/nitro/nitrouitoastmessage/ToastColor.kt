package com.margelo.nitro.nitrouitoastmessage

import android.R as AndroidR
import android.content.Context
import android.graphics.Color
import android.os.Build
import android.view.animation.Interpolator
import android.view.animation.PathInterpolator
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin
import kotlin.math.sqrt

/** NitroUI-style `0xRRGGBBAA` color numbers. */
internal object ToastColor {
  /** Converts `0xRRGGBBAA` to an Android `0xAARRGGBB` color int. */
  fun fromRgba(value: Double): Int {
    val rgba = value.toLong().toInt()
    return Color.argb(rgba and 0xFF, (rgba ushr 24) and 0xFF, (rgba ushr 16) and 0xFF, (rgba ushr 8) and 0xFF)
  }
}

/**
 * Material 3 default colors. Android 14+ reads the system's dynamic color roles, Android 12–13 their
 * closest wallpaper tones, and older versions fall back to the M3 baseline palette.
 */
internal class ToastPalette(context: Context, isDark: Boolean) {
  val surface: Int
  val onSurface: Int
  val onSurfaceVariant: Int
  val primary: Int
  val error: Int

  init {
    fun c(light: Int, dark: Int) = context.getColor(if (isDark) dark else light)
    fun s(light: Long, dark: Long) = (if (isDark) dark else light).toInt()
    when {
      Build.VERSION.SDK_INT >= 34 -> {
        surface = c(AndroidR.color.system_surface_container_high_light, AndroidR.color.system_surface_container_high_dark)
        onSurface = c(AndroidR.color.system_on_surface_light, AndroidR.color.system_on_surface_dark)
        onSurfaceVariant = c(AndroidR.color.system_on_surface_variant_light, AndroidR.color.system_on_surface_variant_dark)
        primary = c(AndroidR.color.system_primary_light, AndroidR.color.system_primary_dark)
        error = c(AndroidR.color.system_error_light, AndroidR.color.system_error_dark)
      }
      Build.VERSION.SDK_INT >= 31 -> {
        surface = c(AndroidR.color.system_neutral1_100, AndroidR.color.system_neutral1_800)
        onSurface = c(AndroidR.color.system_neutral1_900, AndroidR.color.system_neutral1_100)
        onSurfaceVariant = c(AndroidR.color.system_neutral2_700, AndroidR.color.system_neutral2_200)
        primary = c(AndroidR.color.system_accent1_600, AndroidR.color.system_accent1_200)
        error = s(0xFFB3261E, 0xFFF2B8B5)
      }
      else -> {
        surface = s(0xFFECE6F0, 0xFF2B2930)
        onSurface = s(0xFF1D1B20, 0xFFE6E0E9)
        onSurfaceVariant = s(0xFF49454F, 0xFFCAC4D0)
        primary = s(0xFF6750A4, 0xFFD0BCFF)
        error = s(0xFFB3261E, 0xFFF2B8B5)
      }
    }
  }
}

/** M3 Expressive default spatial spring (damping 0.9, stiffness 700) sampled over [durationMs]. */
internal class SpringInterpolator(private val durationMs: Long) : Interpolator {
  override fun getInterpolation(input: Float): Float {
    if (input >= 1f) return 1f
    val t = input * durationMs / 1000.0
    val w = sqrt(700.0)
    val z = 0.9
    val wd = w * sqrt(1 - z * z)
    return (1 - exp(-z * w * t) * (cos(wd * t) + z * w / wd * sin(wd * t))).toFloat()
  }
}

/** M3 emphasized-accelerate curve for exits. Set explicitly: a view's animator keeps its last interpolator. */
internal val exitInterpolator = PathInterpolator(0.3f, 0f, 0.8f, 0.15f)
