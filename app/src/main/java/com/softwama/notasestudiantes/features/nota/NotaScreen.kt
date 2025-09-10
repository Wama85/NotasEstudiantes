package com.softwama.notasestudiantes.features.nota

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController

@Composable
fun NotaScreen(
    idUsuario: Int,
    nombreUsuario: String,
    navController: NavHostController,
    dbHelper: DBHelper
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("Notas de $nombreUsuario", style = MaterialTheme.typography.headlineMedium)

        Spacer(Modifier.height(16.dp))

        listOf(25, 50, 75, 100).forEach { nota ->
            Button(
                onClick = {
                    dbHelper.insertarNota(idUsuario, nombreUsuario, "ModuloXVII", 1, nota)
                    navController.popBackStack()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            ) {
                Text("Asignar $nota")
            }
        }

        // Botón para volver atrás
        Button(
            onClick = { navController.popBackStack() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}
