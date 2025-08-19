package com.example.apkcodelco

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.os.Bundle
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var webView: WebView

    @SuppressLint("SetJavaScriptEnabled")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        webView = findViewById(R.id.webview)

        // Configuración optimizada del WebView para viewport responsivo
        with(webView.settings) {
            javaScriptEnabled = true
            domStorageEnabled = true
            cacheMode = WebSettings.LOAD_DEFAULT
            
            // Configuración clave para viewport responsivo
            useWideViewPort = true
            loadWithOverviewMode = true
            layoutAlgorithm = WebSettings.LayoutAlgorithm.TEXT_AUTOSIZING
            
            // Zoom y escalado
            setSupportZoom(true)
            builtInZoomControls = true
            displayZoomControls = false
            
            // Configuración adicional para mejor responsividad
            minimumFontSize = 8
            defaultFontSize = 16
        }

        // Configurar escala inicial en el WebView (no en settings)
        webView.setInitialScale(1)

        // Cliente WebView que fuerza el reajuste en rotación
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
                // Inyectar CSS para forzar viewport responsivo
                val css = """
                    javascript:(function() {
                        var meta = document.createElement('meta');
                        meta.name = 'viewport';
                        meta.content = 'width=device-width, initial-scale=1.0, maximum-scale=3.0, user-scalable=yes';
                        var existing = document.querySelector('meta[name=viewport]');
                        if (existing) {
                            existing.parentNode.removeChild(existing);
                        }
                        document.getElementsByTagName('head')[0].appendChild(meta);
                    })()
                """.trimIndent()
                view?.loadUrl(css)
            }
        }

        if (savedInstanceState != null) {
            webView.restoreState(savedInstanceState)
        } else {
            webView.loadUrl("https://codelco.academia365.cl/login/index.php")
        }
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        // Forzar reajuste del viewport después de rotación
        webView.post {
            webView.evaluateJavascript("""
                (function() {
                    var viewport = document.querySelector('meta[name=viewport]');
                    if (viewport) {
                        viewport.content = 'width=device-width, initial-scale=1.0, maximum-scale=3.0, user-scalable=yes';
                    }
                    document.body.style.width = '100%';
                    document.body.style.overflow = 'auto';
                })()
            """.trimIndent(), null)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onBackPressed() {
        if (this::webView.isInitialized && webView.canGoBack()) {
            webView.goBack()
        } else {
            super.onBackPressed()
        }
    }
}
