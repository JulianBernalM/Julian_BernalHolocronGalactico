package com.example.julian_bernalholocrongalactico.ui.detalle

import com.example.julian_bernalholocrongalactico.data.model.DetallePersonaje

sealed interface DetalleUiState {

    data object Loading : DetalleUiState

    data class Success(
        val detalle: DetallePersonaje
    ) : DetalleUiState

    data class Error(
        val mensaje: String
    ) : DetalleUiState
}