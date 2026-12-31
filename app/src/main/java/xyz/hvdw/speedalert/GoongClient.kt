package xyz.hvdw.speedalert

import android.content.Context
import android.location.Location
import android.net.Uri
import android.os.SystemClock
import org.json.JSONObject
import java.net.URL
import javax.net.ssl.HttpsURLConnection

internal fun parseGoong(body: String, directed: Boolean, lat: Double, lon: Double): Int? {
    val json = try { JSONObject(body) } catch (_: Exception) { return null }
    if (json.has("error")) return null
    val speed = json.optDouble("max_speed")
    if (speed !in 1.0..120.0 || speed != speed.toInt().toDouble()) return null
    if (!directed && json.optDouble("re_speed") != speed) return null
    // Check the matched point directly, avoiding ambiguous distance units.
    if (json.has("latitude") || json.has("longitude")) {
        val dy = (json.optDouble("latitude") - lat) * 111320
        val dx = (json.optDouble("longitude") - lon) * 111320 * kotlin.math.cos(Math.toRadians(lat))
        if (!dx.isFinite() || !dy.isFinite() || dx*dx + dy*dy > 50*50) return null
    }
    return speed.toInt()
}

internal class GoongClient(private val context: Context) {
    private var revision = -1L
    private var retryAt = 0L

    @Synchronized fun lookup(loc: Location): Int? {
        if (!GoongSecret.enabled(context)) return null
        if (revision != GoongSecret.revision) {
            revision = GoongSecret.revision
            retryAt = 0L
        }
        if (SystemClock.elapsedRealtime() < retryAt) return null
        val token = GoongSecret.read(context) ?: return null
        val directed = loc.hasBearing() && loc.speed >= 2f
        return try {
            val url = Uri.parse("https://speedlimit.goong.io/api/v1/speedlimit").buildUpon()
                .appendQueryParameter("lat", loc.latitude.toString())
                .appendQueryParameter("lon", loc.longitude.toString())
            if (directed) url.appendQueryParameter("bearing", loc.bearing.toString())
            val conn = URL(url.appendQueryParameter("api_key", token).build().toString())
                .openConnection() as HttpsURLConnection
            try {
                conn.instanceFollowRedirects = false
                conn.useCaches = false
                conn.connectTimeout = 800
                conn.readTimeout = 900
                if (!GoongSecret.enabled(context) || revision != GoongSecret.revision) return null
                when (conn.responseCode) {
                    200 -> parseGoong(conn.inputStream.bufferedReader().use { it.readText() },
                        directed, loc.latitude, loc.longitude)
                    401, 402, 403, 429 -> backoff(300_000)
                    else -> backoff(30_000)
                }
            } finally {
                conn.disconnect()
            }
        } catch (_: Exception) {
            // Network exceptions can contain the full URL, including the key.
            backoff(30_000)
        }
    }

    private fun backoff(ms: Long): Int? {
        retryAt = SystemClock.elapsedRealtime() + ms
        return null
    }
}
