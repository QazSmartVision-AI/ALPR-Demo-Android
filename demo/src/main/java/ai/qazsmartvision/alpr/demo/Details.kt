package ai.qazsmartvision.alpr.demo

import android.content.Context
import ai.qazsmartvision.alprsdk.Classification
import ai.qazsmartvision.alprsdk.Plate
import ai.qazsmartvision.alprsdk.Vehicle

/** Turns the SDK's values into the text the demo shows. */
internal object Details {
    fun pct(score: Float): String = "%.0f%%".format(score * 100)

    /** The attributes that were read (make/model · color · body style), or "Vehicle" when none was requested. */
    fun vehicleTitle(c: Context, v: Vehicle): String {
        val parts = listOfNotNull(v.makeModel?.label, v.color?.label, v.bodyStyle?.label)
        return if (parts.isEmpty()) c.getString(R.string.vehicle_generic) else parts.joinToString(" · ")
    }

    /** Full detail for one vehicle: detection score and each requested attribute with its score. */
    fun vehicle(c: Context, v: Vehicle): String = buildString {
        appendLine(c.getString(R.string.detail_vehicle, pct(v.score)))
        v.makeModel?.let {
            appendLine("  " + c.getString(R.string.detail_make_model, it.label, pct(it.score)))
        }
        v.color?.let {
            appendLine("  " + c.getString(R.string.detail_color, it.label, pct(it.score)))
        }
        v.bodyStyle?.let {
            appendLine("  " + c.getString(R.string.detail_body, it.label, pct(it.score)))
        }
    }.trimEnd()

    /** Full detail for one plate: detection, country and region, and reading confidence. */
    fun plate(c: Context, p: Plate): String = buildString {
        appendLine(c.getString(R.string.detail_plate, p.text.ifEmpty { c.getString(R.string.detail_unknown) }))
        appendLine("  " + c.getString(R.string.detail_detection, pct(p.score)))
        p.country?.let { appendLine("  " + c.getString(R.string.detail_country, it, p.origin?.let { o -> pct(o.score) } ?: "-")) }
        p.region?.let { appendLine("  " + c.getString(R.string.detail_region, it)) }
        val mean = p.meanCharScore?.let { pct(it) } ?: "-"
        val lowest = p.minCharScore?.let { pct(it) } ?: "-"
        appendLine("  " + c.getString(R.string.detail_reading, pct(p.recognitionScore.toFloat()), mean, lowest))
        if (p.needsReview) appendLine("  " + c.getString(R.string.detail_review))
    }.trimEnd()

    /** One-line plate summary for the live status: text · country (when known) · reading. */
    fun plateLine(c: Context, p: Plate): String {
        val country = p.country?.let { " · $it" } ?: ""
        return p.text + country + " · " + c.getString(R.string.live_reading, pct(p.recognitionScore.toFloat()))
    }

}
