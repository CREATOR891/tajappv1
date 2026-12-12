package com.tajapp.nativeapp.data

import com.tajapp.nativeapp.BuildConfig
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

/**
 * One application-wide Supabase client.
 *
 * Only the publishable key belongs in the Android client. Never place a
 * service_role or secret key in the APK.
 */
object SupabaseProvider {
    val client by lazy {
        check(BuildConfig.SUPABASE_CONFIGURED) {
            "Supabase publishable key is not configured. Add SUPABASE_PUBLISHABLE_KEY to local.properties or CI secrets."
        }
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_PUBLISHABLE_KEY
        ) {
            install(Auth)
            install(Postgrest)
            install(Storage)
            install(Realtime)
        }
    }
}
