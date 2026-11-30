package com.example.julian_bernalholocrongalactico.ui.peliculas

import com.example.julian_bernalholocrongalactico.data.model.Pelicula

sealed interface PeliculasUiState {

    data object Loading : PeliculasUiState

    data class Success(
        val peliculas: List<Pelicula>
    ) : PeliculasUiState

    data object Empty : PeliculasUiState

    data class Error(
        val mensaje: String
    ) : PeliculasUiState
}