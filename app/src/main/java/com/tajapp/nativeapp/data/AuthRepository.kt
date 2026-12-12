package com.tajapp.nativeapp.data

import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * Authentication boundary for the Android UI.
 * Phone is profile data only; it is not used for SMS authentication.
 */
class AuthRepository(
    private val supabase: io.github.jan.supabase.SupabaseClient = SupabaseProvider.client
) {
    suspend fun signIn(email: String, password: String) {
        require(email.isNotBlank()) { "Введите электронную почту." }
        require(password.isNotBlank()) { "Введите пароль." }

        supabase.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }
    }

    suspend fun signUp(
        email: String,
        password: String,
        fullName: String,
        phoneNumber: String
    ) {
        require(email.isNotBlank()) { "Введите электронную почту." }
        require(password.length >= 8) { "Пароль должен содержать не менее 8 символов." }
        require(fullName.isNotBlank()) { "Введите имя." }
        require(phoneNumber.isNotBlank()) { "Введите номер телефона." }

        supabase.auth.signUpWith(Email) {
            this.email = email.trim()
            this.password = password
            data = buildJsonObject {
                put("full_name", fullName.trim())
                put("phone_number", phoneNumber.trim())
            }
        }
    }

    suspend fun signOut() {
        supabase.auth.signOut()
    }
}
