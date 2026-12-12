package com.tajapp.nativeapp.data

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class TaxiDriverDto(
    @SerialName("user_id") val userId: String,
    @SerialName("full_name") val fullName: String,
    val phone: String,
    @SerialName("city_id") val cityId: String,
    @SerialName("dispatcher_type") val dispatcherType: String,
    @SerialName("dispatcher_name") val dispatcherName: String? = null,
    @SerialName("car_make") val carMake: String,
    @SerialName("car_model") val carModel: String,
    @SerialName("car_color") val carColor: String? = null,
    @SerialName("car_plate") val carPlate: String,
    @SerialName("car_photo_paths") val carPhotoPaths: List<String> = emptyList(),
    @SerialName("is_online") val isOnline: Boolean
)

class TaxiRepository(
    private val supabase: io.github.jan.supabase.SupabaseClient = SupabaseProvider.client
) {
    suspend fun getOnlineDrivers(cityId: String): List<TaxiDriverDto> =
        supabase.postgrest.from("taxi_drivers").select {
            filter {
                eq("city_id", cityId)
                eq("is_online", true)
                eq("moderation_status", "approved")
            }
        }.decodeList<TaxiDriverDto>()
}
