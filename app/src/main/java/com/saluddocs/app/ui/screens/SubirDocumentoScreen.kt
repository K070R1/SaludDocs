package com.saluddocs.app.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.google.firebase.auth.FirebaseAuth
import com.saluddocs.app.repository.DocumentoRepository
import java.io.File
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch

@Composable
fun SubirDocumentoScreen(onVolver: () -> Unit) {

    val context = LocalContext.current
    val repository = remember { DocumentoRepository() }
    val scope = rememberCoroutineScope()

    var captura by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var foto by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var pdf by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var nombre by rememberSaveable {
        mutableStateOf("")
    }

    var mensaje by rememberSaveable {
        mutableStateOf("")
    }

    var guardando by remember {
        mutableStateOf(false)
    }

    var vistaPrevia by remember {
        mutableStateOf<Bitmap?>(null)
    }

    // Cargar vista previa de la fotografía
    LaunchedEffect(foto) {
        vistaPrevia = foto?.let { ruta ->
            withContext(Dispatchers.IO) {
                runCatching {
                    leerFoto(File(ruta))
                }.getOrNull()
            }
        }
    }

    // Abrir cámara del dispositivo
    val camara = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { resultado ->

        val ruta = captura
        captura = null

        if (
            resultado &&
            ruta != null &&
            File(ruta).length() > 0
        ) {
            foto?.let { File(it).delete() }

            foto = ruta
            pdf = null
            nombre = "Documento_${System.currentTimeMillis()}.pdf"
            mensaje = "Fotografía capturada correctamente"

        } else {
            ruta?.let { File(it).delete() }
            mensaje = "Captura cancelada"
        }
    }

    // Seleccionar un PDF existente
    val selector = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->

        if (uri != null) {
            try {
                context.contentResolver
                    .takePersistableUriPermission(
                        uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )

                nombre = context.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null
                )?.use {
                    if (it.moveToFirst()) {
                        it.getString(0)
                    } else {
                        null
                    }
                } ?: "Documento.pdf"

                foto?.let { File(it).delete() }

                foto = null
                pdf = uri.toString()
                mensaje = "PDF seleccionado correctamente"

            } catch (e: Exception) {
                mensaje = "No se pudo seleccionar el PDF"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F8FC))
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1769AA)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Text(
                    text = "Subir documento",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Selecciona un PDF o fotografía un documento",
                    color = Color.White
                )
            }
        }

        // Botón para abrir la cámara
        Button(
            onClick = {
                try {
                    val carpeta = File(
                        context.cacheDir,
                        "capturas"
                    ).apply {
                        mkdirs()
                    }

                    val archivo = File.createTempFile(
                        "foto_",
                        ".jpg",
                        carpeta
                    )

                    captura = archivo.absolutePath

                    val uri = FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.files",
                        archivo
                    )

                    camara.launch(uri)

                } catch (e: Exception) {
                    captura?.let { File(it).delete() }
                    captura = null
                    mensaje = "No se pudo abrir la cámara"
                }
            },
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF1769AA)
            )
        ) {
            Text(
                if (foto == null) {
                    "Tomar fotografía"
                } else {
                    "Repetir fotografía"
                }
            )
        }

        // Botón para seleccionar PDF
        OutlinedButton(
            onClick = {
                selector.launch(arrayOf("application/pdf"))
            },
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Seleccionar PDF")
        }

        // Mostrar fotografía capturada
        vistaPrevia?.let { imagen ->

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp)
                ) {

                    Text(
                        text = "Vista previa",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Image(
                        bitmap = imagen.asImageBitmap(),
                        contentDescription = "Fotografía del documento",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                    )
                }
            }
        }

        if (foto != null || pdf != null) {

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = {
                    Text("Nombre del documento")
                },
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Guardar documento
            Button(
                onClick = {

                    val uid = FirebaseAuth
                        .getInstance()
                        .currentUser?.uid

                    if (uid == null || nombre.isBlank()) {

                        mensaje = "Inicia sesión e ingresa un nombre"

                    } else {

                        guardando = true

                        val id = UUID.randomUUID()
                            .toString() + ".pdf"

                        val carpeta = File(
                            context.filesDir,
                            "documentos/$uid"
                        ).apply {
                            mkdirs()
                        }

                        val destino = File(carpeta, id)

                        val rutaFoto = foto
                        val uriPdf = pdf

                        val nombreFinal = nombre.trim().let {
                            if (it.endsWith(".pdf", true)) {
                                it
                            } else {
                                "$it.pdf"
                            }
                        }

                        scope.launch {

                            try {

                                withContext(Dispatchers.IO) {

                                    if (rutaFoto != null) {

                                        crearPdf(
                                            File(rutaFoto),
                                            destino
                                        )

                                    } else {

                                        context.contentResolver
                                            .openInputStream(
                                                Uri.parse(
                                                    requireNotNull(uriPdf)
                                                )
                                            )?.use { entrada ->

                                                destino.outputStream()
                                                    .use { salida ->
                                                        entrada.copyTo(salida)
                                                    }

                                            } ?: error("PDF no disponible")
                                    }

                                    check(destino.length() > 0)
                                }

                                repository.guardarDocumento(
                                    nombre = nombreFinal,
                                    tipo = "PDF",
                                    archivoLocal = id
                                ) { correcto, respuesta ->

                                    guardando = false
                                    mensaje = respuesta

                                    if (correcto) {

                                        foto?.let {
                                            File(it).delete()
                                        }

                                        foto = null
                                        pdf = null
                                        nombre = ""

                                    } else {
                                        destino.delete()
                                    }
                                }

                            } catch (
                                e: kotlinx.coroutines.CancellationException
                            ) {
                                throw e

                            } catch (e: Exception) {

                                destino.delete()
                                guardando = false

                                mensaje =
                                    "No se pudo guardar el archivo: ${e.message}"
                            }
                        }
                    }
                },
                enabled = !guardando,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1769AA)
                )
            ) {
                Text("Guardar documento")
            }
        }

        if (guardando) {
            CircularProgressIndicator()
            Text("Guardando documento...")
        }

        if (mensaje.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = mensaje,
                    modifier = Modifier.padding(16.dp)
                )
            }
        }

        Text(
            text = "El PDF se guarda en este dispositivo y su registro en Firestore.",
            style = MaterialTheme.typography.bodySmall
        )

        OutlinedButton(
            onClick = onVolver,
            enabled = !guardando,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver al menú")
        }
    }
}

