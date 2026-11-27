package com.example.movilbelmonte.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.movilbelmonte.model.LoginResponse
import com.example.movilbelmonte.model.RegistroRequest
import com.example.movilbelmonte.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AuthUiState(
    val cargando: Boolean = false,
    val modoRegistro: Boolean = false,
    val rolSeleccionadoId: Long = 2L,
    val sesionActual: LoginResponse? = null,
    val mensajeExito: String? = null,
    val mensajeError: String? = null
)

class AuthViewModel(
    private val usuarioRepository: UsuarioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun irARegistro() {
        _uiState.value = _uiState.value.copy(
            modoRegistro = true,
            mensajeError = null,
            mensajeExito = null
        )
    }

    fun volverALogin() {
        _uiState.value = _uiState.value.copy(
            modoRegistro = false,
            mensajeError = null,
            mensajeExito = null
        )
    }

    fun seleccionarRol(rolId: Long) {
        if (rolId == 2L || rolId == 3L) {
            _uiState.value = _uiState.value.copy(
                rolSeleccionadoId = rolId,
                mensajeError = null
            )
        }
    }

    fun iniciarSesion(correo: String, contrasena: String) {
        if (correo.isBlank() || contrasena.isBlank()) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "Ingresa correo y contraseña."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = usuarioRepository.login(correo.trim(), contrasena)
            val sesion = resultado.getOrNull()

            if (sesion != null) {
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    sesionActual = sesion
                )
            } else {
                val error = resultado.exceptionOrNull()?.message ?: "Error al iniciar sesión."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }

    fun registrar(
        nombre: String,
        correo: String,
        contrasena: String,
        telefono: String
    ) {
        if (nombre.isBlank() || correo.isBlank() || contrasena.isBlank()) {
            _uiState.value = _uiState.value.copy(
                mensajeError = "Nombre, correo y contraseña son obligatorios."
            )
            return
        }

        val solicitud = RegistroRequest(
            nombre = nombre.trim(),
            correo = correo.trim(),
            contrasena = contrasena,
            telefono = if (telefono.isBlank()) null else telefono.trim(),
            rolId = _uiState.value.rolSeleccionadoId
        )

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                cargando = true,
                mensajeError = null,
                mensajeExito = null
            )

            val resultado = usuarioRepository.registrar(solicitud)

            if (resultado.isSuccess) {
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    modoRegistro = false,
                    mensajeExito = "Cuenta creada correctamente. Ya puedes iniciar sesión."
                )
            } else {
                val error = resultado.exceptionOrNull()?.message ?: "No se pudo completar el registro."
                _uiState.value = _uiState.value.copy(
                    cargando = false,
                    mensajeError = error
                )
            }
        }
    }

    fun cerrarSesion() {
        _uiState.value = AuthUiState()
    }
}