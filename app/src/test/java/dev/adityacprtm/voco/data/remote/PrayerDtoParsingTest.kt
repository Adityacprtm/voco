package dev.adityacprtm.voco.data.remote

import dev.adityacprtm.voco.data.remote.dto.AladhanCalendarResponse
import dev.adityacprtm.voco.data.remote.dto.MyQuranMonthlyResponse
import dev.adityacprtm.voco.data.repository.PrayerRepositoryImpl
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrayerDtoParsingTest {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        coerceInputValues = true
    }

    @Test
    fun `parses MyQuran v2 monthly payload with numeric id`() {
        val raw = """
            {
              "status": true,
              "data": {
                "id": 1632,
                "lokasi": "KOTA KEDIRI",
                "daerah": "JAWA TIMUR",
                "jadwal": [
                  {
                    "tanggal": "Senin, 01/06/2026",
                    "subuh": "04:22",
                    "dzuhur": "11:39",
                    "ashar": "14:59",
                    "maghrib": "17:28",
                    "isya": "18:41",
                    "date": "2026-06-01"
                  }
                ]
              }
            }
        """.trimIndent()

        val parsed = json.decodeFromString<MyQuranMonthlyResponse>(raw)
        assertTrue(parsed.status)
        assertEquals("1632", parsed.data?.id?.content)
        assertEquals("KOTA KEDIRI", parsed.data?.lokasi)
        assertEquals("04:22", parsed.data?.jadwal?.first()?.subuh)
    }

    @Test
    fun `parses Aladhan v1 calendar payload and strips timezone suffix`() {
        val raw = """
            {
              "code": 200,
              "status": "OK",
              "data": [
                {
                  "timings": {
                    "Fajr": "04:38 (WIB)",
                    "Dhuhr": "11:55 (WIB)",
                    "Asr": "15:16 (WIB)",
                    "Maghrib": "17:48 (WIB)",
                    "Isha": "19:02 (WIB)"
                  },
                  "date": {
                    "gregorian": { "date": "01-06-2026" }
                  }
                }
              ]
            }
        """.trimIndent()

        val parsed = json.decodeFromString<AladhanCalendarResponse>(raw)
        assertEquals(200, parsed.code)
        val timings = parsed.data.first().timings
        assertEquals("04:38", PrayerRepositoryImpl.normalizeHhMm(timings.fajr))
        assertEquals("19:02", PrayerRepositoryImpl.normalizeHhMm(timings.isha))
    }
}
