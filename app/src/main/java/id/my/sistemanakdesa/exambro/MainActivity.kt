package id.my.sistemanakdesa.exambro

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.VibrationEffect
import android.os.Vibrator
import android.text.InputType
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class MainActivity : AppCompatActivity() {

    private lateinit var topBarUjian: LinearLayout
    private lateinit var layoutKodeSekolah: LinearLayout
    private lateinit var ivLogoHeader: ImageView
    private lateinit var ivLogoLanding: ImageView
    private lateinit var tvTitle: TextView
    private lateinit var tvHeaderTitle: TextView
    private lateinit var tvPeringatanLisensi: TextView
    private lateinit var etKodeSekolah: EditText
    private lateinit var btnMasukSekolah: Button
    private lateinit var pbLoadingSekolah: ProgressBar
    private lateinit var progressBarUjian: ProgressBar
    private lateinit var webView: WebView

    private var activePortalUrl: String = ""
    private var activeKodeSekolah: String = ""
    private var dynamicPinProktor: String = ""
    private var sedangKeluarResmi = false
    private val lockHandler = Handler(Looper.getMainLooper())
    private val lisensiHandler = Handler(Looper.getMainLooper())

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }

    @SuppressLint("SetJavaScriptEnabled", "SourceLockedOrientationActivity")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        try {
            window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
            )
            window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        } catch (e: Exception) {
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

        ivLogoHeader = ImageView(this).apply {
            setImageResource(android.R.drawable.ic_lock_lock)
            scaleType = ImageView.ScaleType.FIT_CENTER
            layoutParams = LinearLayout.LayoutParams(dp(28), dp(28)).apply {
                rightMargin = dp(8)
            }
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

        topBarUjian.addView(ivLogoHeader)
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

        ivLogoLanding = ImageView(this).apply {
            setImageResource(android.R.drawable.ic_lock_lock)
            scaleType = ImageView.ScaleType.FIT_CENTER
            layoutParams = LinearLayout.LayoutParams(dp(84), dp(84)).apply {
                bottomMargin = dp(12)
            }
        }

        tvTitle = TextView(this).apply {
            text = "ASIMSE ExamBro"
            setTextColor(Color.parseColor("#0F172A"))
            textSize = 22f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
        }

        val tvSubTitle = TextView(this).apply {
            text = "SISTEM ANAK DESA • CBT CLIENT"
            setTextColor(Color.parseColor("#2563EB"))
            textSize = 11f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(0, dp(4), 0, dp(14))
        }

        tvPeringatanLisensi = TextView(this).apply {
            text = ""
            setTextColor(Color.parseColor("#B91C1C"))
            setBackgroundColor(Color.parseColor("#FEE2E2"))
            textSize = 12f
            setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER
            setPadding(dp(12), dp(10), dp(12), dp(10))
            visibility = View.GONE
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(14) }
        }

        val tvDesc = TextView(this).apply {
            text = "Masukkan Kode Sekolah yang diberikan oleh Panitia Ujian untuk terhubung ke server sekolah Anda."
            setTextColor(Color.parseColor("#475569"))
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, dp(16))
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

        layoutKodeSekolah.addView(ivLogoLanding)
        layoutKodeSekolah.addView(tvTitle)
        layoutKodeSekolah.addView(tvSubTitle)
        layoutKodeSekolah.addView(tvPeringatanLisensi)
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
        CookieManager.getInstance().setAcceptCookie(true)
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)

        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            databaseEnabled = true
            allowFileAccess = false
            allowContentAccess = false
            mediaPlaybackRequiresUserGesture = false
            mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
            setSupportMultipleWindows(false)
            javaScriptCanOpenWindowsAutomatically = false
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
                val urlTujuan = request?.url ?: return true
                val scheme = urlTujuan.scheme?.lowercase() ?: ""
                val hostTujuan = urlTujuan.host?.lowercase() ?: ""
                val hostResmi = try {
                    Uri.parse(activePortalUrl).host?.lowercase() ?: ""
                } catch (e: Exception) {
                    ""
                }

                if (hostResmi.isEmpty() ||
                    hostTujuan != hostResmi ||
                    (scheme != "http" && scheme != "https")
                ) {
                    Toast.makeText(
                        this@MainActivity,
                        "Akses diblokir! Dilarang membuka situs di luar server ujian.",
                        Toast.LENGTH_SHORT
                    ).show()
                    return true
                }

                return false
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                view?.evaluateJavascript("(function(){ return window.PIN_PROKTOR_CBT || ''; })();") { rawPin ->
                    val cleanPin = rawPin?.replace("\"", "")?.trim() ?: ""
                    if (cleanPin.isNotEmpty() && cleanPin != "null") {
                        dynamicPinProktor = cleanPin
                    }
                }
            }
        }

        val prefs = getSharedPreferences("asimse_exambro_prefs", Context.MODE_PRIVATE)
        val savedKode = prefs.getString("kode_sekolah", "") ?: ""
        val savedNama = prefs.getString("nama_sekolah", "") ?: ""
        val savedLogo = prefs.getString("logo_sekolah", "") ?: ""

        if (savedKode.isNotEmpty()) {
            etKodeSekolah.setText(savedKode)
            if (savedNama.isNotEmpty()) tvTitle.text = savedNama
            if (savedLogo.isNotEmpty()) muatLogoSekolah(savedLogo)
            verifikasiKodeSekolah(savedKode, isBackgroundCheck = false)
        }

        btnMasukSekolah.setOnClickListener {
            val kodeInput = etKodeSekolah.text.toString().trim().uppercase()
            if (kodeInput.isEmpty()) {
                Toast.makeText(this, "Masukkan Kode Sekolah terlebih dahulu!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            verifikasiKodeSekolah(kodeInput, isBackgroundCheck = false)
        }

        btnRefresh.setOnClickListener { webView.reload() }
        btnKeluar.setOnClickListener { tampilkanDialogKeluar() }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (activePortalUrl.isNotEmpty()) {
                    Toast.makeText(
                        this@MainActivity,
                        "Tombol kembali dinonaktifkan. Gunakan tombol Keluar di pojok kanan atas.",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    finish()
                }
            }
        })
    }
    private fun muatLogoSekolah(logoUrlRaw: String) {
        if (logoUrlRaw.isBlank() || logoUrlRaw == "null") {
            ivLogoHeader.setImageResource(android.R.drawable.ic_lock_lock)
            ivLogoLanding.setImageResource(android.R.drawable.ic_lock_lock)
            return
        }

        val finalLogoUrl = if (logoUrlRaw.startsWith("http://") || logoUrlRaw.startsWith("https://")) {
            logoUrlRaw
        } else {
            "https://sistemanakdesa.my.id/" + logoUrlRaw.trimStart('/')
        }

        Thread {
            try {
                val url = URL(finalLogoUrl)
                val conn = url.openConnection() as HttpURLConnection
                conn.connectTimeout = 5000
                conn.readTimeout = 5000
                conn.doInput = true
                conn.connect()

                if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                    val bitmap = BitmapFactory.decodeStream(conn.inputStream)
                    if (bitmap != null) {
                        runOnUiThread {
                            ivLogoHeader.setImageBitmap(bitmap)
                            ivLogoLanding.setImageBitmap(bitmap)
                        }
                    }
                }
                conn.disconnect()
            } catch (e: Exception) {
            }
        }.start()
    }

    private fun hentikanUjianKarenaLisensi(pesan: String) {
        activePortalUrl = ""
        activeKodeSekolah = ""
        dynamicPinProktor = ""
        lockHandler.removeCallbacksAndMessages(null)
        lisensiHandler.removeCallbacksAndMessages(null)
        try {
            stopLockTask()
        } catch (e: Exception) {
        }

        getSharedPreferences("asimse_exambro_prefs", Context.MODE_PRIVATE)
            .edit()
            .remove("portal_url")
            .remove("nama_sekolah")
            .remove("logo_sekolah")
            .apply()

        ivLogoHeader.setImageResource(android.R.drawable.ic_lock_lock)
        ivLogoLanding.setImageResource(android.R.drawable.ic_lock_lock)
        tvTitle.text = "ASIMSE ExamBro"
        tvPeringatanLisensi.text = pesan
        tvPeringatanLisensi.visibility = View.VISIBLE

        webView.loadUrl("about:blank")
        webView.visibility = View.GONE
        topBarUjian.visibility = View.GONE
        layoutKodeSekolah.visibility = View.VISIBLE
    }
    private fun verifikasiKodeSekolah(kodeSekolah: String, isBackgroundCheck: Boolean = false) {
        if (!isBackgroundCheck) {
            btnMasukSekolah.isEnabled = false
            pbLoadingSekolah.visibility = View.VISIBLE
            tvPeringatanLisensi.visibility = View.GONE
        }

        val baseEndpoint = "https://sistemanakdesa.my.id/api/lisensi/cek-sekolah"
        val fullUrl = "$baseEndpoint?kode_sekolah=" + URLEncoder.encode(kodeSekolah, "UTF-8")

        Thread {
            try {
                val url = URL(fullUrl)
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "GET"
                conn.connectTimeout = 10000
                conn.readTimeout = 10000
                conn.setRequestProperty("Accept", "application/json")
                conn.setRequestProperty("User-Agent", "ASIMSE-ExamBro-Android")
                conn.connect()

                val responseCode = conn.responseCode
                val stream = if (responseCode in 200..299) conn.inputStream else conn.errorStream
                val rawResponse = stream?.bufferedReader()?.use { it.readText() }?.trim() ?: ""
                conn.disconnect()

                runOnUiThread {
                    if (!isBackgroundCheck) {
                        btnMasukSekolah.isEnabled = true
                        pbLoadingSekolah.visibility = View.GONE
                    }

                    try {
                        val json = JSONObject(rawResponse)
                        if (json.optBoolean("status", false)) {
                            val data = json.getJSONObject("data")
                            val portalUrl = data.getString("portal_url")
                            val namaSekolah = data.optString("nama_sekolah", "ASIMSE CBT")

                            val logoUrl = when {
                                data.has("logo_url") && !data.isNull("logo_url") -> data.optString("logo_url", "")
                                data.has("logo_sekolah") && !data.isNull("logo_sekolah") -> data.optString("logo_sekolah", "")
                                data.has("logo") && !data.isNull("logo") -> data.optString("logo", "")
                                else -> ""
                            }

                            getSharedPreferences("asimse_exambro_prefs", Context.MODE_PRIVATE)
                                .edit()
                                .putString("kode_sekolah", kodeSekolah)
                                .putString("portal_url", portalUrl)
                                .putString("nama_sekolah", namaSekolah)
                                .putString("logo_sekolah", logoUrl)
                                .apply()

                            activeKodeSekolah = kodeSekolah
                            if (!isBackgroundCheck) {
                                mulaiModeUjian(portalUrl, namaSekolah, logoUrl)
                            }
                        } else {
                            val msg = json.optString("message", "Lisensi Sekolah sudah tidak aktif atau dicabut. Hubungi Admin.")
                            hentikanUjianKarenaLisensi(msg)
                        }
                    } catch (e: Exception) {
                        if (!isBackgroundCheck) {
                            tvPeringatanLisensi.text = "Format respon server tidak valid (HTTP $responseCode)."
                            tvPeringatanLisensi.visibility = View.VISIBLE
                        }
                    }
                }
            } catch (e: Exception) {
                runOnUiThread {
                    if (!isBackgroundCheck) {
                        btnMasukSekolah.isEnabled = true
                        pbLoadingSekolah.visibility = View.GONE
                        tvPeringatanLisensi.text = "Gagal terhubung ke server lisensi: ${e.localizedMessage ?: "Cek koneksi internet"}"
                        tvPeringatanLisensi.visibility = View.VISIBLE
                    }
                }
            }
        }.start()
    }

    private fun mulaiPemantauanLisensiBerkala() {
        lisensiHandler.removeCallbacksAndMessages(null)
        lisensiHandler.postDelayed(object : Runnable {
            override fun run() {
                if (!sedangKeluarResmi && activePortalUrl.isNotEmpty() && activeKodeSekolah.isNotEmpty()) {
                    verifikasiKodeSekolah(activeKodeSekolah, isBackgroundCheck = true)
                    lisensiHandler.postDelayed(this, 300000)
                }
            }
        }, 300000)
    }
    private fun aktifkanLayarPenuh() {
        try {
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = (
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                or View.SYSTEM_UI_FLAG_FULLSCREEN
                or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            )
        } catch (e: Exception) {
        }
    }

    private fun isLayarTerkunci(): Boolean {
        val am = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            am.lockTaskModeState != ActivityManager.LOCK_TASK_MODE_NONE
        } else {
            @Suppress("DEPRECATION")
            am.isInLockTaskMode
        }
    }

    private fun cekLayarMengambangAtauSplit(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N && isInMultiWindowMode) {
            return true
        }
        val dm = resources.displayMetrics
        val tinggiAktual = window.decorView.height
        if (tinggiAktual > 0 && dm.heightPixels > 0 && tinggiAktual < (dm.heightPixels * 0.75)) {
            return true
        }
        return false
    }

    private fun paksaKunciLayar() {
        lockHandler.removeCallbacksAndMessages(null)
        if (sedangKeluarResmi || activePortalUrl.isEmpty()) return

        if (cekLayarMengambangAtauSplit()) {
            webView.visibility = View.INVISIBLE
            bunyikanPeringatan()
            Toast.makeText(
                this,
                "PELANGGARAN: Tutup Aplikasi Melayang (Floating Window) atau Layar Terpisah!",
                Toast.LENGTH_LONG
            ).show()
            lockHandler.postDelayed({ paksaKunciLayar() }, 1500)
            return
        }

        if (!isLayarTerkunci()) {
            webView.visibility = View.INVISIBLE
            try {
                startLockTask()
            } catch (e: Exception) {
            }

            lockHandler.postDelayed({
                if (!sedangKeluarResmi && activePortalUrl.isNotEmpty()) {
                    if (!isLayarTerkunci()) {
                        Toast.makeText(
                            this,
                            "WAJIB pilih 'Ya / Sematkan' pada layar untuk mengunci tombol Home!",
                            Toast.LENGTH_LONG
                        ).show()
                        paksaKunciLayar()
                    } else if (!cekLayarMengambangAtauSplit()) {
                        webView.visibility = View.VISIBLE
                    }
                }
            }, 1200)
        } else {
            webView.visibility = View.VISIBLE
        }
    }

    private fun mulaiModeUjian(portalUrl: String, namaSekolah: String, logoUrl: String = "") {
        activePortalUrl = portalUrl
        sedangKeluarResmi = false
        tvHeaderTitle.text = "$namaSekolah • CBT"
        tvTitle.text = namaSekolah

        muatLogoSekolah(logoUrl)

        layoutKodeSekolah.visibility = View.GONE
        topBarUjian.visibility = View.VISIBLE
        webView.visibility = View.INVISIBLE

        webView.setOnLongClickListener { true }
        webView.isLongClickable = false
        webView.isHapticFeedbackEnabled = false

        aktifkanLayarPenuh()
        webView.loadUrl(portalUrl)
        paksaKunciLayar()
        mulaiPemantauanLisensiBerkala()
    }
    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        if (activePortalUrl.isNotEmpty() && !sedangKeluarResmi) {
            paksaKunciLayar()
        }
    }

    override fun onUserLeaveHint() {
        super.onUserLeaveHint()
        if (activePortalUrl.isNotEmpty() && !sedangKeluarResmi) {
            webView.visibility = View.INVISIBLE
            bunyikanPeringatan()
        }
    }

    override fun onResume() {
        super.onResume()
        if (activePortalUrl.isNotEmpty() && !sedangKeluarResmi) {
            aktifkanLayarPenuh()
            paksaKunciLayar()
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && activePortalUrl.isNotEmpty() && !sedangKeluarResmi) {
            aktifkanLayarPenuh()
            paksaKunciLayar()
        } else if (!hasFocus && activePortalUrl.isNotEmpty() && !sedangKeluarResmi) {
            webView.visibility = View.INVISIBLE
            bunyikanPeringatan()
            Toast.makeText(
                this,
                "PERINGATAN: Dilarang membuka aplikasi melayang, notifikasi, atau tombol Home!",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onPause() {
        super.onPause()
        if (activePortalUrl.isNotEmpty() && !sedangKeluarResmi) {
            webView.visibility = View.INVISIBLE
            bunyikanPeringatan()
        }
    }

    private fun bunyikanPeringatan() {
        try {
            val notif = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            RingtoneManager.getRingtone(applicationContext, notif)?.play()

            val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(800, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(800)
            }
        } catch (e: Exception) {
        }
    }

    private fun cekPinValid(input: String): Boolean {
        val pinCadangan = getString(R.string.pin_keluar)
        return if (dynamicPinProktor.isNotEmpty()) {
            // Wajib memakai PIN Proktor sesuai mapel aktif (123456 diblokir)
            input == dynamicPinProktor
        } else {
            // PIN cadangan hanya berlaku sebelum siswa masuk ke halaman ujian
            input == pinCadangan
        }
    }


        private fun tampilkanDialogKeluar() {
        // Pastikan membaca PIN terbaru dari halaman web sebelum menampilkan dialog
        webView.evaluateJavascript("(function(){ return window.PIN_PROKTOR_CBT || ''; })();") { rawPin ->
            val cleanPin = rawPin?.replace("\"", "")?.trim() ?: ""
            if (cleanPin.isNotEmpty() && cleanPin != "null") {
                dynamicPinProktor = cleanPin
            }

            val inputPin = EditText(this).apply {
                hint = "Masukkan PIN Keluar Proktor"
                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_VARIATION_PASSWORD
            }

            AlertDialog.Builder(this)
                .setTitle("Keluar / Ganti Sekolah")
                .setMessage("Masukkan PIN Proktor Mapel Aktif:")
                .setView(inputPin)
                .setPositiveButton("Tutup Aplikasi") { _, _ ->
                    if (cekPinValid(inputPin.text.toString().trim())) {
                        sedangKeluarResmi = true
                        lockHandler.removeCallbacksAndMessages(null)
                        lisensiHandler.removeCallbacksAndMessages(null)
                        try {
                            stopLockTask()
                        } catch (e: Exception) {
                        }
                        finishAffinity()
                    } else {
                        Toast.makeText(this, "PIN Proktor salah! Lihat PIN di Dashboard Proktor.", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNeutralButton("Ganti Kode Sekolah") { _, _ ->
                    if (cekPinValid(inputPin.text.toString().trim())) {
                        sedangKeluarResmi = true
                        activePortalUrl = ""
                        activeKodeSekolah = ""
                        dynamicPinProktor = ""
                        lockHandler.removeCallbacksAndMessages(null)
                        lisensiHandler.removeCallbacksAndMessages(null)
                        try {
                            stopLockTask()
                        } catch (e: Exception) {
                        }
                        getSharedPreferences("asimse_exambro_prefs", Context.MODE_PRIVATE)
                            .edit().clear().apply()

                        ivLogoHeader.setImageResource(android.R.drawable.ic_lock_lock)
                        ivLogoLanding.setImageResource(android.R.drawable.ic_lock_lock)
                        tvTitle.text = "ASIMSE ExamBro"
                        tvPeringatanLisensi.visibility = View.GONE
                        etKodeSekolah.setText("")

                        webView.loadUrl("about:blank")
                        webView.visibility = View.GONE
                        topBarUjian.visibility = View.GONE
                        layoutKodeSekolah.visibility = View.VISIBLE
                    } else {
                        Toast.makeText(this, "PIN Proktor salah! Lihat PIN di Dashboard Proktor.", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }


}
