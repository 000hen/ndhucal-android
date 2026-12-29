package one.muisnowdevs.apps.ndhucalendar.source

import android.util.AtomicFile
import androidx.core.net.toUri
import androidx.core.util.readText
import androidx.core.util.writeText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import uniffi.ndhucal.NdhuCalException
import uniffi.ndhucal.calendarUrl
import uniffi.ndhucal.parseCalendar
import java.io.File
import java.io.IOException
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

data class CachedCalendar(val events: List<TranslatedEvent>, val age: Duration)

/** The school's calendar in both of its languages, keeping the last good copy in [cacheDir]. */
class CalendarClient(
    cacheDir: File,
    private val client: OkHttpClient = OkHttpClient()
) {
    private val chineseCache = AtomicFile(cacheDir.resolve("calendar-chi.html"))
    private val englishCache = AtomicFile(cacheDir.resolve("calendar-eng.html"))

    private suspend fun fetch(language: String): String {
        val url = calendarUrl().toUri().buildUpon()
            .appendQueryParameter("Lang", language)
            .build()
            .toString()
        val request = Request.Builder()
            .url(url)
            .build()

        return withContext(Dispatchers.IO) {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) throw IOException("HTTP ${response.code} from $url")
                response.body.string()
            }
        }
    }

    suspend fun fetchLatest(): List<TranslatedEvent> = coroutineScope {
        val englishFetch = async { fetch("ENG") }
        val chinesePage = fetch("CHI")
        val englishPage = englishFetch.await()
        val events = parse(chinesePage, englishPage)

        withContext(Dispatchers.IO) {
            chineseCache.writeText(chinesePage)
            englishCache.writeText(englishPage)
        }
        events
    }

    /** The calendar as last fetched, or null if there is no copy that can still be read. */
    suspend fun cached(): CachedCalendar? = withContext(Dispatchers.IO) {
        try {
            val events = parse(chineseCache.readText(), englishCache.readText())
            val age = System.currentTimeMillis() - chineseCache.baseFile.lastModified()
            CachedCalendar(events, age.milliseconds)
        } catch (_: IOException) {
            null
        } catch (_: NdhuCalException) {
            null
        }
    }
}

private fun parse(chinesePage: String, englishPage: String): List<TranslatedEvent> {
    val chinese = parseCalendar(chinesePage)
    // One untranslated title makes the whole page unreadable; the calendar works without it.
    val english = try {
        parseCalendar(englishPage)
    } catch (_: NdhuCalException) {
        emptyList()
    }
    return translate(chinese, english)
}
