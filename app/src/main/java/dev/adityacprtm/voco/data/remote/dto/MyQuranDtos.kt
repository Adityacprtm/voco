package dev.adityacprtm.voco.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive

@Serializable
data class MyQuranCitySearchResponse(
    val status: Boolean = false,
    val data: List<MyQuranCityDto> = emptyList()
)

@Serializable
data class MyQuranCityDto(
    val id: JsonPrimitive,
    val lokasi: String
)

@Serializable
data class MyQuranMonthlyResponse(
    val status: Boolean = false,
    val data: MyQuranMonthlyDataDto? = null
)

@Serializable
data class MyQuranMonthlyDataDto(
    val id: JsonPrimitive,
    val lokasi: String,
    val daerah: String = "",
    val jadwal: List<MyQuranDailyScheduleDto> = emptyList()
)

@Serializable
data class MyQuranDailyScheduleDto(
    val tanggal: String = "",
    val imsak: String = "",
    val subuh: String,
    val terbit: String = "",
    val dhuha: String = "",
    val dzuhur: String,
    val ashar: String,
    val maghrib: String,
    val isya: String,
    @SerialName("date") val isoDate: String
)
