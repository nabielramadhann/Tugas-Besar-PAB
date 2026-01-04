package com.example.projectuts

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.util.Log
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

class BookingTiketActivity : AppCompatActivity() {
    private lateinit var etNoTiket: EditText
    private lateinit var etNamaPenumpang: EditText
    private lateinit var etTujuan: EditText
    private lateinit var etTanggal: EditText
    private lateinit var etJam: EditText
    private lateinit var etHarga: EditText
    private lateinit var tvTujuan: TextView
    private lateinit var tvTanggal: TextView
    private lateinit var tvJam: TextView
    private lateinit var tvHarga: TextView
    private lateinit var btnSimpan: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_booking_tiket)

        // Sembunyikan ActionBar untuk menghilangkan tulisan "ProjectUTS"
        supportActionBar?.hide()

        initViews()
        setupButton()
        setupBottomNavigation()
        
        // Terima data rute dari Dashboard dan pre-fill semua field kecuali nama
        val rute = intent.getStringExtra("rute")
        val harga = intent.getStringExtra("harga")
        val tanggal = intent.getStringExtra("tanggal")
        val jam = intent.getStringExtra("jam")
        val id = intent.getStringExtra("id")
        
        if (!rute.isNullOrEmpty()) {
            // Generate no tiket otomatis
            val noTiket = "TKT-${id}-${System.currentTimeMillis()}"
            etNoTiket.setText(noTiket)
            etNoTiket.isEnabled = false
            etNoTiket.setTextColor(resources.getColor(android.R.color.darker_gray, theme))
            
            // Set data ke hidden EditText untuk keperluan save
            etTujuan.setText(rute)
            if (!harga.isNullOrEmpty()) {
                etHarga.setText(harga)
            }
            if (!tanggal.isNullOrEmpty()) {
                etTanggal.setText(tanggal)
            }
            if (!jam.isNullOrEmpty()) {
                etJam.setText(jam)
            }
            
            // Tampilkan data di TextView
            tvTujuan.text = rute
            if (!harga.isNullOrEmpty()) {
                tvHarga.text = "Rp $harga"
            }
            if (!tanggal.isNullOrEmpty()) {
                tvTanggal.text = tanggal
            }
            if (!jam.isNullOrEmpty()) {
                tvJam.text = jam
            }
        }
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


    private fun initViews() {
        etNoTiket = findViewById(R.id.etNoTiket)
        etNamaPenumpang = findViewById(R.id.etNamaPenumpang)
        etTujuan = findViewById(R.id.etTujuan)
        etTanggal = findViewById(R.id.etTanggal)
        etJam = findViewById(R.id.etJam)
        etHarga = findViewById(R.id.etHarga)
        tvTujuan = findViewById(R.id.tvTujuan)
        tvTanggal = findViewById(R.id.tvTanggal)
        tvJam = findViewById(R.id.tvJam)
        tvHarga = findViewById(R.id.tvHarga)
        btnSimpan = findViewById(R.id.btnSimpan)
    }

    private fun setupButton() {
        btnSimpan.setOnClickListener { saveTicket() }
    }

    private fun saveTicket() {
        val noTiket = etNoTiket.text.toString().trim()
        val namaPenumpang = etNamaPenumpang.text.toString().trim()
        val tujuan = etTujuan.text.toString().trim()
        val tanggal = etTanggal.text.toString().trim()
        val jam = etJam.text.toString().trim()
        val harga = etHarga.text.toString().trim()

        // Hanya validasi nama penumpang karena field lain sudah terisi otomatis
        if (namaPenumpang.isEmpty()) {
            Toast.makeText(this, "Nama penumpang wajib diisi", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                // Log URL yang digunakan untuk debug
                Log.d("BookingTiket", "Base URL: ${BuildConfig.BASE_URL}")
                Log.d("BookingTiket", "Request: NoTiket=$noTiket, Nama=$namaPenumpang, Tujuan=$tujuan")
                
                val ticket = withContext(Dispatchers.IO) {
                    RetrofitClient.api.createTicket(
                        CreateTicketRequest(noTiket, namaPenumpang, tujuan, tanggal, jam, harga)
                    )
                }
                Log.d("BookingTiket", "Success: Ticket created with ID=${ticket.id}")
                Toast.makeText(this@BookingTiketActivity, "Tiket berhasil dipesan", Toast.LENGTH_SHORT).show()
                
                // Redirect ke halaman detail pesanan dengan ID tiket
                val intent = Intent(this@BookingTiketActivity, DetailPesananActivity::class.java).apply {
                    putExtra("ticketId", ticket.id)
                }
                startActivity(intent)
                finish()
            } catch (e: java.net.UnknownHostException) {
                Log.e("BookingTiket", "UnknownHostException: ${e.message}")
                Log.e("BookingTiket", "Base URL used: ${BuildConfig.BASE_URL}")
                Toast.makeText(this@BookingTiketActivity, "Error: Host tidak ditemukan.\nURL: ${BuildConfig.BASE_URL}\nPastikan ngrok tunnel aktif!", Toast.LENGTH_LONG).show()
            } catch (e: java.net.SocketTimeoutException) {
                Log.e("BookingTiket", "SocketTimeoutException: ${e.message}")
                Toast.makeText(this@BookingTiketActivity, "Error: Timeout koneksi.\nPastikan backend dan ngrok berjalan.", Toast.LENGTH_LONG).show()
            } catch (e: java.io.IOException) {
                Log.e("BookingTiket", "IOException: ${e.message}", e)
                Toast.makeText(this@BookingTiketActivity, "Error: Gagal terhubung ke server.\nPastikan:\n1. Internet aktif\n2. Backend berjalan (npm start)\n3. Ngrok tunnel aktif", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                Log.e("BookingTiket", "Exception: ${e.message}", e)
                val errorMsg = when {
                    e.message?.contains("Unable to resolve host") == true -> 
                        "Error: Host tidak dapat diresolusi.\nURL: ${BuildConfig.BASE_URL}\nPastikan ngrok tunnel aktif!"
                    e.message?.contains("Failed to connect") == true -> 
                        "Error: Gagal terhubung.\nPastikan backend berjalan di port 3000!"
                    e.message?.contains("404") == true -> 
                        "Error: Endpoint tidak ditemukan.\nPastikan backend route /api/tickets tersedia!"
                    else -> "Error: ${e.message}\nURL: ${BuildConfig.BASE_URL}"
                }
                Toast.makeText(this@BookingTiketActivity, errorMsg, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun clearForm() {
        etNoTiket.text.clear()
        etNamaPenumpang.text.clear()
        etTujuan.text.clear()
        etTanggal.text.clear()
        etJam.text.clear()
        etHarga.text.clear()
    }
}

