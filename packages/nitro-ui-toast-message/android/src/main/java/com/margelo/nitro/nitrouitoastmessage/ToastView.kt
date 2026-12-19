package com.margelo.nitro.nitrouitoastmessage

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.Gravity
import android.view.MotionEvent
import android.view.VelocityTracker
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

/** One toast: badge or spinner, title and message, with tap, swipe and its own expiry timer. */
@SuppressLint("ViewConstructor")
internal class ToastView(context: Context, content: ToastContent) : LinearLayout(context) {
  var content: ToastContent = content
    private set

  /** Receives taps, swipes and expiry. Set by the presenter before the toast appears. */
  var onEvent: ((ToastEvent) -> Unit)? = null

  /** The vertical position the stack layout assigned; a drag adds its own offset on top. */
  private var stackY = 0f
  private var dragY = 0f
  private val density = resources.displayMetrics.density
  private val badge = TextView(context)
  private val spinner = ProgressBar(context, null, android.R.attr.progressBarStyleSmall)
  private val title = TextView(context)
  private val message = TextView(context)
  private val backgroundShape = GradientDrawable()
  private val badgeShape = GradientDrawable().apply { shape = GradientDrawable.OVAL }
  private val handler = Handler(Looper.getMainLooper())
  private val expire = Runnable { onEvent?.invoke(ToastEvent.EXPIRED) }
  private val touchSlop = ViewConfiguration.get(context).scaledTouchSlop
  private var velocity: VelocityTracker? = null
  private var downX = 0f
  private var downY = 0f
  private var isDragging = false
  private var isSwipedAway = false

