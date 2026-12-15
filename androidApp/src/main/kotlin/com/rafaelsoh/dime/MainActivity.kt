package com.rafaelsoh.dime

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.rafaelsoh.dime.designsystem.DimeTheme
import com.rafaelsoh.dime.navigation.DimeHome
import com.rafaelsoh.dime.navigation.DimeNavigator
import com.rafaelsoh.dime.settings.AppFont
import com.rafaelsoh.dime.settings.DimeSettings
import org.koin.android.ext.android.inject
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val navigator: DimeNavigator by viewModel()
    private val settings: DimeSettings by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        if (savedInstanceState == null) {
            intent?.dataString?.let(navigator::handle)
        }
        setContent {
            val appFont by settings.observeAppFont().collectAsState(initial = AppFont.SfProRounded)
            DimeTheme(appFont = appFont) {
                DimeHome(navigator)
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        intent.dataString?.let(navigator::handle)
    }
}
