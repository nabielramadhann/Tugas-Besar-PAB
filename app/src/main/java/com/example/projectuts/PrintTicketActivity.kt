package com.example.projectuts

import android.content.Intent
import android.os.Bundle
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintManager
import android.view.View
import android.webkit.WebView
import android.webkit.WebViewClient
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

class PrintTicketActivity : AppCompatActivity() {
    private lateinit var etNoTiket: EditText
    private lateinit var btnLoad: Button
    private lateinit var btnCetak: Button
    private lateinit var webView: WebView
    private lateinit var tvTicketInfo: TextView
    private var currentTicket: Ticket? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_print_ticket)

        supportActionBar?.hide()

        initViews()
        setupButtons()
        setupWebView()
        
        // Jika ada ticketId dari intent, langsung load tiket
        val ticketId = intent.getStringExtra("ticketId")
        if (!ticketId.isNullOrEmpty()) {
            etNoTiket.setText(ticketId)
            loadTicket()
        }
    }

    private fun initViews() {
        etNoTiket = findViewById(R.id.etNoTiket)
        btnLoad = findViewById(R.id.btnLoad)
        btnCetak = findViewById(R.id.btnCetak)
        webView = findViewById(R.id.webView)
        tvTicketInfo = findViewById(R.id.tvTicketInfo)
    }

    private fun setupButtons() {
        btnLoad.setOnClickListener { loadTicket() }
        btnCetak.setOnClickListener { printTicket() }
    }

    private fun setupWebView() {
        webView.settings.javaScriptEnabled = true
        webView.webViewClient = WebViewClient()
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
                currentTicket = ticket
                displayTicket(ticket)
                Toast.makeText(this@PrintTicketActivity, "Tiket dimuat", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@PrintTicketActivity, "Tiket tidak ditemukan", Toast.LENGTH_SHORT).show()
                tvTicketInfo.visibility = View.GONE
                webView.visibility = View.GONE
                btnCetak.isEnabled = false
            }
        }
    }

    private fun displayTicket(ticket: Ticket) {
        tvTicketInfo.text = """
            No. Tiket: ${ticket.id}
            Nama Penumpang: ${ticket.namaPenumpang}
            Tujuan: ${ticket.tujuan}
            Tanggal: ${ticket.tanggal}
            Jam: ${ticket.jam}
            Harga: Rp ${ticket.harga}
        """.trimIndent()
        
        tvTicketInfo.visibility = View.VISIBLE
        webView.visibility = View.VISIBLE
        btnCetak.isEnabled = true

        // Generate HTML for printing
        val htmlContent = generateTicketHTML(ticket)
        webView.loadDataWithBaseURL(null, htmlContent, "text/html", "UTF-8", null)
    }

    private fun generateTicketHTML(ticket: Ticket): String {
        return """
            <!DOCTYPE html>
            <html>
            <head>
                <meta charset="UTF-8">
                <style>
                    body {
                        font-family: Arial, sans-serif;
                        padding: 20px;
                        max-width: 400px;
                        margin: 0 auto;
                    }
                    .header {
                        text-align: center;
                        border-bottom: 2px solid #000;
                        padding-bottom: 10px;
                        margin-bottom: 20px;
                    }
                    .ticket-info {
                        margin: 10px 0;
                    }
                    .label {
                        font-weight: bold;
                    }
                    .footer {
                        margin-top: 30px;
                        text-align: center;
                        font-size: 12px;
                        color: #666;
                    }
                </style>
            </head>
            <body>
                <div class="header">
                    <h2>TIKET TRAVEL</h2>
                    <p>Aplikasi Booking Travel</p>
                </div>
                <div class="ticket-info">
                    <p><span class="label">No. Tiket:</span> ${ticket.id}</p>
                    <p><span class="label">Nama Penumpang:</span> ${ticket.namaPenumpang}</p>
                    <p><span class="label">Tujuan:</span> ${ticket.tujuan}</p>
                    <p><span class="label">Tanggal:</span> ${ticket.tanggal}</p>
                    <p><span class="label">Jam:</span> ${ticket.jam}</p>
                    <p><span class="label">Harga:</span> Rp ${ticket.harga}</p>
                </div>
                <div class="footer">
                    <p>Terima kasih telah menggunakan layanan kami</p>
                </div>
            </body>
            </html>
        """.trimIndent()
    }

    private fun printTicket() {
        if (currentTicket == null) {
            Toast.makeText(this, "Silakan load tiket terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }

        val printManager = getSystemService(PRINT_SERVICE) as PrintManager
        val printAdapter: PrintDocumentAdapter = webView.createPrintDocumentAdapter("Ticket_${currentTicket!!.id}")
        val jobName = "Tiket Travel - ${currentTicket!!.id}"

        printManager.print(
            jobName,
            printAdapter,
            PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .setResolution(PrintAttributes.Resolution("pdf", "pdf", 600, 600))
                .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                .build()
        )

        Toast.makeText(this, "Mencetak tiket...", Toast.LENGTH_SHORT).show()
    }
}

