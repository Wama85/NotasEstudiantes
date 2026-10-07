package com.softwama.notasestudiantes.features.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.softwama.notasestudiantes.features.dashboard.DashboardScreen
import com.softwama.notasestudiantes.features.lista.ListaEstudiantesScreen
import com.softwama.notasestudiantes.features.nota.DBHelper
import com.softwama.notasestudiantes.features.practicas.PracticasScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current
    val dbHelper = DBHelper(context)

    NavHost(
        navController = navController,
        startDestination = "dashboard"
    ) {
        composable("dashboard") {
            DashboardScreen(
                dbHelper = dbHelper,
                onOpenModulo = { modulo ->
                    navController.navigate("practicas/$modulo")
                }
            )
        }

        composable(
            route = "practicas/{modulo}",
            arguments = listOf(
                navArgument("modulo") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val modulo = backStackEntry.arguments?.getString("modulo") ?: ""

            PracticasScreen(
                modulo = modulo,
                dbHelper = dbHelper,
                onBack = { navController.popBackStack() },
                onOpenPractica = { practicaId ->
                    navController.navigate("notas/$modulo/$practicaId")
                }
            )
        }

        composable(
            route = "notas/{modulo}/{practicaId}",
            arguments = listOf(
                navArgument("modulo") { type = NavType.StringType },
                navArgument("practicaId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val modulo = backStackEntry.arguments?.getString("modulo") ?: ""
            val practicaId = backStackEntry.arguments?.getLong("practicaId") ?: 0L

            ListaEstudiantesScreen(
                modulo = modulo,
                practicaId = practicaId,
                dbHelper = dbHelper,
                onBack = { navController.popBackStack() }
            )
        }
    }
}