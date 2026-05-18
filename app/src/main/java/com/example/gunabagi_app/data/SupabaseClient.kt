package com.example.gunabagi_app.data

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseClient {
    // Ganti dengan URL dan Anon Key dari Project Settings Supabase kalian
    private const val SUPABASE_URL = "https://mghucbgrmvohjoifzrfu.supabase.co/rest/v1/"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im1naHVjYmdybXZvaGpvaWZ6cmZ1Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzkxMDY4OTMsImV4cCI6MjA5NDY4Mjg5M30.3XJ0NMhKhpNxpLXYr7cpuH708fMoBQBq3IC9I2Bc28Y"

    // Inisialisasi client utama
    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        // Menginstal modul yang akan dipakai: Auth, Database, Storage
        install(Auth)
        install(Postgrest)
        install(Storage)
    }
}