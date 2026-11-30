
package com.example.julian_bernalholocrongalactico.data.mapper

import com.example.julian_bernalholocrongalactico.data.model.DetallePersonaje
import com.example.julian_bernalholocrongalactico.data.model.PaginaPersonajes
import com.example.julian_bernalholocrongalactico.data.model.Personaje
import com.example.julian_bernalholocrongalactico.data.model.Pelicula
import com.example.julian_bernalholocrongalactico.data.remote.dto.PageDto
import com.example.julian_bernalholocrongalactico.data.remote.dto.PersonajeDto
import com.example.julian_bernalholocrongalactico.data.remote.dto.PlanetaDto
import com.example.julian_bernalholocrongalactico.data.remote.dto.PeliculaDto

// Extraer el ID desde una URL de SWAPI
fun String.idDesdeUrl(): Int {
    return trimEnd('/')
        .substringAfterLast('/')
        .toInt()
}

// Convertir texto a Double, limpiando comas y valores desconocidos
fun String.aDoubleONull(): Double? {
    return replace(",", "")
        .takeIf { it != "unknown" && it != "n/a" }
        ?.toDoubleOrNull()
}

// Convertir texto a Int, limpiando valores desconocidos
fun String.aIntONull(): Int? {
    return takeIf { it != "unknown" && it != "n/a" }
        ?.toIntOrNull()
}

// DTO de personaje a modelo de personaje
fun PersonajeDto.toPersonaje(): Personaje {
    return Personaje(
        id = url.idDesdeUrl(),
        nombre = name,
        genero = gender
    )
}


fun PageDto<PersonajeDto>.toPaginaPersonajes(): PaginaPersonajes {
    return PaginaPersonajes(
        personajes = results.map { it.toPersonaje() },
        hayMas = next != null
    )
}

// DTO de personaje a detalle de personaje
fun PersonajeDto.toDetallePersonaje(
    planetaNatal: String,
    peliculas: List<String>
): DetallePersonaje {
    return DetallePersonaje(
        id = url.idDesdeUrl(),
        nombre = name,
        alturaCm = height.aIntONull(),
        masaKg = mass.aDoubleONull(),
        anioNacimiento = birthYear,
        genero = gender,
        planetaNatal = planetaNatal,
        peliculas = peliculas
    )
}

// DTO de película a modelo de película
fun PeliculaDto.toPelicula(): Pelicula {
    return Pelicula(
        id = url.idDesdeUrl(),
        episodio = episodeId,
        titulo = title,
        director = director,
        fechaEstreno = releaseDate
    )
}

// Obtener el nombre del planeta desde el DTO
fun PlanetaDto.nombreLimpio(): String {
    return name
}
