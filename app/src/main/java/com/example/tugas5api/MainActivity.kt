package com.example.tugas5api

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.tugas5api.network.ApiConfig
import com.example.tugas5api.network.LoginRequest
import com.example.tugas5api.network.SessionManager
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var etEmail: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnLogin: MaterialButton
    private lateinit var progressBar: ProgressBar
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        sessionManager = SessionManager(this)

        // CEK SESI: Kalau sudah punya token, langsung lempar ke halaman Pasien biar gak usah login lagi
        if (sessionManager.getAuthToken() != null) {
            moveToPasienActivity()
        }

        etEmail = findViewById(R.id.et_email)
        etPassword = findViewById(R.id.et_password)
        btnLogin = findViewById(R.id.btn_login)
        progressBar = findViewById(R.id.progress_bar)

        btnLogin.setOnClickListener {
            prosesLogin()
        }
    }

    private fun prosesLogin() {
        val email = etEmail.text.toString().trim()
        val password = etPassword.text.toString().trim()

        // 1. Validasi Input Kosong
        if (email.isEmpty()) {
            etEmail.error = "Email tidak boleh kosong"
            return
        }
        if (password.isEmpty()) {
            etPassword.error = "Password tidak boleh kosong"
            return
        }

        // 2. Tampilkan Loading, Matikan tombol biar gak diklik berkali-kali
        setLoading(true)

        // 3. Eksekusi API di Background Thread pakai Coroutines
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val request = LoginRequest(email, password)
                val response = ApiConfig.getApiService().loginUser(request)

                withContext(Dispatchers.Main) {
                    setLoading(false)

                    if (response.isSuccessful && response.body()?.success == true) {
                        // LOGIN BERHASIL: Ambil data dari response
                        val token = response.body()?.data?.token ?: ""
                        val name = response.body()?.data?.user?.name ?: "User"

                        // Simpan ke Brankas
                        sessionManager.saveSession(token, name)

                        Toast.makeText(this@MainActivity, "Login Berhasil!", Toast.LENGTH_SHORT).show()
                        moveToPasienActivity()
                    } else {
                        // LOGIN GAGAL: Email/Password salah
                        val errorMessage = response.body()?.message ?: "Login gagal. Periksa email dan password."
                        Toast.makeText(this@MainActivity, errorMessage, Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                // ERROR JARINGAN: Tidak ada internet atau server mati
                withContext(Dispatchers.Main) {
                    setLoading(false)
                    Toast.makeText(this@MainActivity, "Error Koneksi: ${e.message}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun setLoading(isLoading: Boolean) {
        if (isLoading) {
            progressBar.visibility = View.VISIBLE
            btnLogin.isEnabled = false
        } else {
            progressBar.visibility = View.GONE
            btnLogin.isEnabled = true
        }
    }

    private fun moveToPasienActivity() {
        val intent = Intent(this, PasienActivity::class.java)
        startActivity(intent)
        finish() // Hapus halaman login dari history biar kalau dipencet "Back" gak balik ke sini
    }
}