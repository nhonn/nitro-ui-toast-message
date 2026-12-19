package com.margelo.nitro.nitrouitoastmessage

/** The type's fixed accent; `null` means the theme's (M3 error for ERROR, primary otherwise). */
internal val ToastType.accentColor: Int?
  get() = when (this) {
    ToastType.SUCCESS -> 0xFF34C759.toInt()
    ToastType.WARNING -> 0xFFFF9500.toInt()
    ToastType.INFO -> 0xFF0A84FF.toInt()
    ToastType.ERROR, ToastType.DEFAULT, ToastType.LOADING -> null
  }
