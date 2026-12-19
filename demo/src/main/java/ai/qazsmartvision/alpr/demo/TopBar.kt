package ai.qazsmartvision.alpr.demo

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding

/** A density-independent size in pixels. */
internal fun Context.dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

/**
 * Title bar with the brand logo, as on iOS: an optional back button, the logo and the screen title, and an
 * optional settings button on the right.
 */
internal fun Context.titleBar(
    title: String,
    background: Int,
    onBack: (() -> Unit)? = null,
    onSettings: (() -> Unit)? = null,
): LinearLayout {
    val bar = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setBackgroundColor(background)
        setPadding(dp(8), dp(12), dp(16), dp(12))
    }
    onBack?.let { bar.addView(iconButton(R.drawable.ic_back, getString(R.string.back), it)) }
    bar.addView(ImageView(this).apply {
        setImageResource(R.drawable.qsv_logo)
        contentDescription = getString(R.string.brand_name)
        layoutParams = LinearLayout.LayoutParams(dp(36), dp(36)).apply { marginStart = dp(4) }
    })
    bar.addView(TextView(this).apply {
        text = title
        setTextColor(Color.WHITE)
        setTypeface(typeface, android.graphics.Typeface.BOLD)
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f)
        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT,
            LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(12) }
    })
    bar.addView(View(this), LinearLayout.LayoutParams(0, 0, 1f))
    onSettings?.let { bar.addView(iconButton(R.drawable.ic_settings, getString(R.string.settings_title), it)) }
    // Keep the bar below the status bar when it is at the top of the screen.
    ViewCompat.setOnApplyWindowInsetsListener(bar) { v: View, insets ->
        val top = insets.getInsets(WindowInsetsCompat.Type.statusBars()).top
        v.updatePadding(top = top + dp(12))
        insets
    }
    return bar
}

private fun Context.iconButton(icon: Int, description: String, onClick: () -> Unit): ImageButton =
    ImageButton(this).apply {
        setImageResource(icon)
        imageTintList = ColorStateList.valueOf(Color.WHITE)
        background = null
        contentDescription = description
        layoutParams = LinearLayout.LayoutParams(dp(44), dp(44))
        setOnClickListener { onClick() }
    }
