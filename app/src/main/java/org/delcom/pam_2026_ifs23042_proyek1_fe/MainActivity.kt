package org.delcom.pam_2026_ifs23042_proyek1_fe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import dagger.hilt.android.AndroidEntryPoint
import org.delcom.pam_2026_ifs23042_proyek1_fe.prefs.ThemePref
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.UIApp
import org.delcom.pam_2026_ifs23042_proyek1_fe.ui.theme.AplikasiReviewTempatWisataTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val themePref = ThemePref(this)
        setContent {
            val isDarkMode by themePref.isDarkMode.collectAsState(initial = false)
            AplikasiReviewTempatWisataTheme(darkTheme = isDarkMode) {
                UIApp(themePref = themePref)
            }
        }
    }
}