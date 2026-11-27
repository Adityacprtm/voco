package dev.adityacprtm.voco.data.remote

import dev.adityacprtm.voco.data.remote.dto.AladhanCalendarResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface AladhanApiService {

    @GET("v1/calendar/{year}/{month}")
    suspend fun getMonthlyCalendar(
        @Path("year") year: Int,
        @Path("month") month: Int,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int = 20
    ): AladhanCalendarResponse

    companion object {
        const val BASE_URL = "https://api.aladhan.com/"
    }
}
