package dev.adityacprtm.voco.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AladhanCalendarResponse(
    val code: Int = 0,
    val status: String = "",
    val data: List<AladhanDayDto> = emptyList()
)

@Serializable
data class AladhanDayDto(
    val timings: AladhanTimingsDto,
    val date: AladhanDateDto
)

@Serializable
data class AladhanTimingsDto(
    @SerialName("Fajr") val fajr: String,
    @SerialName("Dhuhr") val dhuhr: String,
    @SerialName("Asr") val asr: String,
    @SerialName("Maghrib") val maghrib: String,
    @SerialName("Isha") val isha: String
)

@Serializable
data class AladhanDateDto(
    val gregorian: AladhanGregorianDateDto
)

@Serializable
data class AladhanGregorianDateDto(
    val date: String // Format: DD-MM-YYYY
)
