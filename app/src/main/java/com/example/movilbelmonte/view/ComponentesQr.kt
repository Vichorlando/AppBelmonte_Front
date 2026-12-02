package com.example.movilbelmonte.view

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.Canvas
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
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.google.mlkit.vision.barcode.BarcodeScanner
import com.google.mlkit.vision.barcode.BarcodeScannerOptions
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.ZoomSuggestionOptions
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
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

@OptIn(ExperimentalGetImage::class)
private fun analizarFotogramaConMlKit(
    escaner: BarcodeScanner,
    imageProxy: ImageProxy,
    lecturaCompletada: AtomicBoolean,
    alDetectarQr: (String) -> Unit
) {
    if (lecturaCompletada.get()) {
        imageProxy.close()
        return
    }

    val mediaImage = imageProxy.image
    if (mediaImage == null) {
        imageProxy.close()
        return
    }

    val imagenEntrada = InputImage.fromMediaImage(
        mediaImage,
        imageProxy.imageInfo.rotationDegrees
    )

    escaner.process(imagenEntrada)
        .addOnSuccessListener { codigos ->
            val valorLeido = codigos
                .firstOrNull { !it.rawValue.isNullOrBlank() }
                ?.rawValue
            if (valorLeido != null && lecturaCompletada.compareAndSet(false, true)) {
                alDetectarQr(valorLeido)
            }
        }
        .addOnCompleteListener {
            imageProxy.close()
        }
}

