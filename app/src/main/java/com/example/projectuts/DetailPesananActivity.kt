package com.example.projectuts

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailPesananActivity : AppCompatActivity() {
    private lateinit var tvNoTiket: TextView
    private lateinit var tvNamaPenumpang: TextView
    private lateinit var tvTujuan: TextView
    private lateinit var tvTanggal: TextView
    private lateinit var tvJam: TextView
    private lateinit var tvHarga: TextView
    private lateinit var btnEdit: TextView
    private lateinit var btnHapus: TextView
    private lateinit var btnCetak: TextView
    
    private var currentTicket: Ticket? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detail_pesanan)

        supportActionBar?.hide()

        initViews()
        setupButtons()
        setupBottomNavigation()
        
        // Load ticket data from intent
        val ticketId = intent.getStringExtra("ticketId")
        if (!ticketId.isNullOrEmpty()) {
            loadTicket(ticketId)
        } else {
            Toast.makeText(this, "Data tiket tidak ditemukan", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun initViews() {
        tvNoTiket = findViewById(R.id.tvNoTiket)
        tvNamaPenumpang = findViewById(R.id.tvNamaPenumpang)
        tvTujuan = findViewById(R.id.tvTujuan)
        tvTanggal = findViewById(R.id.tvTanggal)
        tvJam = findViewById(R.id.tvJam)
        tvHarga = findViewById(R.id.tvHarga)
        btnEdit = findViewById(R.id.btnEdit)
        btnHapus = findViewById(R.id.btnHapus)
        btnCetak = findViewById(R.id.btnCetak)
    }

    private fun setupButtons() {
        btnEdit.setOnClickListener { editTicket() }
        btnHapus.setOnClickListener { deleteTicket() }
        btnCetak.setOnClickListener { printTicket() }
    }

    private fun setupBottomNavigation() {
        val navDashboard = findViewById<LinearLayout>(R.id.btnNavDashboard)
        val navDetailPesanan = findViewById<LinearLayout>(R.id.btnNavDetailPesanan)

        // Highlight active page (Detail Pesanan)
        highlightActiveNav(navDetailPesanan)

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

    private fun highlightActiveNav(view: View) {
        // Reset semua icon
        findViewById<android.widget.ImageView>(R.id.iconNavDashboard).isSelected = false
        findViewById<android.widget.ImageView>(R.id.iconNavDetailPesanan).isSelected = false
        
        // Set active icon
        when (view.id) {
            R.id.btnNavDashboard -> findViewById<android.widget.ImageView>(R.id.iconNavDashboard).isSelected = true
            R.id.btnNavDetailPesanan -> findViewById<android.widget.ImageView>(R.id.iconNavDetailPesanan).isSelected = true
        }
        
        view.alpha = 1.0f
        view.scaleX = 1.1f
        view.scaleY = 1.1f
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

    private fun loadTicket(ticketId: String) {
        lifecycleScope.launch {
            try {
                val ticket = withContext(Dispatchers.IO) {
                    RetrofitClient.api.getTicket(ticketId)
                }
                currentTicket = ticket
                displayTicket(ticket)
            } catch (e: Exception) {
                Log.e("DetailPesanan", "Error loading ticket: ${e.message}", e)
                Toast.makeText(this@DetailPesananActivity, "Gagal memuat data tiket", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    private fun displayTicket(ticket: Ticket) {
        currentTicket = ticket
        tvNoTiket.text = ticket.id
        tvNamaPenumpang.text = ticket.namaPenumpang
        tvTujuan.text = ticket.tujuan
        tvTanggal.text = ticket.tanggal
        tvJam.text = ticket.jam
        tvHarga.text = "Rp ${ticket.harga}"
    }

    private fun editTicket() {
        val ticket = currentTicket
        if (ticket == null) {
            Toast.makeText(this, "Data tiket tidak tersedia", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(this, EditTicketActivity::class.java).apply {
            putExtra("ticketId", ticket.id)
            putExtra("editMode", true) // Flag untuk mode edit dari detail
        }
        startActivity(intent)
    }

    private fun deleteTicket() {
        val ticket = currentTicket
        if (ticket == null) {
            Toast.makeText(this, "Data tiket tidak tersedia", Toast.LENGTH_SHORT).show()
            return
        }

        AlertDialog.Builder(this)
            .setTitle("Hapus Pesanan")
            .setMessage("Apakah Anda yakin ingin menghapus pesanan tiket ini?\n\nNo. Tiket: ${ticket.id}\nNama: ${ticket.namaPenumpang}")
            .setPositiveButton("Ya, Hapus") { _, _ ->
                lifecycleScope.launch {
                    try {
                        withContext(Dispatchers.IO) {
                            RetrofitClient.api.deleteTicket(ticket.id)
                        }
                        Toast.makeText(this@DetailPesananActivity, "Pesanan berhasil dihapus", Toast.LENGTH_SHORT).show()
                        // Kembali ke dashboard setelah hapus
                        startActivity(Intent(this@DetailPesananActivity, DashboardActivity::class.java))
                        finish()
                    } catch (e: Exception) {
                        Log.e("DetailPesanan", "Error deleting ticket: ${e.message}", e)
                        Toast.makeText(this@DetailPesananActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun printTicket() {
        val ticket = currentTicket
        if (ticket == null) {
            Toast.makeText(this, "Data tiket tidak tersedia", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(this, PrintTicketActivity::class.java).apply {
            putExtra("ticketId", ticket.id)
        }
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        // Reload ticket data jika kembali dari edit
        currentTicket?.id?.let { loadTicket(it) }
    }
}

