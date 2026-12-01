
package com.example.julian_bernalholocrongalactico.ui.personajes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.julian_bernalholocrongalactico.ui.components.LoadingView
import com.example.julian_bernalholocrongalactico.ui.components.ErrorView
import com.example.julian_bernalholocrongalactico.ui.components.EmptyView

@Composable
fun PersonajesNavigationScreen(
    onDetalle: (Int) -> Unit,
    onVolver: () -> Unit
){
    val viewModel: PersonajesViewModel =
        viewModel(factory = PersonajesViewModel.Factory)

    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    var textoBusqueda by rememberSaveable {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Título
        Text(
            text = "Personajes de Star Wars",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Buscador
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = textoBusqueda,
                onValueChange = { textoBusqueda = it },
                label = {
                    Text("Buscar personaje")
                },
                modifier = Modifier.weight(1f),
                singleLine = true
            )

            Button(
                onClick = {
                    viewModel.buscarPersonajes(textoBusqueda.trim())
                }
            ) {
                Text("Buscar")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Botón regresar
        Button(
            onClick = onVolver
        ) {
            Text("Volver")
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Contenido según el estado
        Box(
            modifier = Modifier.weight(1f)
        ) {
            when (val currentState = estado) {

                // Cargando
                is PersonajesUiState.Loading -> {
                    LoadingView()
                }

                // Error
                is PersonajesUiState.Error -> {
                    ErrorView(
                        mensaje = currentState.mensaje,
                        onReintentar = viewModel::reintentar
                    )
                }

                // Sin resultados
                is PersonajesUiState.Empty -> {
                    EmptyView(
                        mensaje = if (currentState.consulta.isBlank()) {
                            "No encontramos personajes."
                        } else {
                            "No encontramos personajes con '${currentState.consulta}'."
                        }
                    )
                }

                // Lista de personajes
                is PersonajesUiState.Success -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(
                            items = currentState.personajes,
                            key = { personaje -> personaje.id }
                        ) { personaje ->

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onDetalle(personaje.id)
                                    },
                                elevation = CardDefaults.cardElevation(
                                    defaultElevation = 4.dp
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    Text(
                                        text = personaje.nombre,
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Spacer(
                                        modifier = Modifier.height(4.dp)
                                    )

                                    Text(
                                        text = "Género: ${personaje.genero}"
                                    )

                                    Spacer(
                                        modifier = Modifier.height(8.dp)
                                    )

                                    Text(
                                        text = "Ver detalle →",
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }

                        // Error de paginación
                        if (currentState.errorPaginacion != null) {
                            item {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = currentState.errorPaginacion
                                            ?: "Error al cargar más personajes."
                                    )

                                    Button(
                                        onClick = {
                                            viewModel.cargarMasPersonajes()
                                        }
                                    ) {
                                        Text("Reintentar")
                                    }
                                }
                            }
                        }

                        // Cargar más personajes
                        if (currentState.hayMas) {
                            item {
                                Button(
                                    onClick = {
                                        viewModel.cargarMasPersonajes()
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    enabled = !currentState.cargandoMas
                                ) {
                                    if (currentState.cargandoMas) {
                                        CircularProgressIndicator()
                                    } else {
                                        Text("Cargar más personajes")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
