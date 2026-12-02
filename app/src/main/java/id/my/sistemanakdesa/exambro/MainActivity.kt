package id.my.sistemanakdesa.exambro

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import kotlin.concurrent.thread

class MainActivity : AppCompatActivity() {

    private lateinit var topBarUjian: LinearLayout
    private lateinit var layoutKodeSekolah: LinearLayout
    private lateinit var tvHeaderTitle: TextView
    private lateinit var etKodeSekolah: EditText
    private lateinit var btnMasukSekolah: Button
    private lateinit var pbLoadingSekolah: ProgressBar
    private lateinit var progressBarUjian: ProgressBar
    private lateinit var webView: WebView

    private var activePortalUrl: String = ""

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Kunci layar dari screenshot & screen recording
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)

        setContentView(R.layout.activity_main)

        topBarUjian = findViewById(R.id.topBarUjian)
        layoutKodeSekolah = findViewById(R.id.layoutKodeSekolah)
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle)
        etKodeSekolah = findViewById(R.id.etKodeSekolah)
        btnMasukSekolah = findViewById(R.id.btnMasukSekolah)
        pbLoadingSekolah = findViewById(R.id.pbLoadingSekolah)
        progressBarUjian = findViewById(R.id.progressBarUjian)
        webView = findViewById(R.id.webViewUjian)

        val btnRefresh: Button = findViewById(R.id.btnRefresh)
        val btnKeluar: Button = findViewById(R.id.btnKeluar)

        // Konfigurasi WebView & User-Agent
        val uaToken = getString(R.string.user_agent_token)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            userAgentString = "$userAgentString $uaToken"
        }

        webView.webChromeClient = object : WebChromeClient() {
            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                progressBarUjian.visibility = if (newProgress < 100) View.VISIBLE else View.GONE
                progressBarUjian.progress = newProgress
            }
        }

        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(
                view: WebView?,
                request: WebResourceRequest?
            ): Boolean {
                val urlTujuan = request?.url.toString()
                return activePortalUrl.isNotEmpty() && !urlTujuan.startsWith(activePortalUrl)
            }
        }

        // Cek apakah perangkat sudah pernah menyimpan Kode Sekolah sebelumnya
        val prefs = getSharedPreferences("asimse_exambro_prefs", Context.MODE_PRIVATE)
        val savedUrl = prefs.getString("portal_url", "") ?: ""
        val savedNama = prefs.getString("nama_sekolah", "") ?: ""
        val savedKode = prefs.getString("kode_sekolah", "") ?: ""

        if (savedKode.isNotEmpty()) {
            etKodeSekolah.setText(savedKode)
        }

        if (savedUrl.isNotEmpty()) {
            mulaiModeUjian(savedUrl, savedNama)
        }

        btnMasukSekolah.setOnClickListener {
            val kodeInput = etKodeSekolah.text.toString().trim().uppercase()
            if (kodeInput.isEmpty()) {
                Toast.makeText(this, "Masukkan Kode Sekolah terlebih dahulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            verifikasiKodeSekolah(kodeInput)
        }

        btnRefresh.setOnClickListener { webView.reload() }
        btnKeluar.setOnClickListener { tampilkanDialogKeluar() }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (webView.visibility == View.VISIBLE) {
                    Toast.makeText(
                        this@MainActivity,
                        "Gunakan tombol Keluar di pojok kanan atas.",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    finish()
                }
            }
        })
    }

    private fun verifikasiKodeSekolah(kodeSekolah: String) {
        btnMasukSekolah.isEnabled = false
        pbLoadingSekolah.visibility = View.VISIBLE

        val endpointUrl = getString(R.string.api_cek_sekolah)

        thread {
            try {
                val url = URL(endpointUrl)
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 10000
                    readTimeout = 10000
                    doOutput = true
                    setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
                }

                val postData = "kode_sekolah=" + URLEncoder.encode(kodeSekolah, "UTF-8")
                OutputStreamWriter(conn.outputStream).use { it.write(postData) }

                val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
                val responseText = stream.bufferedReader().use { it.readText() }
                val json = JSONObject(responseText)

                runOnUiThread {
                    btnMasukSekolah.isEnabled = true
                    pbLoadingSekolah.visibility = View.GONE

                    if (json.optBoolean("status", false)) {
                        val data = json.getJSONObject("data")
                        val portalUrl = data.getString("portal_url")
                        val namaSekolah = data.optString("nama_sekolah", "ASIMSE CBT")

                        // Simpan permanen agar siswa tidak perlu input ulang
                        getSharedPreferences("asimse_exambro_prefs", Context.MODE_PRIVATE)
                            .edit()
                            .putString("kode_sekolah", kodeSekolah)
                            .putString("portal_url", portalUrl)
                            .putString("nama_sekolah", namaSekolah)
                            .apply()

                        mulaiModeUjian(portalUrl, namaSekolah)
                    } else {
                        val msg = json.optString("message", "Kode Sekolah tidak valid.")
                        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    btnMasukSekolah.isEnabled = true
                    pbLoadingSekolah.visibility = View.GONE
                    Toast.makeText(
                        this,
                        "Gagal terhubung ke server pusat. Periksa koneksi internet Anda.",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun mulaiModeUjian(portalUrl: String, namaSekolah: String) {
        activePortalUrl = portalUrl
        tvHeaderTitle.text = "$namaSekolah • CBT"

        layoutKodeSekolah.visibility = View.GONE
        topBarUjian.visibility = View.VISIBLE
        webView.visibility = View.VISIBLE

        try {
            startLockTask()
        } catch (_: Exception) {
        }

        webView.loadUrl(portalUrl)
    }

    private fun tampilkanDialogKeluar() {
        val inputPin = EditText(this).apply {
            hint = "Masukkan PIN Keluar Proktor"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
        }

        AlertDialog.Builder(this)
            .setTitle("Keluar / Ganti Sekolah")
            .setMessage("Masukkan PIN Proktor (123456):")
            .setView(inputPin)
            .setPositiveButton("Tutup Aplikasi") { _, _ ->
                if (inputPin.text.toString() == getString(R.string.pin_keluar)) {
                    try { stopLockTask() } catch (_: Exception) {}
                    finishAffinity()
                } else {
                    Toast.makeText(this, "PIN Proktor salah!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNeutralButton("Ganti Kode Sekolah") { _, _ ->
                if (inputPin.text.toString() == getString(R.string.pin_keluar)) {
                    try { stopLockTask() } catch (_: Exception) {}
                    getSharedPreferences("asimse_exambro_prefs", Context.MODE_PRIVATE)
                        .edit().clear().apply()
                    webView.visibility = View.GONE
                    topBarUjian.visibility = View.GONE
                    layoutKodeSekolah.visibility = View.VISIBLE
                } else {
                    Toast.makeText(this, "PIN Proktor salah!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}
