package dev.adityacprtm.voco.data.remote

import dev.adityacprtm.voco.data.remote.dto.MyQuranCitySearchResponse
import dev.adityacprtm.voco.data.remote.dto.MyQuranMonthlyResponse
import retrofit2.http.GET
import retrofit2.http.Path

interface MyQuranApiService {

    @GET("v2/sholat/kota/cari/{keyword}")
    suspend fun searchCities(
        @Path("keyword") keyword: String
    ): MyQuranCitySearchResponse

    @GET("v2/sholat/jadwal/{cityId}/{year}/{month}")
    suspend fun getMonthlySchedule(
        @Path("cityId") cityId: String,
        @Path("year") year: Int,
        @Path("month") month: String
    ): MyQuranMonthlyResponse

    companion object {
        const val BASE_URL = "https://api.myquran.com/"
    }
}
