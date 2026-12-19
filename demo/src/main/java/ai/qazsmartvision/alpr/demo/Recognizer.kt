package ai.qazsmartvision.alpr.demo

import android.content.Context
import ai.qazsmartvision.alprsdk.Alpr

/**
 * One shared engine: loading the models takes a moment, so both screens reuse it. The SDK checks the license
 * when the engine is created; a failed check leaves no engine, so the next call checks again.
 */
internal object Recognizer {
    private var alpr: Alpr? = null

    @Synchronized
    fun get(context: Context): Alpr =
        alpr ?: Alpr.create(context.applicationContext, Licenses.forApp(context)).also { alpr = it }

    /** Creates the engine (which checks the license) and reports the result. */
    fun checkLicense(context: Context): LicenseState {
        if (Licenses.forApp(context).isEmpty()) return LicenseState.Missing
        return try {
            get(context)
            LicenseState.Active
        } catch (e: ai.qazsmartvision.alprsdk.AlprLicenseException) {
            LicenseState.Failed(e.message ?: "")
        } catch (e: Exception) {
            LicenseState.Failed(e.message ?: e.toString())
        }
    }
}
