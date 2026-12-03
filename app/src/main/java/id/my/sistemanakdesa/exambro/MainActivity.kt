    @SuppressLint("SetJavaScriptEnabled")
    private fun verifikasiKodeSekolah(kodeSekolah: String) {
        btnMasukSekolah.isEnabled = false
        pbLoadingSekolah.visibility = View.VISIBLE

        val baseEndpoint = "https://sistemanakdesa.my.id"
        val fullUrl = "$baseEndpoint?kode_sekolah=" + URLEncoder.encode(kodeSekolah, "UTF-8")

        // Gunakan WebView sementara agar lolos 100% dari proteksi anti-bot hosting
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
                        // Bersihkan tanda kutip JSON string dari evaluateJavascript
                        val cleanJsonText = JSONObject("{\"res\":$rawResult}").getString("res").trim()
                        val json = JSONObject(cleanJsonText)

                        if (json.optBoolean("status", false)) {
                            val data = json.getJSONObject("data")
                            val portalUrl = data.getString("portal_url")
                            val namaSekolah = data.optString("nama_sekolah", "ASIMSE CBT")

                            // Simpan permanen agar tidak perlu input kode lagi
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
