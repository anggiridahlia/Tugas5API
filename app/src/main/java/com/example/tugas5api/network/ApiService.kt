package com.example.tugas5api.network

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface ApiService {
    // Jalur 1: Login (Kirim email & password)
    @POST("login")
    suspend fun loginUser(@Body request: LoginRequest): Response<LoginResponse>

    // Jalur 2: Ambil Data Pasien (Wajib nunjukin Karcis / Token)
    @GET("pasien")
    suspend fun getDataPasien(
        @Header("Authorization") token: String
    ): Response<PasienResponse>
}