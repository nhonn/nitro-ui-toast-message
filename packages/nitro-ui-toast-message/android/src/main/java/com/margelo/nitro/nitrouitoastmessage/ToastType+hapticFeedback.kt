package com.margelo.nitro.nitrouitoastmessage

import android.os.Build
import android.view.HapticFeedbackConstants

/** The `HapticFeedbackConstants` value played when a toast of this type appears. */
internal val ToastType.hapticFeedback: Int
  get() = when (this) {
    ToastType.SUCCESS ->
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.CONFIRM
      else HapticFeedbackConstants.VIRTUAL_KEY
    ToastType.ERROR, ToastType.WARNING ->
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) HapticFeedbackConstants.REJECT
      else HapticFeedbackConstants.LONG_PRESS
    ToastType.DEFAULT, ToastType.INFO, ToastType.LOADING -> HapticFeedbackConstants.KEYBOARD_TAP
  }
