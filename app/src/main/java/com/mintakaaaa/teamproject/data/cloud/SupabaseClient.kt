package com.mintakaaaa.teamproject.data.cloud

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp

object SupabaseClient {

    private var httpClient = HttpClient(OkHttp)

    val supabase = createSupabaseClient(
        supabaseUrl = "https://hotjekcwuyeoojfcgtbp.supabase.co",
        supabaseKey = "sb_secret_l5R6S0K93lJAcBjQCzy4xA__tWGPzzq"
    ) {

        install(Auth.Companion)
        install(Postgrest.Companion)
        install(Storage.Companion)
    }
}