private fun leerQrDeUriConMlKit(
    context: Context,
    uri: Uri,
    alDetectarQr: (String) -> Unit,
    alFallar: (String) -> Unit
) {
    val imagen = try {
        InputImage.fromFilePath(context, uri)
    } catch (_: Exception) {
        alFallar("No se pudo abrir la imagen seleccionada.")
        return
    }

    val opciones = BarcodeScannerOptions.Builder()
        .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
        .build()
    val escaner = BarcodeScanning.getClient(opciones)

    escaner.process(imagen)
        .addOnSuccessListener { codigos ->
            val texto = codigos.firstOrNull { !it.rawValue.isNullOrBlank() }?.rawValue
            if (texto != null) {
                alDetectarQr(texto)
            } else {
                alFallar("No se detectó ningún código QR válido en la imagen seleccionada.")
            }
        }
        .addOnFailureListener {
            alFallar("Error al analizar el código QR con ML Kit.")
        }
        .addOnCompleteListener {
            escaner.close()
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
private fun RecuadroGuiaQr(
    modifier: Modifier = Modifier
) {
    val colorEsquina = MaterialTheme.colorScheme.primary
    val colorBordeGuia = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.85f)
    val colorMascaraExterior = androidx.compose.ui.graphics.Color.Black.copy(alpha = 0.48f)

    Canvas(modifier = modifier.fillMaxSize()) {
        val lado = minOf(size.width, size.height) * 0.66f
        val izq = (size.width - lado) / 2f
        val arr = (size.height - lado) / 2f
        val der = izq + lado
        val aba = arr + lado
        val radio = 18.dp.toPx()

        val rutaExterior = Path().apply {
            addRect(Rect(0f, 0f, size.width, size.height))
        }
        val rutaVentana = Path().apply {
            addRoundRect(
                RoundRect(
                    rect = Rect(izq, arr, der, aba),
                    cornerRadius = CornerRadius(radio, radio)
                )
            )
        }
        val mascaraConHueco = Path.combine(
            PathOperation.Difference,
            rutaExterior,
            rutaVentana
        )

        drawPath(
            path = mascaraConHueco,
            color = colorMascaraExterior
        )

        drawRoundRect(
            color = colorBordeGuia,
            topLeft = Offset(izq, arr),
            size = Size(lado, lado),
            cornerRadius = CornerRadius(radio, radio),
            style = Stroke(width = 1.5.dp.toPx())
        )

        val largoEsquina = 34.dp.toPx()
        val grosorEsquina = 5.dp.toPx()

        drawLine(
            color = colorEsquina,
            start = Offset(izq, arr + largoEsquina),
            end = Offset(izq, arr),
            strokeWidth = grosorEsquina,
            cap = StrokeCap.Round
        )
        drawLine(
            color = colorEsquina,
            start = Offset(izq, arr),
            end = Offset(izq + largoEsquina, arr),
            strokeWidth = grosorEsquina,
            cap = StrokeCap.Round
        )

        drawLine(
            color = colorEsquina,
            start = Offset(der - largoEsquina, arr),
            end = Offset(der, arr),
            strokeWidth = grosorEsquina,
            cap = StrokeCap.Round
        )
        drawLine(
            color = colorEsquina,
            start = Offset(der, arr),
            end = Offset(der, arr + largoEsquina),
            strokeWidth = grosorEsquina,
            cap = StrokeCap.Round
        )

        drawLine(
            color = colorEsquina,
            start = Offset(izq, aba - largoEsquina),
            end = Offset(izq, aba),
            strokeWidth = grosorEsquina,
            cap = StrokeCap.Round
        )
        drawLine(
            color = colorEsquina,
            start = Offset(izq, aba),
            end = Offset(izq + largoEsquina, aba),
            strokeWidth = grosorEsquina,
            cap = StrokeCap.Round
        )

        drawLine(
            color = colorEsquina,
            start = Offset(der - largoEsquina, aba),
            end = Offset(der, aba),
            strokeWidth = grosorEsquina,
            cap = StrokeCap.Round
        )
        drawLine(
            color = colorEsquina,
            start = Offset(der, aba - largoEsquina),
            end = Offset(der, aba),
            strokeWidth = grosorEsquina,
            cap = StrokeCap.Round
        )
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

    var indiceCamaraSeleccionada by remember { mutableIntStateOf(0) }
    var cantidadCamarasDisponibles by remember { mutableIntStateOf(1) }
    var cicloSuperficie by remember { mutableIntStateOf(0) }

    val lanzadorPermiso = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        tienePermisoCamara = concedido
    }

    val lecturaCompletada = remember { AtomicBoolean(false) }

    val selectorImagenQr = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            leerQrDeUriConMlKit(
                context = context,
                uri = uri,
                alDetectarQr = { texto ->
                    if (lecturaCompletada.compareAndSet(false, true)) {
                        onQrDetectado(texto)
                    }
                },
                alFallar = onErrorLectura
            )
        } else {
            cicloSuperficie++
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observador = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_RESUME) {
                tienePermisoCamara = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observador)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observador)
        }
    }

    LaunchedEffect(Unit) {
        if (!tienePermisoCamara) {
            lanzadorPermiso.launch(Manifest.permission.CAMERA)
        }
    }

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
                        text = "Centra el código QR dentro del recuadro para iniciar el viaje",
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
            val claveVista = indiceCamaraSeleccionada * 1000 + cicloSuperficie

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                key(claveVista) {
                    val previewView = remember {
                        PreviewView(context).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                    }

                    DisposableEffect(lifecycleOwner, previewView) {
                        val ejecutorAnalisis = Executors.newSingleThreadExecutor()
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
                        var camaraActiva: Camera? = null

                        val opcionesMlKit = BarcodeScannerOptions.Builder()
                            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
                            .setZoomSuggestionOptions(
                                ZoomSuggestionOptions.Builder { zoomSugerido ->
                                    val camara = camaraActiva ?: return@Builder false
                                    val zoomMaximo =
                                        camara.cameraInfo.zoomState.value?.maxZoomRatio ?: 1f
                                    camara.cameraControl.setZoomRatio(
                                        zoomSugerido.coerceAtMost(zoomMaximo)
                                    )
                                    true
                                }.build()
                            )
                            .build()

                        val escanerMlKit = BarcodeScanning.getClient(opcionesMlKit)

                        cameraProviderFuture.addListener({
                            val cameraProvider = try {
                                cameraProviderFuture.get()
                            } catch (_: Exception) {
                                null
                            } ?: return@addListener

                            val camaras = cameraProvider.availableCameraInfos
                            if (camaras.isEmpty()) return@addListener
                            cantidadCamarasDisponibles = camaras.size

                            val indiceSeguro = indiceCamaraSeleccionada % camaras.size
                            val infoObjetivo = camaras[indiceSeguro]
                            val selectorCamara = CameraSelector.Builder()
                                .addCameraFilter { disponibles ->
                                    val filtrada = disponibles.filter { it == infoObjetivo }
                                    filtrada.ifEmpty { disponibles }
                                }
                                .build()

                            val vistaPrevia = Preview.Builder().build().also {
                                it.surfaceProvider = previewView.surfaceProvider
                            }

                            val selectorResolucion = ResolutionSelector.Builder()
                                .setResolutionStrategy(
                                    ResolutionStrategy(
                                        android.util.Size(1280, 720),
                                        ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                                    )
                                )
                                .build()

                            val analisisImagen = ImageAnalysis.Builder()
                                .setResolutionSelector(selectorResolucion)
                                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                .build()
                                .also { analisis ->
                                    analisis.setAnalyzer(ejecutorAnalisis) { imageProxy ->
                                        analizarFotogramaConMlKit(
                                            escaner = escanerMlKit,
                                            imageProxy = imageProxy,
                                            lecturaCompletada = lecturaCompletada,
                                            alDetectarQr = { resultado ->
                                                ContextCompat.getMainExecutor(context).execute {
                                                    onQrDetectado(resultado)
                                                }
                                            }
                                        )
                                    }
                                }

                            try {
                                cameraProvider.unbindAll()
                                camaraActiva = cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    selectorCamara,
                                    vistaPrevia,
                                    analisisImagen
                                )
                            } catch (_: Exception) {
                            }
                        }, ContextCompat.getMainExecutor(context))

                        onDispose {
                            try {
                                cameraProviderFuture.get().unbindAll()
                            } catch (_: Exception) {
                            }
                            escanerMlKit.close()
                            ejecutorAnalisis.shutdown()
                        }
                    }

                    AndroidView(
                        factory = { previewView },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                RecuadroGuiaQr(
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 16.dp)
                ) {
                    Text(
                        text = "Ubica el QR dentro del recuadro",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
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

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (tienePermisoCamara && cantidadCamarasDisponibles > 1) {
                val numeroActual = (indiceCamaraSeleccionada % cantidadCamarasDisponibles) + 1
                OutlinedButton(
                    onClick = {
                        indiceCamaraSeleccionada =
                            (indiceCamaraSeleccionada + 1) % cantidadCamarasDisponibles
                    },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cambiar cámara ($numeroActual/$cantidadCamarasDisponibles)")
                }
            }

            OutlinedButton(
                onClick = {
                    selectorImagenQr.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text("Leer QR desde imagen")
            }
        }
    }
}
