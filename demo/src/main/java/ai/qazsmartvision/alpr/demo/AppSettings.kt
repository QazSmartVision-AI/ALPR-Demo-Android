package ai.qazsmartvision.alpr.demo

import ai.qazsmartvision.alprsdk.AlprOptions
import ai.qazsmartvision.alprsdk.AlprThresholds
import ai.qazsmartvision.alprsdk.PlateScope
import android.content.Context
import android.content.SharedPreferences

/**
 * The demo's settings, as on iOS: which details to read, and the recognition thresholds. Every screen reads
 * the same values. Each change bumps [revision], so the gallery knows to read its photo again.
 */
internal object AppSettings {
    const val COLOR = "color"
    const val MAKE_MODEL = "makeModel"
    const val BODY_STYLE = "bodyStyle"
    const val COUNTRY = "country"
    const val PLATE_SCOPE = "plateScope"
    const val SCORE = "score"
    const val MIN_RECOGNITION = "minRecognitionScore"

    const val SCOPE_ANY = "any"
    const val SCOPE_IN_VEHICLE = "inVehicle"
    const val DEFAULT_SCORE = 0.5f
    const val DEFAULT_MIN_RECOGNITION = 0.1f

    private const val PREFS = "alpr_settings"
    private const val REVISION = "revision"

    private fun prefs(c: Context): SharedPreferences = c.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Defaults: detection and plate reading only. Colour, make/model, body style and country are off. */
    fun options(c: Context): AlprOptions {
        val p = prefs(c)
        return AlprOptions(
            color = p.getBoolean(COLOR, false),
            makeModel = p.getBoolean(MAKE_MODEL, false),
            bodyStyle = p.getBoolean(BODY_STYLE, false),
            country = p.getBoolean(COUNTRY, false),
            plateScope = if (p.getString(PLATE_SCOPE, SCOPE_ANY) == SCOPE_IN_VEHICLE) PlateScope.IN_VEHICLE else PlateScope.ANY,
        )
    }

    fun score(c: Context): Float = prefs(c).getFloat(SCORE, DEFAULT_SCORE)

    /** The thresholds the user set on the settings screen. */
    fun thresholds(c: Context): AlprThresholds = AlprThresholds(
        score = score(c),
        minRecognitionScore = minRecognitionScore(c).toDouble(),
    )

    fun minRecognitionScore(c: Context): Double = prefs(c).getFloat(MIN_RECOGNITION, DEFAULT_MIN_RECOGNITION).toDouble()

    fun revision(c: Context): Int = prefs(c).getInt(REVISION, 0)

    /** Saves one or more values and counts the change. */
    fun edit(c: Context, change: SharedPreferences.Editor.() -> Unit) {
        val next = revision(c) + 1
        prefs(c).edit().apply(change).putInt(REVISION, next).apply()
    }

    /** Removes every setting, so the defaults apply again. */
    fun reset(c: Context) {
        val next = revision(c) + 1
        prefs(c).edit().clear().putInt(REVISION, next).apply()
    }
}