// Leer fotografía y reducir su tamaño en memoria
private fun leerFoto(archivo: File): Bitmap {

    if (Build.VERSION.SDK_INT >= 28) {

        return ImageDecoder.decodeBitmap(
            ImageDecoder.createSource(archivo)
        ) { decoder, info, _ ->

            val mayor = maxOf(
                info.size.width,
                info.size.height
            )

            decoder.setTargetSampleSize(
                maxOf(1, (mayor + 1999) / 2000)
            )

            decoder.allocator =
                ImageDecoder.ALLOCATOR_SOFTWARE
        }
    }

    val opciones = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
    }

    BitmapFactory.decodeFile(
        archivo.path,
        opciones
    )

    opciones.inJustDecodeBounds = false

    opciones.inSampleSize = maxOf(
        1,
        (
                maxOf(
                    opciones.outWidth,
                    opciones.outHeight
                ) + 1999
                ) / 2000
    )

    return requireNotNull(
        BitmapFactory.decodeFile(
            archivo.path,
            opciones
        )
    )
}

// Convertir fotografía a PDF
private fun crearPdf(
    foto: File,
    destino: File
) {

    val bitmap = leerFoto(foto)
    val documento = PdfDocument()

    try {

        val informacionPagina =
            PdfDocument.PageInfo.Builder(
                595,
                842,
                1
            ).create()

        val pagina = documento.startPage(
            informacionPagina
        )

        val escala = minOf(
            555f / bitmap.width,
            802f / bitmap.height
        )

        val ancho = bitmap.width * escala
        val alto = bitmap.height * escala

        val x = (595 - ancho) / 2
        val y = (842 - alto) / 2

        pagina.canvas.drawBitmap(
            bitmap,
            null,
            RectF(
                x,
                y,
                x + ancho,
                y + alto
            ),
            null
        )

        documento.finishPage(pagina)

        destino.outputStream().use {
            documento.writeTo(it)
        }

    } finally {

        documento.close()
        bitmap.recycle()
    }
}