  init {
    orientation = HORIZONTAL
    gravity = Gravity.CENTER_VERTICAL
    setPadding(dp(16), dp(14), dp(16), dp(14))
    background = backgroundShape
    elevation = dp(6).toFloat()
    isClickable = true
    accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE

    badge.background = badgeShape
    badge.gravity = Gravity.CENTER
    badge.setTextColor(0xFFFFFFFF.toInt())
    badge.setTypeface(Typeface.DEFAULT_BOLD)
    badge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
    badge.importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
    addView(badge, LayoutParams(dp(22), dp(22)).apply { marginEnd = dp(12) })
    addView(spinner, LayoutParams(dp(20), dp(20)).apply { marginEnd = dp(12) })

    title.setTypeface(Typeface.DEFAULT_BOLD)
    title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15f)
    message.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
    val texts = LinearLayout(context).apply { orientation = VERTICAL }
    texts.addView(title)
    texts.addView(message, LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = dp(2) })
    addView(texts, LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
    apply(content)
  }

  fun apply(content: ToastContent) {
    this.content = content
    val isDark = (resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
    val titleColor = content.titleColor?.let(ToastColor::fromRgba) ?: if (isDark) 0xFFFFFFFF.toInt() else 0xFF000000.toInt()
    val accent = content.accentColor?.let(ToastColor::fromRgba) ?: content.type.accentColor ?: titleColor

    backgroundShape.cornerRadius = content.cornerRadius.toFloat() * density
    backgroundShape.setColor(content.backgroundColor?.let(ToastColor::fromRgba) ?: if (isDark) 0xFF2C2C2E.toInt() else 0xFFFFFFFF.toInt())
    title.text = content.title
    title.setTextColor(titleColor)
    message.text = content.message
    message.visibility = if (content.message.isEmpty()) GONE else VISIBLE
    message.setTextColor(content.messageColor?.let(ToastColor::fromRgba) ?: if (isDark) 0xFFAEAEB2.toInt() else 0xFF6C6C70.toInt())

    val glyph = if (content.showIcon) content.type.glyph else null
    badge.text = glyph
    badge.visibility = if (glyph == null) GONE else VISIBLE
    badgeShape.setColor(accent)
    spinner.visibility = if (content.showIcon && content.type == ToastType.LOADING) VISIBLE else GONE
    spinner.indeterminateTintList = ColorStateList.valueOf(accent)

    contentDescription = if (content.message.isEmpty()) content.title else "${content.title}, ${content.message}"
    scheduleExpiry()
  }

  /** Moves the toast to its stack slot. While dragged, it moves there once released. */
  fun moveTo(y: Float, animated: Boolean) {
    stackY = y
    if (isDragging || isSwipedAway) return
    if (animated) animate().translationY(y).setDuration(300).start() else translationY = y
  }

  fun cancelExpiry() {
    handler.removeCallbacks(expire)
  }

  override fun performClick(): Boolean {
    super.performClick()
    onEvent?.invoke(ToastEvent.PRESSED)
    return true
  }

  @SuppressLint("ClickableViewAccessibility")
  override fun onTouchEvent(event: MotionEvent): Boolean {
    // A hiding toast (disabled by hide()) drops its gesture so no late PRESSED/SWIPED fires.
    if (isSwipedAway || !isEnabled) {
      velocity?.recycle()
      velocity = null
      isDragging = false
      return false
    }
    val dx = event.rawX - downX
    val dy = event.rawY - downY
    when (event.actionMasked) {
      MotionEvent.ACTION_DOWN -> {
        downX = event.rawX
        downY = event.rawY
        isDragging = false
        velocity = VelocityTracker.obtain().also { it.addMovement(event) }
      }
      MotionEvent.ACTION_MOVE -> {
        velocity?.addMovement(event)
        if (!isDragging && content.enableSwipeToDismiss && hypot(dx, dy) > touchSlop) {
          isDragging = true
          cancelExpiry()
          animate().cancel()
          parent?.requestDisallowInterceptTouchEvent(true)
        }
        if (isDragging) drag(dx, dy)
      }
      MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
        val tracker = velocity
        tracker?.addMovement(event)
        tracker?.computeCurrentVelocity(1000)
        val velocityX = tracker?.xVelocity ?: 0f
        val velocityY = tracker?.yVelocity ?: 0f
        tracker?.recycle()
        velocity = null
        if (!isDragging) {
          if (event.actionMasked == MotionEvent.ACTION_UP) performClick()
        } else {
          isDragging = false
          release(dx, dy, velocityX, velocityY, event.actionMasked == MotionEvent.ACTION_UP)
        }
      }
    }
    return true
  }

  private fun drag(dx: Float, dy: Float) {
    // Vertical drags only travel freely toward the toast's own edge.
    val edgeSign = if (content.position == ToastPosition.TOP) -1f else 1f
    val towardEdge = max(dy * edgeSign, 0f)
    val awayFromEdge = min(dy * edgeSign, 0f)
    dragY = (towardEdge + awayFromEdge * 0.15f) * edgeSign
    translationX = dx
    translationY = stackY + dragY
    alpha = 1f - min(abs(dx) / max(width, 1), 1f) * 0.6f
  }

  private fun release(dx: Float, dy: Float, velocityX: Float, velocityY: Float, completed: Boolean) {
    val edgeSign = if (content.position == ToastPosition.TOP) -1f else 1f
    val fling = 800 * density / 2.5f
    val horizontal = abs(dx) > width * 0.35f || abs(velocityX) > fling
    val vertical = dy * edgeSign > height * 0.5f || velocityY * edgeSign > fling
    if (completed && (horizontal || vertical)) {
      isSwipedAway = true
      cancelExpiry()
      onEvent?.invoke(ToastEvent.SWIPED)
      val distance = (rootView.width + width).toFloat()
      val animation = animate().alpha(0f).setDuration(200)
      if (horizontal) animation.translationX(if (dx < 0) -distance else distance)
      else animation.translationY(stackY + edgeSign * distance)
      animation.withEndAction { (parent as? ViewGroup)?.removeView(this) }.start()
    } else {
      dragY = 0f
      animate().translationX(0f).translationY(stackY).alpha(1f).setDuration(250).start()
      scheduleExpiry()
    }
  }

  private fun scheduleExpiry() {
    cancelExpiry()
    if (content.duration > 0) handler.postDelayed(expire, content.duration.toLong())
  }

  private fun dp(value: Int): Int = (value * density).toInt()
}
