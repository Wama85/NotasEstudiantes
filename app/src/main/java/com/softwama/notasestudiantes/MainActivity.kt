package com.softwama.notasestudiantes

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.softwama.notasestudiantes.features.navigation.AppNavigation
import com.softwama.notasestudiantes.ui.theme.NotasEstudiantesTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            NotasEstudiantesTheme {
                AppNavigation()
            }
        }
    }
}