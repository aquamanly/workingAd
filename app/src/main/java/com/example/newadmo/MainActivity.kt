package com.example.newadmo

import android.os.Bundle
import android.util.Log
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback

class MainActivity : AppCompatActivity() {
    private val TAG: String = "AdMobExample"
    private lateinit var adView: AdView
    private var interstitialAd: InterstitialAd? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // --- FIX 1 & 2: Initialize MobileAds only ONCE ---
        // Load all ads in the completion listener to avoid race conditions.
        MobileAds.initialize(this) { initializationStatus ->
            Log.d(TAG, "Mobile Ads SDK Initialized.")
            loadBannerAd()
            loadInterstitialAd()
        }

        adView = findViewById(R.id.adView) // Find view once
        val btnShwAd = findViewById<Button>(R.id.id_BtnShwAd)

        btnShwAd.setOnClickListener {
            showInterstitialAd()
        }
    }

    private fun loadBannerAd() {
        val adRequest = AdRequest.Builder().build()
        adView.loadAd(adRequest)
    }

    private fun loadInterstitialAd() {
        val adRequest = AdRequest.Builder().build()
        InterstitialAd.load(
            this,
            getString(R.string.ad_unit_id_interstitialId), // Make sure this ID is correct
            adRequest,
            object : InterstitialAdLoadCallback() {
                override fun onAdFailedToLoad(adError: LoadAdError) {
                    Log.d(TAG, "Interstitial ad failed to load: ${adError.message}")
                    interstitialAd = null
                    // --- FIX 4: Avoid instant retry loop. ---
                    // Consider a delayed retry mechanism if needed.
                }

                override fun onAdLoaded(ad: InterstitialAd) {
                    Log.d(TAG, "Interstitial ad was loaded.")
                    interstitialAd = ad

                    // --- FIX 3: Set the callback ONCE when the ad is loaded ---
                    setInterstitialCallback()
                }
            }
        )
    }

    private fun setInterstitialCallback() {
        interstitialAd?.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                // Ad was dismissed. Pre-load the next one.
                Log.d(TAG, "Ad was dismissed.")
                interstitialAd = null // Important: an ad object can only be shown once.
                loadInterstitialAd()
            }

            override fun onAdFailedToShowFullScreenContent(adError: AdError) {
                // Ad failed to show.
                Log.d(TAG, "Ad failed to show: ${adError.message}")
                interstitialAd = null
                // Maybe try loading another ad after a delay, or wait for next user action.
            }

            override fun onAdShowedFullScreenContent() {
                // Ad was shown.
                Log.d(TAG, "Ad showed fullscreen content.")
            }
        }
    }

    private fun showInterstitialAd() {
        if (interstitialAd != null) {
            interstitialAd?.show(this)
        } else {
            Log.d(TAG, "The interstitial ad wasn't ready yet.")
            // Optionally, you can try to load an ad again here if you want to
            // ensure one is loading for the *next* click.
            loadInterstitialAd()
        }
    }

    // --- Banner Ad Lifecycle Management (Your code was already correct here) ---
    override fun onPause() {
        adView.pause()
        super.onPause()
    }

    override fun onResume() {
        super.onResume()
        adView.resume()
    }

    override fun onDestroy() {
        adView.destroy()
        super.onDestroy()
    }
}