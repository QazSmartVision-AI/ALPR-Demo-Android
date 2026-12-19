package ai.qazsmartvision.alpr.demo

import android.content.Intent
import android.content.res.ColorStateList
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

/** Home: live camera, a photo from the gallery, the quickstart, and the license status. */
class MainActivity : AppCompatActivity() {
    /** The system photo picker: shows the device's photos, and returns the one chosen. */
    private val pickPhoto = registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            startActivity(Intent(this, GalleryActivity::class.java)
                .setData(uri)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        findViewById<View>(R.id.card_live).setOnClickListener {
            startActivity(Intent(this, LiveActivity::class.java))
        }
        findViewById<View>(R.id.card_gallery).setOnClickListener {
            pickPhoto.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        }
        findViewById<View>(R.id.card_quickstart).setOnClickListener {
            startActivity(Intent(this, QuickstartActivity::class.java))
        }
        findViewById<ImageButton>(R.id.button_settings).setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }
        checkLicense()
    }

    /** Checks the license in the background (creating the engine loads the models too). */
    private fun checkLicense() {
        showLicense(LicenseState.Checking)
        Thread {
            val state = Recognizer.checkLicense(applicationContext)
            runOnUiThread { showLicense(state) }
        }.start()
    }

    private fun showLicense(state: LicenseState) {
        val status = findViewById<TextView>(R.id.license_status)
        val (text, color) = when (state) {
            LicenseState.Checking -> getString(R.string.license_checking) to R.color.on_surface_variant
            LicenseState.Active -> getString(R.string.license_active) to R.color.live
            LicenseState.Missing -> getString(R.string.license_missing) to R.color.unknown
            is LicenseState.Failed -> getString(R.string.license_failed, state.message) to R.color.spoof
        }
        status.text = text
        status.setTextColor(ContextCompat.getColor(this, color))
    }
}
