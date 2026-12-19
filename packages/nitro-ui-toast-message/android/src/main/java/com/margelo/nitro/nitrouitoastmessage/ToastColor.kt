package com.margelo.nitro.nitrouitoastmessage

import android.graphics.Color

/** NitroUI-style `0xRRGGBBAA` color numbers. */
internal object ToastColor {
  /** Converts `0xRRGGBBAA` to an Android `0xAARRGGBB` color int. */
  fun fromRgba(value: Double): Int {
    val rgba = value.toLong().toInt()
    return Color.argb(rgba and 0xFF, (rgba ushr 24) and 0xFF, (rgba ushr 16) and 0xFF, (rgba ushr 8) and 0xFF)
  }
}
