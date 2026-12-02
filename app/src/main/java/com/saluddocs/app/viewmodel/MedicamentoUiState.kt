package com.saluddocs.app.viewmodel

import com.saluddocs.app.model.Medicamento

sealed interface MedicamentoUiState {

    object Cargando : MedicamentoUiState

    data class Datos(
        val medicamentos: List<Medicamento>
    ) : MedicamentoUiState

    data class Error(
        val mensaje: String
    ) : MedicamentoUiState
}
