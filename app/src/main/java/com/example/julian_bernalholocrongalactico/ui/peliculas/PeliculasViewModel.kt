package com.example.julian_bernalholocrongalactico.ui.peliculas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.julian_bernalholocrongalactico.data.repository.StarWarsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PeliculasViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<PeliculasUiState>(PeliculasUiState.Loading)

    val uiState: StateFlow<PeliculasUiState> =
        _uiState.asStateFlow()

    init {
        cargarPeliculas()
    }

    fun cargarPeliculas() {
        _uiState.value = PeliculasUiState.Loading

        viewModelScope.launch {
            repository.obtenerPeliculas().fold(
                onSuccess = { peliculas ->
                    if (peliculas.isEmpty()) {
                        _uiState.value = PeliculasUiState.Empty
                    } else {
                        _uiState.value =
                            PeliculasUiState.Success(peliculas)
                    }
                },
                onFailure = { error ->
                    _uiState.value =
                        PeliculasUiState.Error(
                            error.message
                                ?: "No fue posible cargar las películas."
                        )
                }
            )
        }
    }

    fun reintentar() {
        cargarPeliculas()
    }
}