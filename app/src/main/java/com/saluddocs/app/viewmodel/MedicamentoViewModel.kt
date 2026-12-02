package com.saluddocs.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.saluddocs.app.repository.MedicamentoRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MedicamentoViewModel : ViewModel() {

    private val repository = MedicamentoRepository()

    private val _uiState =
        MutableStateFlow<MedicamentoUiState>(
            MedicamentoUiState.Cargando
        )

    val uiState: StateFlow<MedicamentoUiState> =
        _uiState.asStateFlow()

    init {
        cargarMedicamentos()
    }

    fun cargarMedicamentos() {

        viewModelScope.launch {

            _uiState.value = MedicamentoUiState.Cargando

            try {

                val medicamentos =
                    repository.obtenerMedicamentos()

                _uiState.value =
                    MedicamentoUiState.Datos(medicamentos)

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                _uiState.value = MedicamentoUiState.Error(
                    "No se pudieron cargar los medicamentos."
                )
            }
        }
    }
}
