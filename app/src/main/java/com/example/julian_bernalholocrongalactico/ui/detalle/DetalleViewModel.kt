package com.example.julian_bernalholocrongalactico.ui.detalle

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.julian_bernalholocrongalactico.data.repository.StarWarsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.viewmodel.initializer
import com.example.julian_bernalholocrongalactico.ui.components.aMensajeUsuario

class DetalleViewModel(
    private val repository: StarWarsRepository
) : ViewModel() {

    private val _uiState =
        MutableStateFlow<DetalleUiState>(DetalleUiState.Loading)

    val uiState: StateFlow<DetalleUiState> =
        _uiState.asStateFlow()

    private var ultimoId: Int? = null
    private var idCargando: Int? = null

    fun cargarDetalle(id: Int) {

        if (idCargando == id) return

        if (
            ultimoId == id &&
            _uiState.value is DetalleUiState.Success
        ) return

        ultimoId = id
        idCargando = id

        _uiState.value = DetalleUiState.Loading

        viewModelScope.launch {

            repository.obtenerDetalle(id).fold(

                onSuccess = { detalle ->
                    _uiState.value =
                        DetalleUiState.Success(detalle)

                    idCargando = null
                },

                onFailure = { error ->
                    _uiState.value =
                        DetalleUiState.Error(
                            error.aMensajeUsuario()
                        )

                    idCargando = null
                }
            )
        }
    }

    fun reintentar() {
        val id = ultimoId ?: return

        idCargando = null
        cargarDetalle(id)
    }

    companion object {
        val Factory: ViewModelProvider.Factory =
            viewModelFactory {
                initializer {
                    val repository =
                        com.example.julian_bernalholocrongalactico
                            .di.AppContainer()
                            .repository

                    DetalleViewModel(repository)
                }
            }
    }
}