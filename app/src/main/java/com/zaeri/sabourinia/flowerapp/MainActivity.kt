package com.zaeri.sabourinia.flowerapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zaeri.sabourinia.flowerapp.ui.screens.FlowerDemoScreen
import com.zaeri.sabourinia.flowerapp.ui.theme.FlowerAppTheme
import com.zaeri.sabourinia.flowerapp.viewmodel.FlowerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            FlowerAppTheme {
                Surface {
                    val flowerViewModel: FlowerViewModel = viewModel(
                        factory = FlowerViewModel.Factory(applicationContext)
                    )
                    FlowerDemoScreen(viewModel = flowerViewModel)
                }
            }
        }
    }
}
