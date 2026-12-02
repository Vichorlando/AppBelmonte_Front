package com.example.movilbelmonte.view

import android.annotation.SuppressLint
import android.content.Context
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import java.io.File
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker

@Composable
fun MiniMapaUsuario(
    onAbrirMapaCompleto: () -> Unit,
    onQuieroIrAlla: (Double, Double) -> Unit,
    onPuntoDePartida: (Double, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mapa interactivo",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Mantén presionado un punto",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = onAbrirMapaCompleto,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "Abrir mapa",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }

            VisorMapaOsm(
                zoomInicial = 13.5,
                onQuieroIrAlla = onQuieroIrAlla,
                onPuntoDePartida = onPuntoDePartida,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
        }
    }
}

@Composable
fun MapaCompletoUsuario(
    onCerrarMapa: () -> Unit,
    onQuieroIrAlla: (Double, Double) -> Unit,
    onPuntoDePartida: (Double, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler {
        onCerrarMapa()
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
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
                        text = "Mapa ampliado",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = "Mantén presionado para elegir inicio o destino",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedButton(
                    onClick = onCerrarMapa,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Salir")
                }
            }
        }

        VisorMapaOsm(
            zoomInicial = 14.0,
            onQuieroIrAlla = { lat, lon ->
                onCerrarMapa()
                onQuieroIrAlla(lat, lon)
            },
            onPuntoDePartida = { lat, lon ->
                onCerrarMapa()
                onPuntoDePartida(lat, lon)
            },
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(14.dp))
        )
    }
}

@SuppressLint("ClickableViewAccessibility")
@Composable
private fun VisorMapaOsm(
    zoomInicial: Double,
    onQuieroIrAlla: (Double, Double) -> Unit,
    onPuntoDePartida: (Double, Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var puntoPresionado by remember { mutableStateOf<GeoPoint?>(null) }
    var mostrarMenu by remember { mutableStateOf(false) }

    val mapView = remember(context) {
        val prefs = context.getSharedPreferences("osmdroid_belmonte", Context.MODE_PRIVATE)
        val config = Configuration.getInstance()
        config.load(context, prefs)
        config.userAgentValue = "MovilBelmonte/1.0"
        config.osmdroidTileCache = File(context.cacheDir, "osm_tiles_v3")

        val fuenteMapa = XYTileSource(
            "OpenStreetMapMirror",
            0,
            19,
            256,
            ".png",
            arrayOf(
                "https://a.tile.openstreetmap.fr/osmfr/",
                "https://b.tile.openstreetmap.fr/osmfr/",
                "https://tile.openstreetmap.de/"
            )
        )

        MapView(context).apply {
            setTileSource(fuenteMapa)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            controller.setZoom(zoomInicial)
            controller.setCenter(GeoPoint(-33.4489, -70.6693))
            setOnTouchListener { vista, _ ->
                vista.parent?.requestDisallowInterceptTouchEvent(true)
                false
            }
        }
    }

    val marcador = remember(mapView) {
        Marker(mapView).apply {
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            infoWindow = null
        }
    }

    DisposableEffect(mapView) {
        val receptorEventos = object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint?): Boolean = false

            override fun longPressHelper(p: GeoPoint?): Boolean {
                if (p == null) return false
                marcador.position = p
                if (!mapView.overlays.contains(marcador)) {
                    mapView.overlays.add(marcador)
                }
                mapView.invalidate()
                puntoPresionado = p
                mostrarMenu = true
                return true
            }
        }

        val capaEventos = MapEventsOverlay(receptorEventos)
        mapView.overlays.add(0, capaEventos)
        mapView.onResume()

        onDispose {
            mapView.overlays.remove(capaEventos)
            mapView.onPause()
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier
    )

    val punto = puntoPresionado
    if (mostrarMenu && punto != null) {
        Dialog(onDismissRequest = { mostrarMenu = false }) {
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
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Ubicación seleccionada",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Selecciona cómo usar este punto en tu solicitud",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = {
                            mostrarMenu = false
                            onQuieroIrAlla(punto.latitude, punto.longitude)
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Quiero ir allá")
                    }

                    OutlinedButton(
                        onClick = {
                            mostrarMenu = false
                            onPuntoDePartida(punto.latitude, punto.longitude)
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Punto de partida")
                    }
                }
            }
        }
    }
}
