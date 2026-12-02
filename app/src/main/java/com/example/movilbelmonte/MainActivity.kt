package com.example.movilbelmonte

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.movilbelmonte.dao.AppDatabase
import com.example.movilbelmonte.repository.ComunaRepository
import com.example.movilbelmonte.repository.ConductorRepository
import com.example.movilbelmonte.repository.DireccionRepository
import com.example.movilbelmonte.repository.HistorialEstadoRepository
import com.example.movilbelmonte.repository.MarcaRepository
import com.example.movilbelmonte.repository.ModeloVehiculoRepository
import com.example.movilbelmonte.repository.SolicitudTrasladoRepository
import com.example.movilbelmonte.repository.UsuarioRepository
import com.example.movilbelmonte.repository.VehiculoRepository
import com.example.movilbelmonte.repository.ViajeRepository
import com.example.movilbelmonte.ui.theme.MovilBelmonteTheme
import com.example.movilbelmonte.view.AppNavigation
import com.example.movilbelmonte.viewmodel.AdminViewModel
import com.example.movilbelmonte.viewmodel.AuthViewModel
import com.example.movilbelmonte.viewmodel.ConductorViewModel
import com.example.movilbelmonte.viewmodel.SolicitanteViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )

        val db = AppDatabase.getDatabase(applicationContext)

        val usuarioRepository = UsuarioRepository(db.usuarioDao())
        val comunaRepository = ComunaRepository(db.comunaDao())
        val direccionRepository = DireccionRepository(db.direccionDao())
        val solicitudRepository = SolicitudTrasladoRepository(
            solicitudDao = db.solicitudTrasladoDao(),
            pasajeroDao = db.pasajeroDao(),
            direccionDao = db.direccionDao()
        )
        val conductorRepository = ConductorRepository(db.conductorDao())
        val viajeRepository = ViajeRepository(
            viajeDao = db.viajeDao(),
            solicitudRepository = solicitudRepository
        )
        val historialRepository = HistorialEstadoRepository(db.historialEstadoDao())
        val marcaRepository = MarcaRepository(db.marcaDao())
        val modeloRepository = ModeloVehiculoRepository(db.modeloVehiculoDao())
        val vehiculoRepository = VehiculoRepository(db.vehiculoDao())

        setContent {
            val authViewModel: AuthViewModel = viewModel {
                AuthViewModel(usuarioRepository)
            }
            val solicitanteViewModel: SolicitanteViewModel = viewModel {
                SolicitanteViewModel(
                    solicitudRepository = solicitudRepository,
                    comunaRepository = comunaRepository,
                    direccionRepository = direccionRepository,
                    usuarioRepository = usuarioRepository
                )
            }
            val conductorViewModel: ConductorViewModel = viewModel {
                ConductorViewModel(
                    conductorRepository = conductorRepository,
                    viajeRepository = viajeRepository,
                    solicitudRepository = solicitudRepository
                )
            }
            val adminViewModel: AdminViewModel = viewModel {
                AdminViewModel(
                    solicitudRepository = solicitudRepository,
                    viajeRepository = viajeRepository,
                    historialRepository = historialRepository,
                    conductorRepository = conductorRepository,
                    usuarioRepository = usuarioRepository,
                    marcaRepository = marcaRepository,
                    modeloRepository = modeloRepository,
                    vehiculoRepository = vehiculoRepository,
                    adminPrefs = getSharedPreferences("admin_belmonte_prefs", MODE_PRIVATE)
                )
            }

            MovilBelmonteTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavigation(
                        authViewModel = authViewModel,
                        solicitanteViewModel = solicitanteViewModel,
                        conductorViewModel = conductorViewModel,
                        adminViewModel = adminViewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}