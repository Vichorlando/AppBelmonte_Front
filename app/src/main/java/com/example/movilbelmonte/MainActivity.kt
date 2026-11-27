package com.example.movilbelmonte

import android.os.Bundle
import androidx.activity.ComponentActivity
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
        enableEdgeToEdge()

        val db = AppDatabase.getDatabase(applicationContext)

        val usuarioRepository = UsuarioRepository(db.usuarioDao())
        val comunaRepository = ComunaRepository(db.comunaDao())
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
                SolicitanteViewModel(solicitudRepository, comunaRepository)
            }
            val conductorViewModel: ConductorViewModel = viewModel {
                ConductorViewModel(conductorRepository, viajeRepository)
            }
            val adminViewModel: AdminViewModel = viewModel {
                AdminViewModel(
                    solicitudRepository = solicitudRepository,
                    viajeRepository = viajeRepository,
                    historialRepository = historialRepository,
                    conductorRepository = conductorRepository,
                    marcaRepository = marcaRepository,
                    modeloRepository = modeloRepository,
                    vehiculoRepository = vehiculoRepository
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