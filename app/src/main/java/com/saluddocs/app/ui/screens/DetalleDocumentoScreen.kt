package com.saluddocs.app.ui.screens

import android.content.Intent
import androidx.core.content.FileProvider
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.saluddocs.app.repository.UsuarioRepository
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale

private val AzulDetalle = Color(0xFF1769AA)
private val AzulClaroDetalle = Color(0xFFE4F1FF)
private val FondoDetalle = Color(0xFFF5F8FC)
private val TextoDetalle = Color(0xFF203248)
private val TextoSecundarioDetalle = Color(0xFF64748B)

@Composable
fun DetalleDocumentoScreen(
    documento: Map<String, Any>,
    onVolver: () -> Unit
) {

    val context = LocalContext.current

    val nombre = documento["nombre"] as? String ?: "Sin nombre"
    val tipo = documento["tipo"] as? String ?: "Sin tipo"
    val estado = documento["estado"] as? String ?: "Sin estado"
    val fecha = documento["fechaCarga"] as? Timestamp
    val fechaRevision = documento["fechaRevision"] as? Timestamp
    val revisadoPor = documento["revisadoPor"] as? String

    val archivoLocal = documento["archivoLocal"] as? String
    val propietario = documento["usuarioId"] as? String

    val usuarioId = FirebaseAuth.getInstance()
        .currentUser?.uid

    var mensajeArchivo by remember {
        mutableStateOf("")
    }

    // Buscar el PDF guardado en el dispositivo
    val archivoPdf = if (
        usuarioId != null &&
        propietario == usuarioId &&
        archivoLocal != null &&
        archivoLocal.matches(
            Regex("[0-9a-fA-F-]{36}\\.pdf")
        )
    ) {
        File(
            context.filesDir,
            "documentos/$usuarioId/$archivoLocal"
        )
    } else {
        null
    }

    val archivoDisponible =
        archivoPdf?.isFile == true &&
                archivoPdf.length() > 0

    var nombreAdministrador by remember(revisadoPor) {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(revisadoPor) {
        if (!revisadoPor.isNullOrBlank()) {
            UsuarioRepository().obtenerNombreAdministrador(
                revisadoPor
            ) { nombreObtenido, _ ->
                nombreAdministrador = nombreObtenido
            }
        }
    }

    val fechaTexto = if (fecha != null) {
        SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale.getDefault()
        ).format(fecha.toDate())
    } else {
        "Sin fecha"
    }

    val fechaRevisionTexto = fechaRevision?.let {
        SimpleDateFormat(
            "dd/MM/yyyy HH:mm",
            Locale.getDefault()
        ).format(it.toDate())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FondoDetalle)
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {

            // Encabezado
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(
                    containerColor = AzulDetalle
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )

                        Text(
                            text = "Detalle del documento",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }

                    Text(
                        text = "Consulta la información y el estado de revisión.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFFD9EDFF)
                    )
                }
            }

            // Información del documento
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = 3.dp
                )
            ) {

                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {

                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .background(
                                    AzulClaroDetalle,
                                    RoundedCornerShape(16.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null,
                                tint = AzulDetalle,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {

                            Text(
                                text = nombre,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = TextoDetalle,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = "Tipo: $tipo",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextoSecundarioDetalle
                            )
                        }
                    }

                    HorizontalDivider(
                        color = Color(0xFFE2E8F0)
                    )

                    CampoDetalle(
                        titulo = "Fecha de registro",
                        valor = fechaTexto
                    )

                    // Estado del documento
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {

                        Text(
                            text = "Estado del documento",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextoSecundarioDetalle
                        )

                        EstadoDocumento(estado = estado)
                    }

                    // Historial de revisión
                    if (
                        fechaRevisionTexto != null ||
                        !revisadoPor.isNullOrBlank()
                    ) {

                        HorizontalDivider(
                            color = Color(0xFFE2E8F0)
                        )

                        Text(
                            text = "Información de revisión",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextoDetalle
                        )

                        if (fechaRevisionTexto != null) {

                            CampoDetalle(
                                titulo = "Fecha de revisión",
                                valor = fechaRevisionTexto
                            )
                        }

                        if (!revisadoPor.isNullOrBlank()) {

                            CampoDetalle(
                                titulo = "Revisado por",
                                valor = nombreAdministrador
                                    ?: "Administrador"
                            )
                        }
                    }

                    HorizontalDivider(
                        color = Color(0xFFE2E8F0)
                    )

                    // Archivo PDF
                    if (archivoDisponible) {

                        Surface(
                            color = AzulClaroDetalle,
                            shape = RoundedCornerShape(14.dp)
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {

                                Icon(
                                    imageVector = Icons.Default.Description,
                                    contentDescription = null,
                                    tint = AzulDetalle
                                )

                                Text(
                                    text = "Archivo PDF disponible",
                                    color = AzulDetalle,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        // Abrir PDF
                        Button(
                            onClick = {

                                try {

                                    val uri = FileProvider.getUriForFile(
                                        context,
                                        "${context.packageName}.files",
                                        requireNotNull(archivoPdf)
                                    )

                                    val intent = Intent(
                                        Intent.ACTION_VIEW
                                    ).apply {

                                        setDataAndType(
                                            uri,
                                            "application/pdf"
                                        )

                                        addFlags(
                                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                                        )
                                    }

                                    context.startActivity(intent)

                                    mensajeArchivo = ""

                                } catch (e: Exception) {

                                    mensajeArchivo =
                                        "No se pudo abrir el PDF. Comprueba que tienes un lector PDF instalado."
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = AzulDetalle
                            )
                        ) {

                            Icon(
                                imageVector = Icons.Default.Description,
                                contentDescription = null
                            )

                            Spacer(
                                modifier = Modifier.width(8.dp)
                            )

                            Text("Abrir documento PDF")
                        }

                    } else {

                        Surface(
                            color = Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(14.dp)
                        ) {

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {

                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = TextoSecundarioDetalle
                                )

                                Text(
                                    text = "Archivo PDF no disponible en este dispositivo",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextoSecundarioDetalle
                                )
                            }
                        }
                    }

                    if (mensajeArchivo.isNotBlank()) {

                        Text(
                            text = mensajeArchivo,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }

        // Volver a Mis documentos
        OutlinedButton(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = AzulDetalle
            )
        ) {

            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("Volver a Mis documentos")
        }
    }
}

@Composable
private fun CampoDetalle(
    titulo: String,
    valor: String
) {

    Column(
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {

        Text(
            text = titulo,
            style = MaterialTheme.typography.labelMedium,
            color = TextoSecundarioDetalle
        )

        Text(
            text = valor,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = TextoDetalle
        )
    }
}