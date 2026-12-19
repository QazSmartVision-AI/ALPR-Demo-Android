package ai.qazsmartvision.alpr.demo

import android.content.Context
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.slider.Slider
import java.util.Locale

/**
 * Settings, the same sections and wording as the iOS demo: the vehicle details to read, the plate options,
 * and the two thresholds. Changes apply at once: the live camera reads them on the next frame, and the gallery
 * reads its photo again when it is shown.
 */
class SettingsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ContextCompat.getColor(this@SettingsActivity, R.color.background))
        }
        root.addView(titleBar(getString(R.string.settings_title), ContextCompat.getColor(this, R.color.brand_primary),
            onBack = { finish() }), ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(24))
        }
        body.addView(sectionTitle(R.string.settings_vehicle_section))
        body.addView(card(
            switchRow(R.string.settings_colour, AppSettings.COLOR),
            switchRow(R.string.settings_make_model, AppSettings.MAKE_MODEL),
            switchRow(R.string.settings_body_style, AppSettings.BODY_STYLE),
        ))
        body.addView(footer(R.string.settings_vehicle_footer))

        body.addView(sectionTitle(R.string.settings_plate_section))
        body.addView(card(switchRow(R.string.settings_country, AppSettings.COUNTRY), plateScopeGroup()))
        body.addView(footer(R.string.settings_plate_footer))

        body.addView(sectionTitle(R.string.settings_thresholds))
        body.addView(card(
            sliderRow(R.string.settings_detection, AppSettings.SCORE, AppSettings.DEFAULT_SCORE, 0.1f, 0.9f),
            sliderRow(R.string.settings_reading, AppSettings.MIN_RECOGNITION, AppSettings.DEFAULT_MIN_RECOGNITION, 0f, 0.5f),
        ))
        body.addView(footer(R.string.settings_threshold_footer))

        body.addView(MaterialButton(this).apply {
            text = getString(R.string.settings_reset)
            setTextColor(ContextCompat.getColor(this@SettingsActivity, R.color.spoof))
            setOnClickListener {
                AppSettings.reset(this@SettingsActivity)
                recreate()
            }
        }, LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
            topMargin = dp(16)
        })

        root.addView(ScrollView(this).apply { addView(body) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun sectionTitle(text: Int): TextView = TextView(this).apply {
        setText(text)
        textSize = 14f
        setTextColor(ContextCompat.getColor(this@SettingsActivity, R.color.on_surface_variant))
        setPadding(dp(4), dp(20), 0, dp(8))
    }

    private fun footer(text: Int): TextView = TextView(this).apply {
        setText(text)
        textSize = 13f
        setTextColor(ContextCompat.getColor(this@SettingsActivity, R.color.on_surface_variant))
        setPadding(dp(4), dp(8), dp(4), 0)
    }

    /** A rounded group of rows, as on iOS's Form sections. */
    private fun card(vararg rows: android.view.View): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        background = GradientDrawable().apply {
            cornerRadius = dp(16).toFloat()
            setColor(ContextCompat.getColor(this@SettingsActivity, R.color.surface_variant))
        }
        setPadding(dp(16), dp(8), dp(16), dp(12))
        rows.forEach { addView(it) }
    }

    private fun switchRow(label: Int, key: String): MaterialSwitch = MaterialSwitch(this).apply {
        setText(label)
        isChecked = prefs().getBoolean(key, false)
        setOnCheckedChangeListener { _, checked ->
            AppSettings.edit(this@SettingsActivity) { putBoolean(key, checked) }
        }
    }

    private fun plateScopeGroup(): RadioGroup {
        val anyPlate = RadioButton(this).apply { setText(R.string.settings_all_plates); id = 1 }
        val inVehicle = RadioButton(this).apply { setText(R.string.settings_only_in_vehicle); id = 2 }
        val inVehicleOnly = prefs().getString(AppSettings.PLATE_SCOPE, AppSettings.SCOPE_ANY) == AppSettings.SCOPE_IN_VEHICLE
        return RadioGroup(this).apply {
            addView(anyPlate)
            addView(inVehicle)
            check(if (inVehicleOnly) 2 else 1)
            setOnCheckedChangeListener { _, checkedId ->
                val scope = if (checkedId == 2) AppSettings.SCOPE_IN_VEHICLE else AppSettings.SCOPE_ANY
                AppSettings.edit(this@SettingsActivity) { putString(AppSettings.PLATE_SCOPE, scope) }
            }
        }
    }

    /** A label with its value, and a slider that saves the value in steps of 0.05. */
    private fun sliderRow(label: Int, key: String, default: Float, from: Float, to: Float): LinearLayout {
        val value = prefs().getFloat(key, default)
        val text = TextView(this)
        fun show(v: Float) = text.setText(getString(label, format(v)))
        show(value)
        val slider = Slider(this).apply {
            valueFrom = from
            valueTo = to
            stepSize = 0.05f
            this.value = value.coerceIn(from, to)
            addOnChangeListener { _, v, fromUser ->
                if (fromUser) {
                    val rounded = Math.round(v * 100) / 100f
                    show(rounded)
                    AppSettings.edit(this@SettingsActivity) { putFloat(key, rounded) }
                }
            }
        }
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(8), 0, dp(8))
            addView(text)
            addView(slider)
        }
    }

    private fun format(v: Float): String = String.format(Locale.US, "%.2f", v)

    private fun prefs() = getSharedPreferences("alpr_settings", Context.MODE_PRIVATE)
}
