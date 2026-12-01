
package com.example.julian_bernalholocrongalactico.ui.components

import java.io.IOException
import retrofit2.HttpException

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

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

@Composable
fun LoadingView(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator()

        Text(
            text = "Consultando el Holocrón...",
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

@Composable
fun ErrorView(
    mensaje: String,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge
        )

        Button(
            onClick = onReintentar,
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Reintentar")
        }
    }
}

@Composable
fun EmptyView(
    mensaje: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LoadingViewPreview() {
    LoadingView()
}

@Preview(showBackground = true)
@Composable
fun ErrorViewPreview() {
    ErrorView(
        mensaje = "No se pudieron cargar los datos.",
        onReintentar = {}
    )
}

@Preview(showBackground = true)
@Composable
fun EmptyViewPreview() {
    EmptyView(
        mensaje = "No encontramos personajes."
    )
}
