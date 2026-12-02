package com.example.movilbelmonte.view

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.ImageDecoder
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.zxing.BarcodeFormat
import com.google.zxing.BinaryBitmap
import com.google.zxing.DecodeHintType
import com.google.zxing.EncodeHintType
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.common.GlobalHistogramBinarizer
import com.google.zxing.common.HybridBinarizer
import com.google.zxing.qrcode.QRCodeReader
import com.google.zxing.qrcode.QRCodeWriter
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

fun generarBitmapQr(contenido: String, tamanoPx: Int = 640): Bitmap {
    val opciones = mapOf(
        EncodeHintType.CHARACTER_SET to "UTF-8",
        EncodeHintType.MARGIN to 1
    )
    val matriz = QRCodeWriter().encode(
        contenido,
        BarcodeFormat.QR_CODE,
        tamanoPx,
        tamanoPx,
        opciones
    )
    val pixeles = IntArray(tamanoPx * tamanoPx)
    for (y in 0 until tamanoPx) {
        val desplazamiento = y * tamanoPx
        for (x in 0 until tamanoPx) {
            pixeles[desplazamiento + x] = if (matriz.get(x, y)) Color.BLACK else Color.WHITE
        }
    }
    val bitmap = Bitmap.createBitmap(tamanoPx, tamanoPx, Bitmap.Config.ARGB_8888)
    bitmap.setPixels(pixeles, 0, tamanoPx, 0, 0, tamanoPx, tamanoPx)
    return bitmap
}

private fun decodificarQrDesdeImageProxy(imageProxy: ImageProxy): String? {
    val planoY = imageProxy.planes.firstOrNull() ?: return null
    val buffer = planoY.buffer
    buffer.rewind()

    val ancho = imageProxy.width
    val alto = imageProxy.height
    val rowStride = planoY.rowStride
    val pixelStride = planoY.pixelStride
    val datosY = ByteArray(ancho * alto)

    if (pixelStride == 1 && rowStride == ancho) {
        buffer.get(datosY, 0, ancho * alto)
    } else {
        val filaTemporal = ByteArray(rowStride)
        for (fila in 0 until alto) {
            val posicionFila = fila * rowStride
            if (posicionFila >= buffer.limit()) break
            buffer.position(posicionFila)
            val bytesALeer = minOf(rowStride, buffer.remaining())
            buffer.get(filaTemporal, 0, bytesALeer)
            if (pixelStride == 1) {
                System.arraycopy(filaTemporal, 0, datosY, fila * ancho, ancho)
            } else {
                for (col in 0 until ancho) {
                    val indiceOrigen = col * pixelStride
                    if (indiceOrigen < bytesALeer) {
                        datosY[fila * ancho + col] = filaTemporal[indiceOrigen]
                    }
                }
            }
        }
    }

    val fuente = PlanarYUVLuminanceSource(datosY, ancho, alto, 0, 0, ancho, alto, false)
    val hints = mapOf(
        DecodeHintType.TRY_HARDER to true,
        DecodeHintType.CHARACTER_SET to "UTF-8"
    )
    val lector = QRCodeReader()

    return try {
        lector.decode(BinaryBitmap(HybridBinarizer(fuente)), hints).text
    } catch (_: Exception) {
        try {
            lector.reset()
            lector.decode(BinaryBitmap(GlobalHistogramBinarizer(fuente)), hints).text
        } catch (_: Exception) {
            null
        }
    }
}

private fun decodificarQrDesdeUri(context: Context, uri: Uri): String? {
    return try {
        val fuenteImagen = ImageDecoder.createSource(context.contentResolver, uri)
        val bitmapOriginal = ImageDecoder.decodeBitmap(fuenteImagen) { decoder, info, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            val ladoMayor = maxOf(info.size.width, info.size.height)
            if (ladoMayor > 1200) {
                decoder.setTargetSampleSize(ladoMayor / 1200 + 1)
            }
        }
        val ancho = bitmapOriginal.width
        val alto = bitmapOriginal.height
        val pixeles = IntArray(ancho * alto)
        bitmapOriginal.getPixels(pixeles, 0, ancho, 0, 0, ancho, alto)

        val fuente = RGBLuminanceSource(ancho, alto, pixeles)
        val hints = mapOf(
            DecodeHintType.TRY_HARDER to true,
            DecodeHintType.CHARACTER_SET to "UTF-8"
        )
        val lector = QRCodeReader()

        try {
            lector.decode(BinaryBitmap(HybridBinarizer(fuente)), hints).text
        } catch (_: Exception) {
            lector.reset()
            lector.decode(BinaryBitmap(GlobalHistogramBinarizer(fuente)), hints).text
        }
    } catch (_: Exception) {
        null
    }
}

