package com.saluddocs.app.model

import com.google.gson.annotations.SerializedName

data class MedicamentoResponse(
    @SerializedName("results")
    val results: List<Medicamento>
)

data class Medicamento(
    @SerializedName("id")
    val id: String,

    @SerializedName("openfda")
    val openfda: InformacionMedicamento?
)

data class InformacionMedicamento(
    @SerializedName("brand_name")
    val brand_name: List<String>?,

    @SerializedName("generic_name")
    val generic_name: List<String>?,

    @SerializedName("manufacturer_name")
    val manufacturer_name: List<String>?
)


