
package com.example.julian_bernalholocrongalactico.data.repository

import android.util.Log
import com.example.julian_bernalholocrongalactico.data.mapper.idDesdeUrl
import com.example.julian_bernalholocrongalactico.data.mapper.toDetallePersonaje
import com.example.julian_bernalholocrongalactico.data.mapper.toPaginaPersonajes
import com.example.julian_bernalholocrongalactico.data.mapper.toPersonaje
import com.example.julian_bernalholocrongalactico.data.mapper.toPelicula
import com.example.julian_bernalholocrongalactico.data.model.DetallePersonaje
import com.example.julian_bernalholocrongalactico.data.model.PaginaPersonajes
import com.example.julian_bernalholocrongalactico.data.model.Personaje
import com.example.julian_bernalholocrongalactico.data.model.Pelicula
import com.example.julian_bernalholocrongalactico.data.remote.StarWarsApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class StarWarsRepository(
    private val api: StarWarsApiService
) {

    // Manejo seguro de errores
    private suspend fun <T> safeCall(
        block: suspend () -> T
    ): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("Holocron", "Fallo de red: ${e::class.simpleName}", e)
            Result.failure(e)
        }

    // Obtener personajes por página
    suspend fun obtenerPersonajes(
        pagina: Int
    ): Result<PaginaPersonajes> = safeCall {
        Log.d("Holocron", "GET people/?page=$pagina")

        api.getPersonajes(pagina).toPaginaPersonajes()
    }

    // Obtener detalle de un personaje
    suspend fun obtenerDetalle(
        id: Int
    ): Result<DetallePersonaje> = safeCall {

        val inicio = System.currentTimeMillis()

        // Primero obtenemos el personaje
        val dto = api.getPersonaje(id)

        // Después solicitamos planeta y películas en paralelo
        coroutineScope {

            val planeta = async {
                api.getPlaneta(dto.homeworld.idDesdeUrl())
            }

            val peliculas = dto.films.map { url ->
                async {
                    api.getPelicula(url.idDesdeUrl())
                }
            }

            val detalle = dto.toDetallePersonaje(
                planetaNatal = planeta.await().name,
                peliculas = peliculas.awaitAll().map { it.title }
            )

            Log.d(
                "Holocron",
                "Detalle $id en ${System.currentTimeMillis() - inicio} ms"
            )

            detalle
        }
    }


    // Buscar personajes por nombre
    suspend fun buscarPersonajes(
        texto: String
    ): Result<List<Personaje>> = safeCall {

        Log.d("Holocron", "GET people/?search=$texto")

        api.buscarPersonajes(texto)
            .results
            .map { it.toPersonaje() }
    }

    // Obtener todas las películas ordenadas por episodio
    suspend fun obtenerPeliculas(): Result<List<Pelicula>> = safeCall {

        Log.d("Holocron", "GET films/")

        api.getPeliculas()
            .results
            .map { it.toPelicula() }
            .sortedBy { it.episodio }
    }
}
