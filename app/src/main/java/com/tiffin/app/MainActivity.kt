package com.tiffin.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.tiffin.app.ui.navigation.TiffinNavHost
import com.tiffin.app.ui.startup.MainViewModel
import com.tiffin.app.ui.startup.StartupGateScreen
import com.tiffin.app.ui.startup.StartupUiState
import com.tiffin.app.ui.theme.TiffinTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )

        val container = (application as TiffinApplication).container
        setContent {
            TiffinTheme {
                val viewModel: MainViewModel = viewModel(factory = MainViewModel.factory(container))
                val startup by viewModel.state.collectAsStateWithLifecycle()
                when (val current = startup) {
                    StartupUiState.Loading -> StartupGateScreen()
                    is StartupUiState.Ready -> TiffinNavHost(
                        startup = current,
                        container = container,
                        onLaunchPaywallHandled = viewModel::onLaunchPaywallHandled,
                    )
                }
            }
        }
    }
}
