package com.nevamind.meteorcare

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nevamind.meteorcare.data.Repository
import com.nevamind.meteorcare.ui.AppScaffold
import com.nevamind.meteorcare.ui.theme.GarageMateTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val repo = Repository(applicationContext)
        setContent {
            GarageMateTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val vm: MainViewModel = viewModel(factory = MainViewModel.Factory(repo))
                    AppScaffold(vm)
                }
            }
        }
    }
}
