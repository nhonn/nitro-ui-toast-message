package com.margelo.nitro.nitrouitoastmessage

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable

/** Custom toast icons. Runs on the main Looper. */
internal object ToastIcons {
  /** Images sent from JS with `registerIcon`, by name. Shared by every presenter. */
  // shortcut: never evicted, fine for a few app icons; switch to LruCache if callers pass many distinct URLs (avatars).
  val registered = HashMap<String, Bitmap>()

  private val resourceName = Regex("[a-z0-9_]+")

  /** The icon's drawable and whether to tint it: a drawable resource is tinted, a registered image keeps its colors. */
  @SuppressLint("DiscouragedApi") // Icons are named at runtime from JS.
  fun resolve(context: Context, name: String): Pair<Drawable, Boolean>? {
    registered[name]?.let { return BitmapDrawable(context.resources, it) to false }
    if (!resourceName.matches(name)) return null
    val id = context.resources.getIdentifier(name, "drawable", context.packageName)
    return if (id == 0) null else context.getDrawable(id)?.let { it to true }
  }
}
