package ai.qazsmartvision.alpr.demo

import android.content.Context
import java.util.Properties

/** The license state shown on the home screen's License card. */
internal sealed class LicenseState {
    object Checking : LicenseState()
    object Active : LicenseState()
    object Missing : LicenseState()
    class Failed(val message: String) : LicenseState()
}

/** The license for this app: assets/licenses.properties, keyed by the package name (as Licenses.plist on iOS). */
internal object Licenses {
    fun forApp(context: Context): String = try {
        context.assets.open("licenses.properties").use { stream ->
            Properties().apply { load(stream) }.getProperty(context.packageName, "").trim()
        }
    } catch (e: java.io.IOException) {
        ""
    }
}
