package com.talha.quranapp

import android.content.Intent
import android.os.Bundle
import com.getcapacitor.BridgeActivity
import com.talha.quranapp.nativefeatures.PrayerTimeService

class MainActivity : BridgeActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Start the PrayerTimeService
        val serviceIntent = Intent(this, PrayerTimeService::class.java)
        startService(serviceIntent)
    }
}
