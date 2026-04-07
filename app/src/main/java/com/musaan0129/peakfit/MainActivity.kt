package com.musaan0129.peakfit

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.RequiresApi
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.musaan0129.peakfit.ui.features.auth.WelcomeScreen
import com.musaan0129.peakfit.ui.components.PeakFitAppBar
import com.musaan0129.peakfit.ui.features.profile.AppViewModel
import com.musaan0129.peakfit.ui.theme.PeakFitTheme

class MainActivity : ComponentActivity() {
    @RequiresApi(Build.VERSION_CODES.Q)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PeakFitTheme {
                val appViewModel: AppViewModel = viewModel()
                val user by appViewModel.userFlow.collectAsState()

                if (user == null) {
                    WelcomeScreen(appLogo = R.mipmap.ic_launcher, appName = R.string.app_name)
                } else {
                    LaunchedEffect(user) {
                        user?.let { appViewModel.ensureUserProfileExists(it) }
                    }
                    PeakFitAppBar()
                }
            }
        }
    }
}



