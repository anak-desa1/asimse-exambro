package id.my.sistemanakdesa.exambro

import android.annotation.SuppressLint
import android.app.ActivityManager
import android.app.AlertDialog
import android.content.Context
import android.content.pm.ActivityInfo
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
    private lateinit var etKodeSekolah: EditText
    private lateinit var btnMasukSekolah: Button
    private lateinit var pbLoadingSekolah: ProgressBar
    private lateinit var progressBarUjian: ProgressBar
    private lateinit var webView: WebView

    private var activePortalUrl: String = ""
    private var sedangKeluarResmi = false
    private val lockHandler = Handler(Looper.getMainLooper())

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
            setImageResource(R.mipmap.ic_launcher)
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
            setImageResource(R.mipmap.ic_launcher)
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

        layoutKodeSekolah.addView(ivLogoLanding)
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
        }

        val prefs = getSharedPreferences("asimse_exambro_prefs", Context.MODE_PRIVATE)
        val savedUrl = prefs.getString("portal_url", "") ?: ""
        val savedNama = prefs.getString("nama_sekolah", "") ?: ""
        val savedKode = prefs.getString("kode_sekolah", "") ?: ""
        val savedLogo = prefs.getString("logo_sekolah", "") ?: ""

        if (savedKode.isNotEmpty()) {
            etKodeSekolah.setText(savedKode)
        }

        if (savedUrl.isNotEmpty()) {
            mulaiModeUjian(savedUrl, savedNama, savedLogo)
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
            ivLogoHeader.setImageResource(R.mipmap.ic_launcher)
            ivLogoLanding.setImageResource(R.mipmap.ic_launcher)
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
