package com.example.strengthfy

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.strengthfy.ui.theme.StrengthfyTheme
import com.example.strengthfy.viewmodel.StrengthfyViewmodel
import com.example.strengthify.StrengthifyScreen
import org.koin.androidx.viewmodel.ext.android.viewModel

class MainActivity : ComponentActivity() {
    private val strengthfyViewmodel: StrengthfyViewmodel by viewModel()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StrengthfyTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    StrengthifyScreen(
                        strengthfyViewmodel)
//                    PremiumAnimatedIcon(modifier = Modifier.fillMaxSize(.6f))
                }
            }
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        strengthfyViewmodel.stopService()

    }

}
