package com.saluddocs.app.network

import com.saluddocs.app.model.MedicamentoResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {

    @GET("drug/label.json")
    suspend fun obtenerMedicamentos(
        @Query("limit") limite: Int = 10
    ): MedicamentoResponse
}


