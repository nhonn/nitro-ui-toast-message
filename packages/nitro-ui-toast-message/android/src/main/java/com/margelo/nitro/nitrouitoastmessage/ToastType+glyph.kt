package com.margelo.nitro.nitrouitoastmessage

/** The glyph drawn in the type's colored badge, or `null` when the type has no icon. */
internal val ToastType.glyph: String?
  get() = when (this) {
    ToastType.SUCCESS -> "✓"
    ToastType.ERROR -> "✕"
    ToastType.WARNING -> "!"
    ToastType.INFO -> "i"
    ToastType.DEFAULT, ToastType.LOADING -> null
  }
