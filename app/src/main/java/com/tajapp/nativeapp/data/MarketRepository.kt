package com.tajapp.nativeapp.data

import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class MarketListingDto(
    val id: String,
    @SerialName("seller_id") val sellerId: String,
    @SerialName("city_id") val cityId: String,
    val category: String,
    val title: String,
    val description: String,
    val price: Double,
    val currency: String,
    val phone: String,
    @SerialName("image_paths") val imagePaths: List<String>,
    val status: String,
    @SerialName("created_at") val createdAt: String
)

@Serializable
data class MarketListingDraft(
    @SerialName("seller_id") val sellerId: String,
    @SerialName("city_id") val cityId: String,
    val category: String,
    val title: String,
    val description: String,
    val price: Double,
    val currency: String = "TJS",
    val phone: String,
    @SerialName("image_paths") val imagePaths: List<String>,
    val status: String = "pending"
)

class MarketRepository(
    private val supabase: io.github.jan.supabase.SupabaseClient = SupabaseProvider.client
) {
    suspend fun getApprovedListings(cityId: String): List<MarketListingDto> =
        supabase.postgrest.from("market_listings").select {
            filter {
                eq("city_id", cityId)
                eq("status", "approved")
            }
        }.decodeList<MarketListingDto>()

    suspend fun submitListing(draft: MarketListingDraft) {
        require(draft.title.isNotBlank()) { "Укажите название объявления." }
        require(draft.description.isNotBlank()) { "Добавьте описание." }
        require(draft.price >= 0.0) { "Цена не может быть отрицательной." }
        require(draft.phone.isNotBlank()) { "Укажите контактный телефон." }
        require(draft.imagePaths.isNotEmpty()) { "Добавьте хотя бы одну фотографию." }
        supabase.postgrest.from("market_listings").insert(draft)
    }
}
