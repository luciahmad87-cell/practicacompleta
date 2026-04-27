package com.example.practicacompleta.ui

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAudio(
    rutaInicial: String?,
    onVolver: () -> Unit
) {
    val context = LocalContext.current

    var estado by remember { mutableStateOf("Listo") }
    var rutaAudio by remember { mutableStateOf(rutaInicial) }
    var nombreArchivo by remember {
        mutableStateOf(
            if (rutaInicial != null) File(rutaInicial).name else "Sin archivo"
        )
    }

    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    var grabando by remember { mutableStateOf(false) }
    var preparado by remember { mutableStateOf(false) }
    var reproduciendo by remember { mutableStateOf(false) }

    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        estado = if (concedido) {
            "Permiso concedido. Ya puedes grabar"
        } else {
            "Permiso de micrófono denegado"
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            try {
                recorder?.release()
                player?.release()
            } catch (_: Exception) {
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Audio") }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Estado: $estado")
            Text("Archivo: $nombreArchivo")

            Button(
                onClick = {
                    if (!tienePermiso(context)) {
                        permisoLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        return@Button
                    }

                    try {
                        player?.release()
                        player = null
                        preparado = false
                        reproduciendo = false

                        val archivo = File(
                            context.filesDir,
                            "audio_${System.currentTimeMillis()}.3gp"
                        )

                        val nuevoRecorder = crearRecorder(context)

                        nuevoRecorder.setAudioSource(MediaRecorder.AudioSource.MIC)
                        nuevoRecorder.setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                        nuevoRecorder.setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                        nuevoRecorder.setOutputFile(archivo.absolutePath)
                        nuevoRecorder.prepare()
                        nuevoRecorder.start()

                        recorder = nuevoRecorder
                        rutaAudio = archivo.absolutePath
                        nombreArchivo = archivo.name
                        grabando = true
                        estado = "Grabando"
                    } catch (e: Exception) {
                        estado = "Error al iniciar la grabación"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !grabando
            ) {
                Text("Grabar")
            }

            Button(
                onClick = {
                    try {
                        recorder?.stop()
                        recorder?.release()
                        recorder = null

                        grabando = false
                        preparado = false
                        reproduciendo = false
                        estado = "Grabación guardada"
                    } catch (e: Exception) {
                        grabando = false
                        recorder?.release()
                        recorder = null
                        estado = "Error al detener la grabación"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = grabando
            ) {
                Text("Detener grabación")
            }

            Button(
                onClick = {
                    try {
                        val ruta = rutaAudio

                        if (ruta == null) {
                            estado = "No hay audio seleccionado"
                            return@Button
                        }

                        val archivo = File(ruta)

                        if (!archivo.exists()) {
                            estado = "Archivo no encontrado"
                            return@Button
                        }

                        player?.release()

                        val nuevoPlayer = MediaPlayer()
                        nuevoPlayer.setDataSource(ruta)
                        nuevoPlayer.prepare()

                        nuevoPlayer.setOnCompletionListener {
                            estado = "Reproducción finalizada"
                            reproduciendo = false
                            preparado = false
                            player?.release()
                            player = null
                        }

                        player = nuevoPlayer
                        preparado = true
                        reproduciendo = false
                        estado = "Preparado"
                    } catch (e: Exception) {
                        estado = "Error al preparar el audio"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !grabando
            ) {
                Text("Preparar audio")
            }

            Button(
                onClick = {
                    try {
                        val reproductor = player

                        if (reproductor == null) {
                            estado = "Primero debes preparar el audio"
                            return@Button
                        }

                        reproductor.start()
                        reproduciendo = true
                        estado = "Reproduciendo"
                    } catch (e: Exception) {
                        estado = "Error al reproducir"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = preparado && !grabando
            ) {
                Text("Reproducir")
            }

            Button(
                onClick = {
                    try {
                        player?.pause()
                        reproduciendo = false
                        estado = "Pausado"
                    } catch (e: Exception) {
                        estado = "Error al pausar"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = reproduciendo
            ) {
                Text("Pausar")
            }

            Button(
                onClick = {
                    try {
                        player?.stop()
                        player?.release()
                        player = null

                        preparado = false
                        reproduciendo = false
                        estado = "Detenido"
                    } catch (e: Exception) {
                        estado = "Error al detener reproducción"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = preparado || reproduciendo
            ) {
                Text("Detener reproducción")
            }

            Button(
                onClick = onVolver,
                modifier = Modifier.fillMaxWidth(),
                enabled = !grabando
            ) {
                Text("Volver")
            }
        }
    }
}

fun tienePermiso(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.RECORD_AUDIO
    ) == PackageManager.PERMISSION_GRANTED
}

fun crearRecorder(context: Context): MediaRecorder {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        MediaRecorder(context)
    } else {
        @Suppress("DEPRECATION")
        MediaRecorder()
    }
}
