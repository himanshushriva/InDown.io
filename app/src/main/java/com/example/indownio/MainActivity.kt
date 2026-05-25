package com.example.indownio

import android.os.Bundle
import android.util.Log
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


        /*val customTabsIntent = CustomTabsIntent.Builder().build()
        // Explicitly set Chrome as the handler
        customTabsIntent.intent.setPackage("com.android.chrome")
        customTabsIntent.launchUrl(this, "https://indown.io/en1".toUri())*/

        CustomTabsIntent.Builder().build().apply {
            // Explicitly set Chrome as the handler
            intent.setPackage("com.android.chrome")
            launchUrl(this@MainActivity, "https://indown.io/en1".toUri())
            /*this@MainActivity.*/finish()
        }
    }
}