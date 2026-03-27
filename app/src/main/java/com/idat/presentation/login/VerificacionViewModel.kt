package com.idat.presentation.login

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

private fun generarCodigo(): String = (100000..999999).random().toString()

@HiltViewModel
class VerificacionViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val email: String = savedStateHandle.get<String>("email")
        ?: auth.currentUser?.email
        ?: ""

    private var codigoGenerado: String = generarCodigo()

    /** Expuesto solo para mostrarlo en pantalla (simulando envío al correo) */
    private val _codigoVerificacion = MutableStateFlow(codigoGenerado)
    val codigoVerificacion: StateFlow<String> = _codigoVerificacion

    fun reenviarCodigo() {
        codigoGenerado = generarCodigo()
        _codigoVerificacion.value = codigoGenerado
        _errorMessage.value = null
    }

    private val _verificacionExitosa = MutableStateFlow(false)
    val verificacionExitosa: StateFlow<Boolean> = _verificacionExitosa

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage

    fun verificarCodigo(codigoIngresado: String) {
        if (codigoIngresado.isBlank()) {
            _errorMessage.value = "Por favor, ingresa el código de verificación."
            return
        }
        if (codigoIngresado.trim() == codigoGenerado) {
            _verificacionExitosa.value = true
        } else {
            _errorMessage.value = "Código incorrecto. Por favor, inténtalo de nuevo."
        }
    }

    fun limpiarError() {
        _errorMessage.value = null
    }
}
