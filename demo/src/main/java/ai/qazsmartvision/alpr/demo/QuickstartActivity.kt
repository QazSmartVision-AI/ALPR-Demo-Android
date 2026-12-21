package ai.qazsmartvision.alpr.demo

import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

/**
 * In-app quickstart: how to add the ALPR SDK, a first recognition, the options and the usual problems.
 * The same steps as the iOS demo, with the Android calls.
 */
class QuickstartActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(ContextCompat.getColor(this@QuickstartActivity, R.color.background))
        }
        root.addView(titleBar(getString(R.string.quickstart_title), ContextCompat.getColor(this, R.color.brand_primary),
            onBack = { finish() }), ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)

        val body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(24))
        }
        body.addView(text(getString(R.string.quickstart_intro), 15f, secondary = true))

        body.addView(step(1, "Add the SDK",
            text("Copy alprsdk-release.aar into libs/ and add it to the app: implementation files(\"libs/alprsdk-release.aar\"). The models and the native library are inside the AAR."),
            text("Add your license to assets/licenses.properties, on one line under the app's package name. The SDK checks it when the engine is created."),
        ))
        body.addView(step(2, "Recognize a photo",
            text("Create the engine once. Run recognition off the main thread."),
            code("""
                import ai.qazsmartvision.alprsdk.Alpr

                val alpr = Alpr.create(context, license = licenseText)

                val result = withContext(Dispatchers.Default) {
                    alpr.recognize(bitmap)
                }
                for (plate in result.plates) {
                    println("${'$'}{plate.text} ${'$'}{plate.country ?: "-"}")
                }
            """),
        ))
        body.addView(step(3, "Choose what to read",
            text("Detection and plate reading always run. The vehicle and plate details are optional."),
            code("""
                val result = alpr.recognize(
                    bitmap,
                    options = AlprOptions(
                        color = true,
                        makeModel = true,
                        bodyStyle = false,
                        country = false,
                        plateScope = PlateScope.IN_VEHICLE,
                    ),
                )
            """),
        ))
        body.addView(step(4, "Live camera frames",
            text("Use CameraX ImageAnalysis with STRATEGY_KEEP_ONLY_LATEST. Analyse one frame at a time on a worker thread, so frames that arrive while the previous one is being read are dropped."),
        ))
        body.addView(step(5, "Thresholds",
            bullets(
                "score (default 0.5): minimum detection score. Higher finds fewer objects.",
                "iou (0.5): overlap threshold for duplicate boxes.",
                "minRecognitionScore (0.1): plates with a lower reading score are dropped.",
            ),
        ))
        body.addView(step(6, "Region",
            text("Recognize only part of the image. The four values are fractions (0 to 1) of the width and height. A vehicle is kept when it touches the region, and plates are read only from kept vehicles. Leave region out to read the whole image."),
            code("""
                val result = alpr.recognize(
                    bitmap,
                    region = AlprRegion(left = 0.2f, top = 0.4f, right = 0.8f, bottom = 1f),
                )
            """),
        ))
        body.addView(step(7, "Troubleshooting",
            bullets(
                "License error (AlprLicenseException): the license is missing, is for another package name, or has expired. The message says which.",
                "Missing models or native library: check that the AAR is in libs/ and that the app's ABIs are included.",
                "The app closes when the camera opens: the CAMERA permission must be granted.",
                "No plates found: lower score, or use a photo where the plate is larger.",
                "Sideways live picture: CameraX rotates the frames; check the target rotation of ImageAnalysis.",
                "Slow frames: use a smaller frame and turn off the options you do not need.",
                "The emulator's camera is a virtual scene; use a device for real vehicles.",
            ),
        ))

        root.addView(ScrollView(this).apply { addView(body) },
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f))
        setContentView(root)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun text(s: String, size: Float = 15f, secondary: Boolean = false): TextView = TextView(this).apply {
        text = s.trimIndent()
        setTextSize(TypedValue.COMPLEX_UNIT_SP, size)
        setTextColor(ContextCompat.getColor(this@QuickstartActivity,
            if (secondary) R.color.on_surface_variant else R.color.on_surface))
        setPadding(0, dp(4), 0, dp(4))
    }

    private fun code(s: String): HorizontalScrollView {
        val view = TextView(this).apply {
            text = s.trimIndent()
            typeface = Typeface.MONOSPACE
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f)
            setTextColor(ContextCompat.getColor(this@QuickstartActivity, R.color.on_surface))
            background = GradientDrawable().apply {
                cornerRadius = dp(10).toFloat()
                setColor(android.graphics.Color.WHITE)
            }
            setPadding(dp(12), dp(12), dp(12), dp(12))
        }
        return HorizontalScrollView(this).apply {
            isHorizontalScrollBarEnabled = false
            addView(view)
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                .apply { topMargin = dp(8) }
        }
    }

    private fun bullets(vararg items: String): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL
        items.forEach { item ->
            addView(TextView(this@QuickstartActivity).apply {
                text = "•  $item"
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                setTextColor(ContextCompat.getColor(this@QuickstartActivity, R.color.on_surface))
                setPadding(0, dp(3), 0, dp(3))
            })
        }
    }

    /** A numbered card with a title and its parts. */
    private fun step(number: Int, title: String, vararg parts: View): LinearLayout {
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(TextView(this@QuickstartActivity).apply {
                text = number.toString()
                setTextColor(android.graphics.Color.WHITE)
                gravity = Gravity.CENTER
                setTypeface(typeface, Typeface.BOLD)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(ContextCompat.getColor(this@QuickstartActivity, R.color.brand_primary))
                }
                layoutParams = LinearLayout.LayoutParams(dp(28), dp(28))
            })
            addView(TextView(this@QuickstartActivity).apply {
                text = title
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
                setTypeface(typeface, Typeface.BOLD)
                setTextColor(ContextCompat.getColor(this@QuickstartActivity, R.color.on_surface))
                layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT).apply { marginStart = dp(10) }
            })
        }
        return LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = GradientDrawable().apply {
                cornerRadius = dp(16).toFloat()
                setColor(ContextCompat.getColor(this@QuickstartActivity, R.color.surface_variant))
            }
            setPadding(dp(16), dp(14), dp(16), dp(14))
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT).apply { bottomMargin = dp(16) }
            addView(header)
            parts.forEach { addView(it) }
        }
    }
}
