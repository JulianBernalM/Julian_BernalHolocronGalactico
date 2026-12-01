
package com.example.julian_bernalholocrongalactico.ui.personajes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.ViewModelProvider
import com.example.julian_bernalholocrongalactico.data.repository.StarWarsRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewmodel.initializer


class PersonajesViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)

    val uiState: StateFlow<PersonajesUiState> =
        _uiState.asStateFlow()

    private var paginaActual = 1
    private var consultaActual = ""
    private var cargandoMas = false

    private var busquedaJob: Job? = null

    init {
        cargarPersonajes()
    }

    // Cargar personajes
    fun cargarPersonajes() {
        busquedaJob?.cancel()

        consultaActual = ""
        paginaActual = 1
        cargandoMas = false

        _uiState.value = PersonajesUiState.Loading

        busquedaJob = viewModelScope.launch {
            repository.obtenerPersonajes(1).fold(
                onSuccess = { pagina ->
                    if (pagina.personajes.isEmpty()) {
                        _uiState.value =
                            PersonajesUiState.Empty("")
                    } else {
                        _uiState.value =
                            PersonajesUiState.Success(
                                personajes = pagina.personajes,
                                hayMas = pagina.hayMas
                            )
                    }
                },
                onFailure = { error ->
                    _uiState.value =
                        PersonajesUiState.Error(
                            error.message
                                ?: "No fue posible cargar los personajes."
                        )
                }
            )
        }
    }

    // Buscar personajes
    fun buscarPersonajes(texto: String) {
        busquedaJob?.cancel()

        consultaActual = texto
        paginaActual = 1
        cargandoMas = false

        if (texto.isBlank()) {
            cargarPersonajes()
            return
        }

        _uiState.value = PersonajesUiState.Loading

        busquedaJob = viewModelScope.launch {
            repository.buscarPersonajes(texto).fold(
                onSuccess = { personajes ->
                    if (personajes.isEmpty()) {
                        _uiState.value =
                            PersonajesUiState.Empty(texto)
                    } else {
                        _uiState.value =
                            PersonajesUiState.Success(
                                personajes = personajes,
                                hayMas = false
                            )
                    }
                },
                onFailure = { error ->
                    _uiState.value =
                        PersonajesUiState.Error(
                            error.message
                                ?: "No fue posible realizar la búsqueda."
                        )
                }
            )
        }
    }

    // Cargar más personajes
    fun cargarMasPersonajes() {
        val estadoActual = _uiState.value

        if (estadoActual !is PersonajesUiState.Success) return
        if (!estadoActual.hayMas) return
        if (cargandoMas) return
        if (consultaActual.isNotEmpty()) return

        cargandoMas = true

        _uiState.value = estadoActual.copy(
            cargandoMas = true,
            errorPaginacion = null
        )

        busquedaJob = viewModelScope.launch {
            val siguientePagina = paginaActual + 1

            repository.obtenerPersonajes(siguientePagina).fold(
                onSuccess = { nuevaPagina ->
                    val estado = _uiState.value

                    if (estado is PersonajesUiState.Success) {
                        paginaActual = siguientePagina

                        _uiState.value = estado.copy(
                            personajes = estado.personajes +
                                    nuevaPagina.personajes,
                            hayMas = nuevaPagina.hayMas,
                            cargandoMas = false,
                            errorPaginacion = null
                        )
                    }

                    cargandoMas = false
                },
                onFailure = { error ->
                    val estado = _uiState.value

                    if (estado is PersonajesUiState.Success) {
                        _uiState.value = estado.copy(
                            cargandoMas = false,
                            errorPaginacion = error.message
                                ?: "No fue posible cargar más personajes."
                        )
                    }

                    cargandoMas = false
                }
            )
        }
    }

    // Reintentar
    fun reintentar() {
        if (consultaActual.isNotBlank()) {
            buscarPersonajes(consultaActual)
        } else {
            cargarPersonajes()
        }
    }

    // Factory para crear el ViewModel
    companion object {
        val Factory: ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    val repository =
                        com.example.julian_bernalholocrongalactico
                            .di.AppContainer()
                            .repository

                    PersonajesViewModel(repository)
                }
            }
    }
}