@Composable
fun DialogoQrViaje(
    viajeId: Long,
    onCerrar: () -> Unit
) {
    val qrBitmap = remember(viajeId) {
        generarBitmapQr(viajeId.toString())
    }

    Dialog(onDismissRequest = onCerrar) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Código QR del viaje",
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Muestra este código al conductor al subir al vehículo para confirmar tu recogida.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = androidx.compose.ui.graphics.Color.White,
                    modifier = Modifier.size(230.dp)
                ) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "QR del viaje $viajeId",
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp)
                    )
                }

                Text(
                    text = "ID de viaje: #$viajeId",
                    style = MaterialTheme.typography.labelLarge
                )

                Button(
                    onClick = onCerrar,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cerrar")
                }
            }
        }
    }
}

@Composable
fun VisorEscanerQrConductor(
    onQrDetectado: (String) -> Unit,
    onErrorLectura: (String) -> Unit,
    onSalir: () -> Unit
) {
    BackHandler {
        onSalir()
    }

    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var tienePermisoCamara by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val lanzadorPermiso = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        tienePermisoCamara = concedido
    }

    val selectorImagenQr = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val textoQr = decodificarQrDesdeUri(context, uri)
            if (textoQr != null) {
                onQrDetectado(textoQr)
            } else {
                onErrorLectura("No se detectó ningún código QR válido en la imagen seleccionada.")
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!tienePermisoCamara) {
            lanzadorPermiso.launch(Manifest.permission.CAMERA)
        }
    }

    val lecturaCompletada = remember { AtomicBoolean(false) }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Escanear QR del pasajero",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Apunta al código QR del pasajero para iniciar el viaje",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = onSalir,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Salir")
                }
            }
        }

        if (tienePermisoCamara) {
            val previewView = remember(context) {
                PreviewView(context).apply {
                    implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                }
            }

            DisposableEffect(lifecycleOwner, previewView) {
                val ejecutorAnalisis = Executors.newSingleThreadExecutor()
                val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

                cameraProviderFuture.addListener({
                    val cameraProvider = try {
                        cameraProviderFuture.get()
                    } catch (_: Exception) {
                        null
                    } ?: return@addListener

                    val vistaPrevia = Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }

                    val analisisImagen = ImageAnalysis.Builder()
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build()
                        .also { analisis ->
                            analisis.setAnalyzer(ejecutorAnalisis) { imageProxy ->
                                try {
                                    if (!lecturaCompletada.get()) {
                                        val resultado = decodificarQrDesdeImageProxy(imageProxy)
                                        if (resultado != null && lecturaCompletada.compareAndSet(false, true)) {
                                            ContextCompat.getMainExecutor(context).execute {
                                                onQrDetectado(resultado)
                                            }
                                        }
                                    }
                                } finally {
                                    imageProxy.close()
                                }
                            }
                        }

                    val selectorCamara = when {
                        cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) ->
                            CameraSelector.DEFAULT_BACK_CAMERA
                        cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) ->
                            CameraSelector.DEFAULT_FRONT_CAMERA
                        else -> null
                    }

                    if (selectorCamara != null) {
                        try {
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                selectorCamara,
                                vistaPrevia,
                                analisisImagen
                            )
                        } catch (_: Exception) {
                        }
                    }
                }, ContextCompat.getMainExecutor(context))

                onDispose {
                    try {
                        cameraProviderFuture.get().unbindAll()
                    } catch (_: Exception) {
                    }
                    ejecutorAnalisis.shutdown()
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                AndroidView(
                    factory = { previewView },
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Se requiere acceso a la cámara para escanear el código QR del pasajero.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { lanzadorPermiso.launch(Manifest.permission.CAMERA) },
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Conceder permiso de cámara")
                    }
                }
            }
        }

        OutlinedButton(
            onClick = {
                selectorImagenQr.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Leer QR desde imagen")
        }
    }
}
