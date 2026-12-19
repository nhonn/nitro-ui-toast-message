package com.margelo.nitro.nitrouitoastmessage

import android.graphics.BitmapFactory
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.annotation.Keep
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.FragmentActivity
import com.facebook.proguard.annotations.DoNotStrip
import com.margelo.nitro.core.ArrayBuffer
import com.margelo.nitro.core.Callback
import com.margelo.nitro.core.callAndForget
import com.margelo.nitro.renderer.ActivityAttachment
import com.margelo.nitro.renderer.AndroidHost
import kotlin.math.min

/**
 * Draws toasts in an overlay on top of the NitroUI Activity's content. The overlay takes no
 * touches itself, so the app below stays interactive. Runs on the main Looper.
 */
@Keep
@DoNotStrip
class HybridToastPresenter : HybridToastPresenterSpec(), ActivityAttachment {
  companion object : HybridToastPresenterSpec.Companion {
    private const val GAP_DP = 8
    private const val MARGIN_DP = 16
    private const val MAX_WIDTH_DP = 560

    override fun constructor(): HybridToastPresenter = HybridToastPresenter()
  }

  private var overlay: FrameLayout? = null
  private val views = HashMap<Double, ToastView>()

  /** Each stack, oldest first. The newest toast sits closest to the screen edge. */
  private val stacks = HashMap<ToastPosition, MutableList<ToastView>>()

  init {
    AndroidHost.register(this)
  }

  override fun present(content: ToastContent, onEvent: Callback<(event: ToastEvent) -> Unit>) {
    check(views[content.key] == null) { "Toast ${content.key} is already presented." }
    val overlay = prepareOverlay()
    val view = ToastView(AndroidHost.context, content)
    view.onEvent = { event ->
      if (event == ToastEvent.SWIPED) forget(view)
      onEvent.callAndForget(event)
    }
    views[content.key] = view
    stacks.getOrPut(content.position) { mutableListOf() }.add(view)
    overlay.addView(view, FrameLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP or Gravity.CENTER_HORIZONTAL))

    // Start just past the edge, then let the stack layout animate it in.
    view.alpha = 0f
    view.scaleX = 0.95f
    view.scaleY = 0.95f
    layout(content.position, animated = false, only = view)
    view.translationY += if (content.position == ToastPosition.TOP) -view.measuredHeight.toFloat() else view.measuredHeight.toFloat()
    view.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(300).start()
    layout(content.position, animated = true)

    if (content.enableHaptics) overlay.performHapticFeedback(content.type.hapticFeedback)
  }

  override fun update(content: ToastContent) {
    val view = views[content.key] ?: return
    view.apply(content)
    layout(view.content.position, animated = true)
  }

  override fun registerIcon(name: String, data: ArrayBuffer) {
    val bytes = data.toByteArray()
    val bitmap = requireNotNull(BitmapFactory.decodeByteArray(bytes, 0, bytes.size)) { "Toast icon \"$name\" is not a PNG or JPEG image." }
    ToastIcons.registered[name] = bitmap
    val positions = HashSet<ToastPosition>()
    for (view in views.values) if (view.content.icon == name) {
      view.refreshIcon()
      positions.add(view.content.position)
    }
    // The icon column can rewrap the text, so remeasure those stacks.
    for (position in positions) layout(position, animated = true)
  }

  override fun hide(key: Double) {
    val view = views[key] ?: return
    forget(view)
    view.cancelExpiry()
    view.isEnabled = false
    val shift = view.height * 0.5f * if (view.content.position == ToastPosition.TOP) -1 else 1
    view.animate().alpha(0f).translationYBy(shift).scaleX(0.95f).scaleY(0.95f).setDuration(200).setInterpolator(exitInterpolator)
      .withEndAction { (view.parent as? ViewGroup)?.removeView(view) }
      .start()
  }

  override fun onActivityAttached(activity: FragmentActivity) {
    val overlay = overlay ?: return
    if (overlay.parent == null) activity.findViewById<ViewGroup>(android.R.id.content).addView(overlay, matchParent())
  }

  override fun onActivityDetached() {
    overlay?.let { (it.parent as? ViewGroup)?.removeView(it) }
  }

  /** Drops a toast from the bookkeeping and closes the gap it leaves. Its view animates out on its own. */
  private fun forget(view: ToastView) {
    if (views.remove(view.content.key) == null) return
    stacks[view.content.position]?.remove(view)
    layout(view.content.position, animated = true)
  }

  private fun prepareOverlay(): FrameLayout {
    val content = AndroidHost.activity.findViewById<ViewGroup>(android.R.id.content)
    val overlay = overlay ?: FrameLayout(AndroidHost.context).also { created ->
      created.clipChildren = false
      created.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_AUTO
      // Rotation and inset changes move every stack.
      created.addOnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
        for (position in stacks.keys) layout(position, animated = false)
      }
      overlay = created
    }
    if (overlay.parent !== content) {
      (overlay.parent as? ViewGroup)?.removeView(overlay)
      content.addView(overlay, matchParent())
    }
    overlay.bringToFront()
    return overlay
  }

  /** Positions a stack's toasts from the safe edge, newest first. `only` limits it to one view. */
  private fun layout(position: ToastPosition, animated: Boolean, only: ToastView? = null) {
    val overlay = overlay ?: return
    val stack = stacks[position] ?: return
    val container = overlay.parent as? View ?: return
    val density = overlay.resources.displayMetrics.density
    val insets = ViewCompat.getRootWindowInsets(container)
      ?.getInsets(WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout())
    val containerHeight = container.height.toFloat()
    val width = min(container.width - (2 * MARGIN_DP * density).toInt(), (MAX_WIDTH_DP * density).toInt())
    var distance = 0f
    for (view in stack.asReversed()) {
      if (view.layoutParams.width != width) view.layoutParams = view.layoutParams.apply { this.width = width }
      view.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY), View.MeasureSpec.UNSPECIFIED)
      val height = view.measuredHeight
      val edge = view.content.offset.toFloat() * density + distance
      val y = if (position == ToastPosition.TOP) (insets?.top ?: 0) + edge
      else containerHeight - (insets?.bottom ?: 0) - edge - height
      if (only == null || view === only) view.moveTo(y, animated)
      distance += height + GAP_DP * density
    }
  }

  private fun matchParent() = FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT)
}
