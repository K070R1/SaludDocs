package com.saluddocs.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.saluddocs.app.viewmodel.MedicamentoViewModel
import com.saluddocs.app.viewmodel.MedicamentoUiState

@Composable
fun MedicamentosScreen(
    onVolver: () -> Unit,
    viewModel: MedicamentoViewModel = viewModel()
) {
    val estado by viewModel.uiState.collectAsState()

    val azul = Color(0xFF1769AA)
    val fondo = Color(0xFFF5F8FC)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(fondo)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onVolver) {
                Icon(
                    imageVector =
                        Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Volver",
                    tint = azul
                )
            }

            Text(
                text = "Medicamentos",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = azul
            )
        }

        Text(
            text = "Información obtenida desde openFDA.",
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = "Consulta informativa. No reemplaza la orientación médica.",
            style = MaterialTheme.typography.bodySmall,
            color = Color.DarkGray
        )

        when (val resultado = estado) {

            MedicamentoUiState.Cargando -> {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(
                            color = azul
                        )

                        Text("Cargando medicamentos...")
                    }
                }
            }

            is MedicamentoUiState.Datos -> {

                Text(
                    text = "Resultados: ${resultado.medicamentos.size}",
                    fontWeight = FontWeight.Bold,
                    color = azul
                )

                Button(
                    onClick = {
                        viewModel.cargarMedicamentos()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = azul
                    )
                ) {
                    Text("Actualizar")
                }

                if (resultado.medicamentos.isEmpty()) {
                    Text("No se encontraron medicamentos.")
                }

                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {
                    items(resultado.medicamentos) { medicamento ->

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation =
                                CardDefaults.cardElevation(
                                    defaultElevation = 3.dp
                                )
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                Text(
                                    text = medicamento.openfda
                                        ?.brand_name
                                        ?.firstOrNull()
                                        ?: "Nombre no disponible",
                                    style = MaterialTheme
                                        .typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = azul
                                )

                                Text(
                                    text = "Nombre genérico: " +
                                            (medicamento.openfda
                                                ?.generic_name
                                                ?.firstOrNull()
                                                ?: "No disponible")
                                )

                                Text(
                                    text = "Fabricante: " +
                                            (medicamento.openfda
                                                ?.manufacturer_name
                                                ?.firstOrNull()
                                                ?: "No disponible")
                                )
                            }
                        }
                    }
                }
            }

            is MedicamentoUiState.Error -> {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFE9E9)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = resultado.mensaje,
                            color = Color(0xFFB3261E)
                        )

                        Button(
                            onClick = {
                                viewModel.cargarMedicamentos()
                            }
                        ) {
                            Text("Reintentar")
                        }
                    }
                }
            }
        }
    }
}
