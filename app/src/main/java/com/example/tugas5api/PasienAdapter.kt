package com.example.tugas5api

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.tugas5api.network.Pasien

class PasienAdapter(private var listPasien: List<Pasien>) : RecyclerView.Adapter<PasienAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvNama: TextView = view.findViewById(R.id.tv_nama_pasien)
        val tvDetail: TextView = view.findViewById(R.id.tv_detail_pasien)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_pasien, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val pasien = listPasien[position]

        // Memasukkan nama
        holder.tvNama.text = pasien.nama

        // Menggabungkan sisa data (Gender, Tgl Lahir, No Telp, Alamat) jadi satu teks rapi
        val gender = if (pasien.jenis_kelamin == "L") "Laki-laki" else if (pasien.jenis_kelamin == "P") "Perempuan" else "-"
        val tglLahir = pasien.tanggal_lahir ?: "-"
        val noTelp = pasien.no_telepon ?: "-"
        val alamat = pasien.alamat ?: "-"

        val detailTeks = "$gender | $tglLahir\n📞 $noTelp\n🏠 $alamat"
        holder.tvDetail.text = detailTeks
    }

    override fun getItemCount(): Int = listPasien.size

    fun updateData(newList: List<Pasien>) {
        listPasien = newList
        notifyDataSetChanged()
    }
}