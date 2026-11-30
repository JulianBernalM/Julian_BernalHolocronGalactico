package com.example.julian_bernalholocrongalactico.data.model

import com.example.julian_bernalholocrongalactico.data.model.Personaje

data class PaginaPersonajes(
    val personajes: List<Personaje>,
    val hayMas: Boolean
)