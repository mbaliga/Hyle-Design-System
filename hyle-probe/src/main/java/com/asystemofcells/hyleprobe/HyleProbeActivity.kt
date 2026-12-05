package com.asystemofcells.hyleprobe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

/**
 * Two-level probe: a home index grouped by wave, each entry opening one probe inside the shared
 * [ProbeScaffold] (theme, density, font scale, reduced motion, RTL). System Back returns to the index.
 */
class HyleProbeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settings = remember { ProbeSettings() }
            var open by remember { mutableStateOf<ProbeEntry?>(null) }
            BackHandler(enabled = open != null) { open = null }
            ProbeScaffold(
                title = open?.title ?: "Hyle probe",
                settings = settings,
                onBack = open?.let { { open = null } },
            ) {
                val e = open
                if (e == null) ProbeHome { open = it } else e.content()
            }
        }
    }
}
