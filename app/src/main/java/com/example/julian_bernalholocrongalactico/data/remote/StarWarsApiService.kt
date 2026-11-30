package com.example.julian_bernalholocrongalactico.data.remote

import com.example.julian_bernalholocrongalactico.data.remote.dto.PageDto
import com.example.julian_bernalholocrongalactico.data.remote.dto.PersonajeDto
import com.example.julian_bernalholocrongalactico.data.remote.dto.PlanetaDto
import com.example.julian_bernalholocrongalactico.data.remote.dto.PeliculaDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface StarWarsApiService {

    // Obtener personajes por página
    @GET("people/")
    suspend fun getPersonajes(
        @Query("page") page: Int
    ): PageDto<PersonajeDto>

    // Buscar personajes por nombre
    @GET("people/")
    suspend fun buscarPersonajes(
        @Query("search") texto: String
    ): PageDto<PersonajeDto>

    // Obtener un personaje por ID
    @GET("people/{id}/")
    suspend fun getPersonaje(
        @Path("id") id: Int
    ): PersonajeDto

    // Obtener un planeta por ID
    @GET("planets/{id}/")
    suspend fun getPlaneta(
        @Path("id") id: Int
    ): PlanetaDto

    // Obtener todas las películas
    @GET("films/")
    suspend fun getPeliculas(): PageDto<PeliculaDto>

    // Obtener una película por ID
    @GET("films/{id}/")
    suspend fun getPelicula(
        @Path("id") id: Int
    ): PeliculaDto
}