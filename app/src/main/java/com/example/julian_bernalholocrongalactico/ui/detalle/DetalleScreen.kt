
package com.example.julian_bernalholocrongalactico.ui.detalle

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.julian_bernalholocrongalactico.ui.components.LoadingView
import com.example.julian_bernalholocrongalactico.ui.components.ErrorView

@Composable
fun DetalleNavigationScreen(
    id: Int,
    onVolver: () -> Unit
){
    val viewModel: DetalleViewModel =
        viewModel(factory = DetalleViewModel.Factory)

    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(id) {
        viewModel.cargarDetalle(id)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Button(
            onClick = onVolver
        ) {
            Text("Volver")
        }

        Spacer(modifier = Modifier.height(12.dp))

        when (val currentState = estado) {

            is DetalleUiState.Loading -> {
                LoadingView()
            }

            is DetalleUiState.Error -> {
                ErrorView(
                    mensaje = currentState.mensaje,
                    onReintentar = viewModel::reintentar
                )
            }

            is DetalleUiState.Success -> {

                val personaje = currentState.detalle

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text(
                        text = personaje.nombre,
                        style = MaterialTheme.typography.headlineMedium
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 4.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = "Información del personaje",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = "Altura: ${
                                    personaje.alturaCm?.let { "$it cm" }
                                        ?: "Desconocida"
                                }"
                            )

                            Text(
                                text = "Masa: ${
                                    personaje.masaKg?.let { "$it kg" }
                                        ?: "Desconocida"
                                }"
                            )

                            Text(
                                text = "Nacimiento: ${personaje.anioNacimiento}"
                            )

                            Text(
                                text = "Género: ${personaje.genero}"
                            )

                            Text(
                                text = "Planeta natal: ${personaje.planetaNatal}"
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 4.dp
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {

                            Text(
                                text = "Películas",
                                style = MaterialTheme.typography.titleMedium
                            )

                            if (personaje.peliculas.isEmpty()) {
                                Text("No hay películas disponibles.")
                            } else {
                                personaje.peliculas.forEachIndexed { index, pelicula ->
                                    Text(
                                        text = "${index + 1}. $pelicula"
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        }
    }
}
