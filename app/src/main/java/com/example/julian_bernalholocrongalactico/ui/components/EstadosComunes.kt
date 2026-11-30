
package com.example.julian_bernalholocrongalactico.ui.components

import java.io.IOException
import retrofit2.HttpException

fun Throwable.aMensajeUsuario(): String = when (this) {
    is IOException ->
        "Sin conexión. Revisa tu internet e inténtalo de nuevo."

    is HttpException ->
        if (code() == 404) {
            "No encontramos ese registro en el Holocrón."
        } else {
            "El servidor tuvo un problema (${code()})."
        }

    else ->
        "Ocurrió un error inesperado."
}
