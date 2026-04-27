package com.example.practicacompleta

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.practicacompleta.ui.PantallaAudio
import com.example.practicacompleta.ui.theme.PantallaInicio


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "inicio"
                ) {
                    composable("inicio") {
                        PantallaInicio(
                            onIrAGrabar = {
                                navController.navigate("audio")
                            },
                            onSeleccionarAudio = { ruta ->
                                val rutaCodificada = Uri.encode(ruta)
                                navController.navigate("audio?ruta=$rutaCodificada")
                            }
                        )
                    }

                    composable(
                        route = "audio?ruta={ruta}",
                        arguments = listOf(
                            navArgument("ruta") {
                                type = NavType.StringType
                                nullable = true
                                defaultValue = null
                            }
                        )
                    ) { backStackEntry ->

                        val ruta = backStackEntry.arguments?.getString("ruta")

                        PantallaAudio(
                            rutaInicial = ruta,
                            onVolver = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}