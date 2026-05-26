package com.example.indownio

import android.app.DownloadManager
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.util.Log
import android.view.View
import android.webkit.URLUtil
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible

private const val TAG = "MainActivity"

class MainActivity : AppCompatActivity() {

    lateinit var etLink: EditText
    lateinit var btnPaste: Button
    lateinit var btnLaunch: Button
    lateinit var webView: WebView
    lateinit var llProgressBar: LinearLayout

    lateinit var clipboard: ClipboardManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        etLink = findViewById<EditText>(R.id.etLink)
        btnPaste = findViewById<Button>(R.id.btnPaste)
        btnLaunch = findViewById<Button>(R.id.btnSearch)
        webView = findViewById<WebView>(R.id.webView)
        llProgressBar = findViewById<LinearLayout>(R.id.llProgressBar)

        btnPaste.setOnClickListener {
            pasteFromClipboard()
        }

        btnLaunch.setOnClickListener {
            llProgressBar.visibility = View.VISIBLE

            // Enable JavaScript execution
            webView.settings.javaScriptEnabled = true

            // The destination website you want to open
            val targetWebsite = "https://indown.io/en1"

            webView.webViewClient = setWebViewClient()
            webView.loadUrl(targetWebsite)
        }

        onBackPressedDispatcher.addCallback(this) {
            if (webView.isVisible || llProgressBar.isVisible) {
                webView.visibility = View.GONE
                llProgressBar.visibility = View.GONE
            } else {
                isEnabled = false
                onBackPressedDispatcher.onBackPressed()
            }
        }

        // Set the Download Listener
        setDownloadListenerForWebView()
    }

    private fun pasteFromClipboard() {
        // Initialize ClipboardManager
        clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager

        // 1. Check if clipboard has data
        if (clipboard.hasPrimaryClip()) {
            val clipData = clipboard.primaryClip

            // 2. Extract plain text from the first item in the clip
            val item = clipData?.getItemAt(0)
            val pasteText = item?.text.toString()

            if (pasteText.isNotEmpty()) {
                // 3. Set text to EditText
                etLink.setText(pasteText)
                Toast.makeText(this, "Link Pasted", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(this, "Clipboard is empty", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setWebViewClient() : WebViewClient {
        return object : WebViewClient() {
            var hasAutomated = false

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)

                // Stop execution if already fired once
                if (hasAutomated) return

                val textToPaste = etLink.text.toString()

                // JavaScript to find elements, fill data, and click
                // 'link' and 'button.link-area' are the actual HTML IDs of the target site
                val javaScript = """
                        (function() {
                            // 1. Find the input field by its ID
                            var inputField = document.getElementById('link');
                            
                            // 2. Find the button using its unique class name
                            var submitButton = document.querySelector('button.link-area');
                            
                            // 3. Fill and click automatically if both exist
                            if (inputField && submitButton) {
                                inputField.value = '$textToPaste';
                                submitButton.click();
                            }
                        })();
                    """.trimIndent()

                webView.evaluateJavascript(javaScript) {
                    hasAutomated = true     // Mark as done so next page loads don't loop
                    webView.visibility = View.VISIBLE
                    llProgressBar.visibility = View.GONE
                }
            }
        }
    }

    private fun setDownloadListenerForWebView() {
        webView.setDownloadListener { url, userAgent, contentDisposition, mimeType, contentLength ->

            // Create a download request
            val request = DownloadManager.Request(url.toUri()).apply {
                setMimeType(mimeType)

                // Extract a clean filename from the URL or content disposition
                val fileName = URLUtil.guessFileName(url, contentDisposition, mimeType)
                setTitle(fileName)
                setDescription("Downloading file from Instagram")

                // Allow scanning by Media Scanner so it appears in the gallery/files app
                allowScanningByMediaScanner()

                // Show notification when download starts and finishes
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)

                // Save the file directly into the public Downloads folder
                setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, fileName)
            }

            // Get the system DownloadManager service and enqueue the file
            val downloadManager = getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            downloadManager.enqueue(request)

            Toast.makeText(this, "Download started...", Toast.LENGTH_SHORT).show()
        }
    }
}