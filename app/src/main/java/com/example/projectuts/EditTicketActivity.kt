package com.example.projectuts

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditTicketActivity : AppCompatActivity() {
    private lateinit var etNoTiket: EditText
    private lateinit var etNamaPenumpang: EditText
    private lateinit var etTujuan: EditText
    private lateinit var etTanggal: EditText
    private lateinit var etJam: EditText
    private lateinit var etHarga: EditText
    private lateinit var btnLoad: TextView
    private lateinit var btnSimpan: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_ticket)

        // Sembunyikan ActionBar untuk menghilangkan tulisan "ProjectUTS"
        supportActionBar?.hide()

        initViews()
        setupButtons()
        setupBottomNavigation()
        
        // Jika ada ticketId dari intent (dari DetailPesananActivity), langsung load
        val ticketId = intent.getStringExtra("ticketId")
        if (!ticketId.isNullOrEmpty()) {
            etNoTiket.setText(ticketId)
            etNoTiket.isEnabled = false
            etNoTiket.setTextColor(resources.getColor(android.R.color.darker_gray, theme))
            loadTicket()
        }
    }

    private fun initViews() {
        etNoTiket = findViewById(R.id.etNoTiket)
        etNamaPenumpang = findViewById(R.id.etNamaPenumpang)
        etTujuan = findViewById(R.id.etTujuan)
        etTanggal = findViewById(R.id.etTanggal)
        etJam = findViewById(R.id.etJam)
        etHarga = findViewById(R.id.etHarga)
        btnLoad = findViewById(R.id.btnLoad)
        btnSimpan = findViewById(R.id.btnSimpan)
    }

    private fun setupButtons() {
        btnLoad.setOnClickListener { loadTicket() }
        btnSimpan.setOnClickListener { editTicket() }
    }

    private fun setupBottomNavigation() {
        val navDashboard = findViewById<LinearLayout>(R.id.btnNavDashboard)
        val navDetailPesanan = findViewById<LinearLayout>(R.id.btnNavDetailPesanan)

        navDashboard.setOnClickListener {
            animateClick(navDashboard) {
                startActivity(Intent(this, DashboardActivity::class.java))
                finish()
            }
        }
        navDetailPesanan.setOnClickListener {
            animateClick(navDetailPesanan) {
                startActivity(Intent(this, ListPesananActivity::class.java))
                finish()
            }
        }
    }

    private fun animateClick(view: View, action: () -> Unit) {
        val scaleDownX = ObjectAnimator.ofFloat(view, "scaleX", 1.0f, 0.9f)
        val scaleDownY = ObjectAnimator.ofFloat(view, "scaleY", 1.0f, 0.9f)
        val scaleUpX = ObjectAnimator.ofFloat(view, "scaleX", 0.9f, 1.0f)
        val scaleUpY = ObjectAnimator.ofFloat(view, "scaleY", 0.9f, 1.0f)

        scaleDownX.duration = 100
        scaleDownY.duration = 100
        scaleUpX.duration = 100
        scaleUpY.duration = 100

        val scaleDown = AnimatorSet().apply {
            play(scaleDownX).with(scaleDownY)
        }

        val scaleUp = AnimatorSet().apply {
            play(scaleUpX).with(scaleUpY)
            interpolator = DecelerateInterpolator()
        }

        scaleDown.start()
        scaleDown.addListener(object : android.animation.AnimatorListenerAdapter() {
            override fun onAnimationEnd(animation: android.animation.Animator) {
                scaleUp.start()
                scaleUp.addListener(object : android.animation.AnimatorListenerAdapter() {
                    override fun onAnimationEnd(animation: android.animation.Animator) {
                        action()
                    }
                })
            }
        })
    }


    private fun loadTicket() {
        val noTiket = etNoTiket.text.toString().trim()
        if (noTiket.isEmpty()) {
            Toast.makeText(this, "Masukkan No. Tiket", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val ticket = withContext(Dispatchers.IO) {
                    RetrofitClient.api.getTicket(noTiket)
                }
                etNamaPenumpang.setText(ticket.namaPenumpang)
                etTujuan.setText(ticket.tujuan)
                etTanggal.setText(ticket.tanggal)
                etJam.setText(ticket.jam)
                etHarga.setText(ticket.harga)
                Toast.makeText(this@EditTicketActivity, "Data tiket dimuat", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@EditTicketActivity, "Tiket tidak ditemukan", Toast.LENGTH_SHORT).show()
                clearForm()
            }
        }
    }

    private fun editTicket() {
        val noTiket = etNoTiket.text.toString().trim()
        val namaPenumpang = etNamaPenumpang.text.toString().trim()
        val tujuan = etTujuan.text.toString().trim()
        val tanggal = etTanggal.text.toString().trim()
        val jam = etJam.text.toString().trim()
        val harga = etHarga.text.toString().trim()

        if (noTiket.isEmpty()) {
            Toast.makeText(this, "Masukkan No. Tiket", Toast.LENGTH_SHORT).show()
            return
        }

        if (namaPenumpang.isEmpty() || tujuan.isEmpty() || tanggal.isEmpty() || jam.isEmpty() || harga.isEmpty()) {
            Toast.makeText(this, "Semua field wajib diisi untuk edit", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) {
                    RetrofitClient.api.updateTicket(
                        noTiket,
                        CreateTicketRequest(noTiket, namaPenumpang, tujuan, tanggal, jam, harga)
                    )
                }
                Toast.makeText(this@EditTicketActivity, "Tiket berhasil diupdate", Toast.LENGTH_SHORT).show()
                
                // Jika edit dari DetailPesananActivity, kembali ke detail
                val editMode = intent.getBooleanExtra("editMode", false)
                if (editMode) {
                    val intent = Intent(this@EditTicketActivity, DetailPesananActivity::class.java).apply {
                        putExtra("ticketId", noTiket)
                    }
                    startActivity(intent)
                    finish()
                } else {
                    clearForm()
                }
            } catch (e: Exception) {
                Toast.makeText(this@EditTicketActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun clearForm() {
        etNamaPenumpang.text.clear()
        etTujuan.text.clear()
        etTanggal.text.clear()
        etJam.text.clear()
        etHarga.text.clear()
    }
}

