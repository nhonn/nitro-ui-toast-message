package com.margelo.nitro.nitrouitoastmessage

/** The type's default accent; `null` means the title color. */
internal val ToastType.accentColor: Int?
  get() = when (this) {
    ToastType.SUCCESS -> 0xFF34C759.toInt()
    ToastType.ERROR -> 0xFFFF3B30.toInt()
    ToastType.WARNING -> 0xFFFF9500.toInt()
    ToastType.INFO -> 0xFF0A84FF.toInt()
    ToastType.DEFAULT, ToastType.LOADING -> null
  }
