package com.example.tugas5api.network

// --- DATA UNTUK LOGIN ---
data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val success: Boolean?,
    val message: String?,
    val data: LoginData?
)

data class LoginData(
    val token: String?,
    val user: UserData?
)

data class UserData(
    val name: String?,
    val email: String?
)

// --- DATA UNTUK PASIEN ---
data class PasienResponse(
    val success: Boolean?,
    val message: String?,
    val data: List<Pasien>?
)

data class Pasien(
    val id: Int,
    val nama: String,
    val tanggal_lahir: String?,
    val jenis_kelamin: String?,
    val alamat: String?,
    val no_telepon: String?
)