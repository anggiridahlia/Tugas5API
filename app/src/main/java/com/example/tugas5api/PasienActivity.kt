package com.example.tugas5api

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.tugas5api.network.ApiConfig
import com.example.tugas5api.network.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PasienActivity : AppCompatActivity() {

    private lateinit var rvPasien: RecyclerView
    private lateinit var progressBar: ProgressBar
    private lateinit var tvErrorMessage: TextView
    private lateinit var tvGreeting: TextView
    private lateinit var btnLogout: ImageView

    private lateinit var adapter: PasienAdapter
    private lateinit var sessionManager: SessionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pasien)

        sessionManager = SessionManager(this)

        rvPasien = findViewById(R.id.rv_pasien)
        progressBar = findViewById(R.id.progress_bar_pasien)
        tvErrorMessage = findViewById(R.id.tv_error_message)
        tvGreeting = findViewById(R.id.tv_greeting)
        btnLogout = findViewById(R.id.btn_logout)

        // Tampilkan Nama User yang Login
        val userName = sessionManager.getUserName()
        tvGreeting.text = "Halo, $userName"

        // Siapkan RecyclerView
        rvPasien.layoutManager = LinearLayoutManager(this)
        adapter = PasienAdapter(emptyList())
        rvPasien.adapter = adapter

        // Tombol Logout
        btnLogout.setOnClickListener {
            sessionManager.clearSession()
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }

        // Mulai ambil data dari API
        fetchDataPasien()
    }

    private fun fetchDataPasien() {
        val token = sessionManager.getAuthToken()

        // Kalau tiba-tiba token hilang, suruh login lagi
        if (token == null) {
            Toast.makeText(this, "Sesi habis, silakan login kembali", Toast.LENGTH_SHORT).show()
            sessionManager.clearSession()
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        progressBar.visibility = View.VISIBLE
        tvErrorMessage.visibility = View.GONE
        rvPasien.visibility = View.GONE

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // Tembak API dengan menyisipkan Header Authorization (Token)
                val response = ApiConfig.getApiService().getDataPasien(token)

                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.success == true) {
                        val listPasien = response.body()?.data ?: emptyList()

                        if (listPasien.isEmpty()) {
                            tvErrorMessage.text = "Data pasien kosong"
                            tvErrorMessage.visibility = View.VISIBLE
                        } else {
                            adapter.updateData(listPasien)
                            rvPasien.visibility = View.VISIBLE
                        }
                    } else {
                        tvErrorMessage.text = response.body()?.message ?: "Gagal memuat data dari server"
                        tvErrorMessage.visibility = View.VISIBLE
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    progressBar.visibility = View.GONE
                    tvErrorMessage.text = "Error koneksi internet: ${e.message}"
                    tvErrorMessage.visibility = View.VISIBLE
                }
            }
        }
    }
}