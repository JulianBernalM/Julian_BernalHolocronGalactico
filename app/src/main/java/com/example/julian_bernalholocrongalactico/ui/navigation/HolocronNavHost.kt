
package com.example.julian_bernalholocrongalactico.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun HolocronNavHost(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home",
        modifier = modifier.fillMaxSize()
    ) {

        // Pantalla principal
        composable("home") {
            HomeNavigationScreen(
                onPersonajes = {
                    navController.navigate("personajes")
                },
                onPeliculas = {
                    navController.navigate("peliculas")
                }
            )
        }

        // Lista de personajes
        composable("personajes") {
            PersonajesNavigationScreen(
                onDetalle = { id ->
                    navController.navigate("detalle/$id")
                },
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        // Detalle del personaje
        composable(
            route = "detalle/{id}",
            arguments = listOf(
                navArgument("id") {
                    type = NavType.IntType
                }
            )
        ) { backStackEntry ->

            val id = backStackEntry.arguments?.getInt("id") ?: 1

            DetalleNavigationScreen(
                id = id,
                onVolver = {
                    navController.popBackStack()
                }
            )
        }

        // Lista de películas
        composable("peliculas") {
            PeliculasNavigationScreen(
                onVolver = {
                    navController.popBackStack()
                }
            )
        }
    }
}

// --------------------------------------------------
// PANTALLAS TEMPORALES DE NAVEGACIÓN
// Posteriormente serán reemplazadas por las pantallas
// reales del proyecto.
// --------------------------------------------------

@Composable
private fun HomeNavigationScreen(
    onPersonajes: () -> Unit,
    onPeliculas: () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Holocrón Galáctico",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Explora el universo de Star Wars",
            modifier = Modifier.padding(top = 8.dp)
        )

        Button(
            onClick = onPersonajes,
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Text("Personajes")
        }

        Button(
            onClick = onPeliculas,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Películas")
        }
    }
}

@Composable
private fun PersonajesNavigationScreen(
    onDetalle: (Int) -> Unit,
    onVolver: () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Personajes",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Pantalla temporal de personajes",
            modifier = Modifier.padding(top = 8.dp)
        )

        Button(
            onClick = { onDetalle(1) },
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Text("Ver detalle de Luke Skywalker")
        }

        Button(
            onClick = onVolver,
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text("Volver")
        }
    }
}

@Composable
private fun DetalleNavigationScreen(
    id: Int,
    onVolver: () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Detalle del personaje",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "ID del personaje: $id",
            modifier = Modifier.padding(top = 8.dp)
        )

        Button(
            onClick = onVolver,
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Text("Volver")
        }
    }
}

@Composable
private fun PeliculasNavigationScreen(
    onVolver: () -> Unit
){
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Películas",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Pantalla temporal de películas",
            modifier = Modifier.padding(top = 8.dp)
        )

        Button(
            onClick = onVolver,
            modifier = Modifier.padding(top = 24.dp)
        ) {
            Text("Volver")
        }
    }
}
