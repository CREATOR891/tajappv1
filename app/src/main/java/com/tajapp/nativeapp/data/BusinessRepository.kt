package com.tajapp.nativeapp.data

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class BusinessProfileDto(
    val id: String,
    @SerialName("owner_id") val ownerId: String,
    @SerialName("business_name") val businessName: String,
    @SerialName("business_type") val businessType: String,
    @SerialName("city_id") val cityId: String,
    val address: String,
    val phone: String,
    val description: String? = null,
    @SerialName("logo_path") val logoPath: String? = null,
    val status: String
)

@Serializable
data class BusinessProfileDraft(
    @SerialName("owner_id") val ownerId: String,
    @SerialName("business_name") val businessName: String,
    @SerialName("business_type") val businessType: String,
    @SerialName("city_id") val cityId: String,
    val address: String,
    val phone: String,
    val description: String? = null,
    @SerialName("logo_path") val logoPath: String? = null,
    val status: String = "pending"
)

class BusinessRepository(
    private val supabase: io.github.jan.supabase.SupabaseClient = SupabaseProvider.client
) {
    suspend fun getApprovedBusinesses(cityId: String): List<BusinessProfileDto> =
        supabase.postgrest.from("business_profiles").select {
            filter {
                eq("city_id", cityId)
                eq("status", "approved")
            }
        }.decodeList<BusinessProfileDto>()

    suspend fun submitBusiness(draft: BusinessProfileDraft) {
        require(draft.businessName.isNotBlank()) { "Укажите название бизнеса." }
        require(draft.address.isNotBlank()) { "Укажите адрес." }
        require(draft.phone.isNotBlank()) { "Укажите контактный телефон." }
        supabase.postgrest.from("business_profiles").insert(draft)
    }
}
