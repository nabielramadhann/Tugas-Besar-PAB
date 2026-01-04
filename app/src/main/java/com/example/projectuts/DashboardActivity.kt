package com.example.projectuts

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DashboardActivity : AppCompatActivity() {
    private lateinit var llRoutesGrid: LinearLayout
    private lateinit var tvEmpty: TextView
    private lateinit var etSearch: EditText
    private lateinit var btnClearSearch: TextView
    private lateinit var sessionManager: SessionManager

    private var allDestinations: List<Destination> = emptyList()
    private var filteredDestinations: List<Destination> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check session - jika belum login, redirect ke LoginActivity
        sessionManager = SessionManager(this)
        if (!sessionManager.isLoggedIn()) {
            navigateToLogin()
            return
        }
        
        setContentView(R.layout.activity_dashboard)

        // Sembunyikan ActionBar untuk menghilangkan tulisan "ProjectUTS"
        supportActionBar?.hide()

        initViews()
        setupBottomNavigation()
        setupSearch()
        loadDestinations()
    }
    
    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun initViews() {
        llRoutesGrid = findViewById(R.id.llRoutesGrid)
        tvEmpty = findViewById(R.id.tvEmpty)
        etSearch = findViewById(R.id.etSearch)
        btnClearSearch = findViewById(R.id.btnClearSearch)
        
        // Setup logout button
        val btnLogout = findViewById<TextView>(R.id.btnLogout)
        btnLogout.setOnClickListener {
            sessionManager.logout()
            navigateToLogin()
        }
    }

    private fun setupSearch() {
        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                btnClearSearch.visibility = if (s.isNullOrEmpty()) TextView.GONE else TextView.VISIBLE
                filterDestinations()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnClearSearch.setOnClickListener {
            etSearch.text.clear()
            btnClearSearch.visibility = TextView.GONE
            filterDestinations()
        }
    }

    private fun setupBottomNavigation() {
        val navDashboard = findViewById<LinearLayout>(R.id.btnNavDashboard)
        val navDetailPesanan = findViewById<LinearLayout>(R.id.btnNavDetailPesanan)

        // Highlight active page
        highlightActiveNav(navDashboard)

        navDashboard.setOnClickListener {
            animateClick(navDashboard) {
                // Already on Dashboard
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
        loadDestinations()
    }

    private fun loadDestinations() {
        // Data dummy rute perjalanan dengan tanggal dan jam default
        allDestinations = listOf(
            Destination("1", "Bandung - Jakarta", "150000", "3 jam", "25/12/2024", "08:00"),
            Destination("2", "Jakarta - Bandung", "150000", "3 jam", "26/12/2024", "09:00"),
            Destination("3", "Bandung - Yogyakarta", "200000", "6 jam", "27/12/2024", "07:00"),
            Destination("4", "Jakarta - Surabaya", "300000", "12 jam", "28/12/2024", "06:00"),
            Destination("5", "Surabaya - Malang", "75000", "2 jam", "29/12/2024", "10:00"),
            Destination("6", "Yogyakarta - Semarang", "120000", "4 jam", "30/12/2024", "08:30"),
            Destination("7", "Jakarta - Bandung", "150000", "3 jam", "31/12/2024", "11:00"),
            Destination("8", "Bandung - Cirebon", "80000", "2 jam", "01/01/2025", "09:30")
        )
        filteredDestinations = allDestinations
        displayDestinations(filteredDestinations)
    }

    private fun filterDestinations() {
        val searchQuery = etSearch.text.toString().trim().lowercase()

        filteredDestinations = if (searchQuery.isEmpty()) {
            allDestinations
        } else {
            allDestinations.filter { destination ->
                destination.rute.lowercase().contains(searchQuery) ||
                destination.harga.lowercase().contains(searchQuery)
            }
        }

        displayDestinations(filteredDestinations)
    }

    private fun displayDestinations(destinations: List<Destination>) {
        llRoutesGrid.removeAllViews()

        if (destinations.isEmpty()) {
            tvEmpty.visibility = TextView.VISIBLE
            return
        }

        tvEmpty.visibility = TextView.GONE

        // Display destinations in vertical list
        destinations.forEach { destination ->
            val cardView = LayoutInflater.from(this).inflate(R.layout.item_route_card, llRoutesGrid, false)
            
            val tvRouteTitle: TextView = cardView.findViewById(R.id.tvRouteTitle)
            val tvRouteInfo: TextView = cardView.findViewById(R.id.tvRouteInfo)
            val tvRoutePrice: TextView = cardView.findViewById(R.id.tvRoutePrice)

            tvRouteTitle.text = destination.rute
            tvRouteInfo.text = "Durasi: ${destination.durasi}"
            tvRoutePrice.text = "Rp ${destination.harga}"

            // Set click listener untuk membuka halaman booking
            cardView.setOnClickListener {
                val intent = Intent(this, BookingTiketActivity::class.java).apply {
                    putExtra("rute", destination.rute)
                    putExtra("harga", destination.harga)
                    putExtra("tanggal", destination.tanggal)
                    putExtra("jam", destination.jam)
                    putExtra("id", destination.id)
                }
                startActivity(intent)
            }

            llRoutesGrid.addView(cardView)
        }
    }
}
