package id.my.sistemanakdesa.exambro

import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.media.RingtoneManager
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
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
import java.net.URLEncoder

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
    private var sedangKeluarResmi = false

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        try {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } catch (_: Exception) {
        }

        val rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0F172A"))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        topBarUjian = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setBackgroundColor(Color.parseColor("#1E293B"))
            setPadding(dp(12), 0, dp(12), 0)
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
            )
        }

        tvHeaderTitle = TextView(this).apply {
            text = "ASIMSE CBT"
            setTextColor(Color.parseColor("#F8FAFC"))
            textSize = 13f
            setTypeface(null, Typeface.BOLD)
            maxLines = 1
            layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
        }

        val btnRefresh = Button(this).apply {
            text = "Refresh"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#2563EB"))
            textSize = 11f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dp(36)
            ).apply { rightMargin = dp(6) }
        }

        val btnKeluar = Button(this).apply {
            text = "Keluar"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#DC2626"))
            textSize = 11f
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                dp(36)
            )
        }

        topBarUjian.addView(tvHeaderTitle)
        topBarUjian.addView(btnRefresh)
        topBarUjian.addView(btnKeluar)

        layoutKodeSekolah = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setBackgroundColor(Color.parseColor("#F8FAFC"))
            setPadding(dp(28), dp(28), dp(28), dp(28))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.MATCH_PARENT
            )
        }

        val tvTitle = TextView(this).apply {
            text = "ASIMSE ExamBro"
            setTextColor(Color.parseColor("#0F172A"))
            textSize = 24f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        }

        val tvSubTitle = TextView(this).apply {
            text = "SISTEM ANAK DESA • CBT CLIENT"
            setTextColor(Color.parseColor("#2563EB"))
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(18))
        }

        val tvDesc = TextView(this).apply {
            text = "Masukkan Kode Sekolah yang diberikan oleh Panitia Ujian untuk terhubung ke server sekolah Anda."
            setTextColor(Color.parseColor("#475569"))
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(20))
        }

        etKodeSekolah = EditText(this).apply {
            hint = "Masukkan Kode Sekolah / Lisensi"
            gravity = Gravity.CENTER
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS
            setTextColor(Color.parseColor("#0F172A"))
            textSize = 15f
            setTypeface(null, Typeface.BOLD)
            setBackgroundColor(Color.WHITE)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(48)
            )
        }

        btnMasukSekolah = Button(this).apply {
            text = "Hubungkan ke Server Ujian"
            isAllCaps = false
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.parseColor("#2563EB"))
            textSize = 14f
            setTypeface(null, Typeface.BOLD)
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(48)
            ).apply { topMargin = dp(14) }
        }

        pbLoadingSekolah = ProgressBar(this).apply {
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(dp(32), dp(32)).apply { topMargin = dp(16) }
        }

        layoutKodeSekolah.addView(tvTitle)
        layoutKodeSekolah.addView(tvSubTitle)
        layoutKodeSekolah.addView(tvDesc)
        layoutKodeSekolah.addView(etKodeSekolah)
        layoutKodeSekolah.addView(btnMasukSekolah)
        layoutKodeSekolah.addView(pbLoadingSekolah)

        progressBarUjian = ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal).apply {
            max = 100
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(3)
            )
        }

        webView = WebView(this).apply {
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        rootLayout.addView(topBarUjian)
        rootLayout.addView(layoutKodeSekolah)
        rootLayout.addView(progressBarUjian)
        rootLayout.addView(webView)

        setContentView(rootLayout)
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
                val urlTujuan = request?.url?.toString() ?: ""
                return activePortalUrl.isNotEmpty() && !urlTujuan.startsWith(activePortalUrl)
            }
        }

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

    @SuppressLint("SetJavaScriptEnabled")
    private fun verifikasiKodeSekolah(kodeSekolah: String) {
        btnMasukSekolah.isEnabled = false
        pbLoadingSekolah.visibility = View.VISIBLE

        val baseEndpoint = "https://sistemanakdesa.my.id/api/lisensi/cek-sekolah"
        val fullUrl = "$baseEndpoint?kode_sekolah=" + URLEncoder.encode(kodeSekolah, "UTF-8")

        val apiWebView = WebView(this).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
        }

        apiWebView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                view?.evaluateJavascript("(function(){ return document.body.innerText; })();") { rawResult ->
                    btnMasukSekolah.isEnabled = true
                    pbLoadingSekolah.visibility = View.GONE

                    try {
                        val cleanJsonText = JSONObject("{\"res\":$rawResult}").getString("res").trim()
                        val json = JSONObject(cleanJsonText)

                        if (json.optBoolean("status", false)) {
                            val data = json.getJSONObject("data")
                            val portalUrl = data.getString("portal_url")
                            val namaSekolah = data.optString("nama_sekolah", "ASIMSE CBT")

                            getSharedPreferences("asimse_exambro_prefs", Context.MODE_PRIVATE)
                                .edit()
                                .putString("kode_sekolah", kodeSekolah)
                                .putString("portal_url", portalUrl)
                                .putString("nama_sekolah", namaSekolah)
                                .apply()

                            mulaiModeUjian(portalUrl, namaSekolah)
                        } else {
                            val msg = json.optString("message", "Kode Sekolah tidak ditemukan.")
                            Toast.makeText(this@MainActivity, msg, Toast.LENGTH_LONG).show()
                        }
                    } catch (e: Exception) {
                        Toast.makeText(
                            this@MainActivity,
                            "Respon server tidak valid. Pastikan koneksi internet stabil.",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                    apiWebView.destroy()
                }
            }
        }

        apiWebView.loadUrl(fullUrl)
    }

    private fun aktifkanLayarPenuh() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                window.insetsController?.let { controller ->
                    controller.hide(WindowInsets.Type.statusBars() or WindowInsets.Type.navigationBars())
                    controller.systemBarsBehavior =
                        WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                }
            } else {
                @Suppress("DEPRECATION")
                window.decorView.systemUiVisibility = (
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                    or View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                )
            }
        } catch (_: Exception) {
        }
    }

    private fun mulaiModeUjian(portalUrl: String, namaSekolah: String) {
        activePortalUrl = portalUrl
        sedangKeluarResmi = false
        tvHeaderTitle.text = "$namaSekolah • CBT"

        layoutKodeSekolah.visibility = View.GONE
        topBarUjian.visibility = View.VISIBLE
        webView.visibility = View.VISIBLE

        webView.setOnLongClickListener { true }
        webView.isLongClickable = false

        aktifkanLayarPenuh()

        try {
            startLockTask()
        } catch (_: Exception) {
        }

        webView.loadUrl(portalUrl)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && webView.visibility == View.VISIBLE) {
            aktifkanLayarPenuh()
        } else if (!hasFocus && webView.visibility == View.VISIBLE && !sedangKeluarResmi) {
            bunyikanPeringatan()
            Toast.makeText(
                this,
                "PERINGATAN: Dilarang membuka notifikasi atau fitur lain saat ujian!",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onPause() {
        super.onPause()
        if (webView.visibility == View.VISIBLE && !sedangKeluarResmi) {
            bunyikanPeringatan()
        }
    }

    private fun bunyikanPeringatan() {
        try {
            val notif = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            RingtoneManager.getRingtone(applicationContext, notif)?.play()

            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(700, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(700)
            }
        } catch (_: Exception) {
        }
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
                    sedangKeluarResmi = true
                    try { stopLockTask() } catch (_: Exception) {}
                    finishAffinity()
                } else {
                    Toast.makeText(this, "PIN Proktor salah!", Toast.LENGTH_SHORT).show()
                }
            }
            .setNeutralButton("Ganti Kode Sekolah") { _, _ ->
                if (inputPin.text.toString() == getString(R.string.pin_keluar)) {
                    sedangKeluarResmi = true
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
