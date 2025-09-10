package com.softwama.notasestudiantes.features.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.softwama.notasestudiantes.features.lista.ListaUsuariosScreen
import com.softwama.notasestudiantes.features.nota.NotaScreen
import com.softwama.notasestudiantes.features.lista.Usuario
import com.softwama.notasestudiantes.features.nota.DBHelper
import org.koin.androidx.compose.get

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "listaUsuarios") {

        // 🔹 Pantalla principal
        composable("listaUsuarios") {
            val dbHelper: DBHelper = get()
            ListaUsuariosScreen(
                 usuarios = listOf(
                    Usuario(1, "SARELY ABIGAIL"),
            Usuario(2, "NELIZA EUDES"),
            Usuario(3, "LEONARDO FAVIO"),
            Usuario(4, "AINHOA BELEN"),
            Usuario(5, "FABIANA ALEJANDRA"),
            Usuario(6, "JUAN CARLOS"),
            Usuario(7, "SOFIA VALENTINA"),
            Usuario(8, "BRANDON LUIS"),
            Usuario(9, "AXEL ALBERTO"),
            Usuario(10, "SEBASTIAN"),
            Usuario(11, "GABRIEL JHOSTIN"),
            Usuario(12, "KARIME MELANY"),
            Usuario(13, "MADDOX ADRIANO WILLY"),
            Usuario(14, "VALERY CHARLOTTE"),
            Usuario(15, "ROSARIO"),
            Usuario(16, "VIVIANA LUZ"),
            Usuario(17, "KEVIN ALEXANDER"),
            Usuario(18, "GIULIANA"),
            Usuario(19, "FERNANDO"),
            Usuario(20, "CRISTOFFER ALEXANDER"),
            Usuario(21, "ANGELO"),
            Usuario(22, "YHELSSY BELEN"),
            Usuario(23, "ABRAHAM"),
            Usuario(24, "KEVIN GABRIEL"),
            Usuario(25, "CINDA MARIANA"),
            Usuario(26, "FABIO RONALDO"),
            Usuario(27, "CLARA"),
            Usuario(28, "NAVIL RODRIGO"),
            Usuario(29, "DANIEL NICOLAS"),
            Usuario(30, "ARIANA EMILY"),
            Usuario(31, "ALEXIA CAMILA"),
            Usuario(32, "ALEJANDRO DANIEL"),
            Usuario(33, "SELENA BELEN")
            ) ,
                dbHelper = dbHelper,
                onUsuarioClick = { usuario ->
                    navController.navigate("nota/${usuario.id}/${usuario.nombre}")
                }
            )
        }

        // 🔹 Pantalla de notas
        composable(
            "nota/{id}/{nombre}",
            arguments = listOf(
                navArgument("id") { type = NavType.IntType },
                navArgument("nombre") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            val nombre = backStackEntry.arguments?.getString("nombre") ?: ""
            val dbHelper: DBHelper = get()
            NotaScreen(
                idUsuario = id,
                nombreUsuario = nombre,
                dbHelper = dbHelper,
                navController = navController
            )
        }
    }
}
