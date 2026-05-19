package com.example.gunabagi_app.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// 1. Modul semua (Autentikasi & Profil)
@Serializable
data class User(
    @SerialName("id") val id: String, // Menggunakan UUID dari Supabase Auth
    @SerialName("role") val role: String, // Nilai: "donatur" atau "panti"
    @SerialName("name") val name: String,
    @SerialName("email") val email: String,
    @SerialName("phone_number") val phoneNumber: String? = null // Boleh null/kosong
)

// 2. Modul Haidar (Katalog Barang)
@Serializable
data class Item(
    @SerialName("id") val id: Int = 0, // Auto increment di database
    @SerialName("donatur_id") val donaturId: String, // Relasi ke User.id
    @SerialName("title") val title: String,
    @SerialName("description") val description: String,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

// 3. Modul Ferry (Kebutuhan Panti)
@Serializable
data class Request(
    @SerialName("id") val id: Int = 0,
    @SerialName("panti_id") val pantiId: String, // Relasi ke User.id
    @SerialName("item_name") val itemName: String,
    @SerialName("quantity") val quantity: Int,
    @SerialName("urgency_level") val urgencyLevel: String, // "Tinggi", "Sedang", "Rendah"
    @SerialName("created_at") val createdAt: String? = null
)

// 4. Modul Fajar (Direktori Panti Asuhan)
@Serializable
data class OrphanageProfile(
    @SerialName("id") val id: Int = 0,
    @SerialName("panti_id") val pantiId: String, // Relasi ke User.id
    @SerialName("description") val description: String,
    @SerialName("headcount") val headcount: Int,
    @SerialName("address_detail") val addressDetail: String
)

// 5. Modul Rayhan (Papan Testimoni)
@Serializable
data class Testimonial(
    @SerialName("id") val id: Int = 0,
    @SerialName("user_id") val userId: String, // Relasi ke User.id
    @SerialName("title") val title: String,
    @SerialName("content") val content: String,
    @SerialName("created_at") val createdAt: String? = null
)

// 6. Artikel Pusat Informasi (Husein)
@Serializable
data class Article(
    @SerialName("id") val id: Int = 0,
    @SerialName("user_id") val userId: String,
    @SerialName("title") val title: String,
    @SerialName("content") val content: String,
    @SerialName("author_name") val authorName: String = "",
    @SerialName("created_at") val createdAt: String? = null
)

// 7. Permintaan Barang (Panti → Donatur)
@Serializable
data class ItemRequest(
    @SerialName("id") val id: Int = 0,
    @SerialName("item_id") val itemId: Int,
    @SerialName("item_title") val itemTitle: String = "",
    @SerialName("donatur_id") val donaturId: String,
    @SerialName("panti_id") val pantiId: String,
    @SerialName("panti_name") val pantiName: String = "",
    @SerialName("status") val status: String = "menunggu", // menunggu / diterima / ditolak
    @SerialName("created_at") val createdAt: String? = null
)