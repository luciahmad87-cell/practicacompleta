package com.example.practicacompleta.ui.theme

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaInicio(
    onIrAGrabar: () -> Unit,
    onSeleccionarAudio: (String) -> Unit
) {
    val context = LocalContext.current

    var audios by remember {
        mutableStateOf<List<AudioNota>>(emptyList())
    }

    LaunchedEffect(Unit) {
        audios = obteneraudios(context)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notas de voz") }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Button(
                onClick = onIrAGrabar,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Nueva grabación")
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (audios.isEmpty()) {
                Text("No hay audios guardados")
            } else {
                LazyColumn {
                    items(audios) { audio ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                                .clickable {
                                    onSeleccionarAudio(audio.ruta)
                                }
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Text("Nombre: ${audio.nombre}")
                                Text("Fecha: ${audio.fechaCreacion}")
                                Text("Tocar para reproducir")
                            }
                        }
                    }
                }
            }
        }
    }
}

fun obteneraudios(context: Context): List<AudioNota> {

    val formatoFecha = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
    val listaDeAudios = mutableListOf<AudioNota>()
    val carpetaDeLaAplicacion = context.filesDir

    val archivosDeLaCarpeta = carpetaDeLaAplicacion.listFiles()

    if (archivosDeLaCarpeta != null) {
        for (archivoActual in archivosDeLaCarpeta) {
            if (archivoActual.extension == "3gp") {
                val idDelAudio = archivoActual.nameWithoutExtension
                val nombreDelAudio = archivoActual.name
                val rutaDelAudio = archivoActual.absolutePath
                val fechaDelAudio = formatoFecha.format(Date(archivoActual.lastModified()))

                val audioEncontrado = AudioNota(
                    id = idDelAudio,
                    nombre = nombreDelAudio,
                    ruta = rutaDelAudio,
                    fechaCreacion = fechaDelAudio)
                listaDeAudios.add(audioEncontrado)}
        }
    }

    listaDeAudios.sortByDescending { audioActual ->
        File(audioActual.ruta).lastModified()
    }
    return listaDeAudios
}