package com.saluddocs.app.repository

import com.saluddocs.app.model.Medicamento
import com.saluddocs.app.network.ApiService
import com.saluddocs.app.network.RetrofitClient

class MedicamentoRepository(
    private val apiService: ApiService = RetrofitClient.apiService
) {

    suspend fun obtenerMedicamentos(): List<Medicamento> {
        return apiService.obtenerMedicamentos(10).results
    }
}
