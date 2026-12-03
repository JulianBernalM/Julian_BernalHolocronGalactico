package com.example.julian_bernalholocrongalactico.ui.personajes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.julian_bernalholocrongalactico.data.repository.StarWarsRepository
import com.example.julian_bernalholocrongalactico.ui.components.aMensajeUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

class PersonajesViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)

    val uiState: StateFlow<PersonajesUiState> =
        _uiState.asStateFlow()

    // Consulta que escribe el usuario
    private val _consulta = MutableStateFlow("")

    private var paginaActual = 1
    private var consultaActual = ""
    private var cargandoMas = false
    private var paginacionJob: Job? = null

    init {
        cargarPersonajes()

        // Búsqueda automática con debounce de 500 ms
        viewModelScope.launch {
            _consulta
                .drop(1)
                .debounce(500)
                .distinctUntilChanged()
                .flatMapLatest { texto ->
                    flow {
                        consultaActual = texto
                        paginaActual = 1
                        cargandoMas = false

                        _uiState.value = PersonajesUiState.Loading

                        emit(obtenerEstadoPersonajes(texto))
                    }
                }
                .collect { nuevoEstado ->
                    _uiState.value = nuevoEstado
                }
        }
    }

    // Actualizar el texto de búsqueda
    fun actualizarConsulta(texto: String) {
        consultaActual = texto
        paginacionJob?.cancel()
        cargandoMas = false
        _consulta.value = texto
    }

    // Cargar personajes inicialmente
    fun cargarPersonajes() {
        consultaActual = ""
        paginaActual = 1
        cargandoMas = false

        _uiState.value = PersonajesUiState.Loading

        viewModelScope.launch {
            _uiState.value = obtenerEstadoPersonajes("")
        }
    }

    // Obtener personajes o realizar una búsqueda
    private suspend fun obtenerEstadoPersonajes(
        texto: String
    ): PersonajesUiState {

        return if (texto.isBlank()) {
            repository.obtenerPersonajes(1).fold(
                onSuccess = { pagina ->
                    if (pagina.personajes.isEmpty()) {
                        PersonajesUiState.Empty("")
                    } else {
                        PersonajesUiState.Success(
                            personajes = pagina.personajes,
                            hayMas = pagina.hayMas
                        )
                    }
                },
                onFailure = { error ->
                    PersonajesUiState.Error(
                        error.aMensajeUsuario()
                    )
                }
            )
        } else {
            repository.buscarPersonajes(texto).fold(
                onSuccess = { personajes ->
                    if (personajes.isEmpty()) {
                        PersonajesUiState.Empty(texto)
                    } else {
                        PersonajesUiState.Success(
                            personajes = personajes,
                            hayMas = false
                        )
                    }
                },
                onFailure = { error ->
                    PersonajesUiState.Error(
                        error.aMensajeUsuario()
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

        paginacionJob = viewModelScope.launch {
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
                            errorPaginacion = error.aMensajeUsuario()
                        )
                    }

                    cargandoMas = false
                }
            )
        }
    }

    // Reintentar la operación actual
    fun reintentar() {
        viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading
            _uiState.value = obtenerEstadoPersonajes(consultaActual)
        }
    }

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