
package com.example.julian_bernalholocrongalactico.ui.peliculas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.julian_bernalholocrongalactico.ui.components.LoadingView
import com.example.julian_bernalholocrongalactico.ui.components.ErrorView
import com.example.julian_bernalholocrongalactico.ui.components.EmptyView

@Composable
fun PeliculasNavigationScreen(
    onVolver: () -> Unit
) {
    val viewModel: PeliculasViewModel =
        viewModel(factory = PeliculasViewModel.Factory)

    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Button(onClick = onVolver) {
            Text("Volver")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Películas de Star Wars",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        when (val state = estado) {

            is PeliculasUiState.Loading -> {
                LoadingView()
            }

            is PeliculasUiState.Error -> {
                ErrorView(
                    mensaje = state.mensaje,
                    onReintentar = viewModel::reintentar
                )
            }

            is PeliculasUiState.Empty -> {
                EmptyView(
                    mensaje = "No hay películas disponibles."
                )
            }

            is PeliculasUiState.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = state.peliculas,
                        key = { pelicula -> pelicula.id }
                    ) { pelicula ->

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
                                    text = "Episodio ${pelicula.episodio}",
                                    style = MaterialTheme.typography.labelLarge
                                )

                                Text(
                                    text = pelicula.titulo,
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Text(
                                    text = "Director: ${pelicula.director}",
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                Text(
                                    text = "Estreno: ${pelicula.fechaEstreno}",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
