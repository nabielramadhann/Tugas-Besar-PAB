package com.example.projectuts

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ListPesananActivity : AppCompatActivity() {
    private lateinit var llTicketsList: LinearLayout
    private lateinit var tvEmpty: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_list_pesanan)

        supportActionBar?.hide()

        initViews()
        setupBottomNavigation()
        loadTickets()
    }

    private fun initViews() {
        llTicketsList = findViewById(R.id.llTicketsList)
        tvEmpty = findViewById(R.id.tvEmpty)
    }

    private fun setupBottomNavigation() {
        val navDashboard = findViewById<LinearLayout>(R.id.btnNavDashboard)
        val navDetailPesanan = findViewById<LinearLayout>(R.id.btnNavDetailPesanan)

        // Highlight active page
        highlightActiveNav(navDetailPesanan)

        navDashboard.setOnClickListener {
            animateClick(navDashboard) {
                startActivity(Intent(this, DashboardActivity::class.java))
                finish()
            }
        }
        navDetailPesanan.setOnClickListener {
            animateClick(navDetailPesanan) {
                // Already on List Pesanan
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

    override fun onResume() {
        super.onResume()
        loadTickets()
    }

    private fun loadTickets() {
        lifecycleScope.launch {
            try {
                val response = withContext(Dispatchers.IO) {
                    RetrofitClient.api.getTickets()
                }
                displayTickets(response.data)
            } catch (e: Exception) {
                Log.e("ListPesanan", "Error loading tickets: ${e.message}", e)
                Toast.makeText(this@ListPesananActivity, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
                tvEmpty.visibility = TextView.VISIBLE
                tvEmpty.text = "Gagal memuat data pesanan"
            }
        }
    }

    private fun displayTickets(tickets: List<Ticket>) {
        llTicketsList.removeAllViews()

        if (tickets.isEmpty()) {
            tvEmpty.visibility = TextView.VISIBLE
            return
        }

        tvEmpty.visibility = TextView.GONE

        tickets.forEach { ticket ->
            val cardView = LayoutInflater.from(this).inflate(R.layout.item_ticket_card, llTicketsList, false)
            
            val tvTicketTitle: TextView = cardView.findViewById(R.id.tvTicketTitle)
            val tvTicketPassenger: TextView = cardView.findViewById(R.id.tvTicketPassenger)
            val tvTicketInfo: TextView = cardView.findViewById(R.id.tvTicketInfo)

            tvTicketTitle.text = ticket.tujuan
            tvTicketPassenger.text = ticket.namaPenumpang
            tvTicketInfo.text = "${ticket.tanggal} | ${ticket.jam} | Rp ${ticket.harga}"

            // Set click listener untuk membuka detail pesanan
            cardView.setOnClickListener {
                val intent = Intent(this, DetailPesananActivity::class.java).apply {
                    putExtra("ticketId", ticket.id)
                }
                startActivity(intent)
            }

            llTicketsList.addView(cardView)
        }
    }
}

