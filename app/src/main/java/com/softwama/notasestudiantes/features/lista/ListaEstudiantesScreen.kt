package com.softwama.notasestudiantes.features.lista

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.softwama.notasestudiantes.features.exportar.exportarPracticaCsv
import com.softwama.notasestudiantes.features.nota.DBHelper
import com.softwama.notasestudiantes.features.nota.EstudianteConNota
import com.softwama.notasestudiantes.features.nota.Practica
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaEstudiantesScreen(
    modulo: String,
    practicaId: Long,
    dbHelper: DBHelper,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    var query by remember { mutableStateOf("") }
    var estudiantes by remember { mutableStateOf<List<EstudianteConNota>>(emptyList()) }
    var practicaActual by remember { mutableStateOf<Practica?>(null) }

    var showNotaDialog by remember { mutableStateOf(false) }
    var selectedEstudiante by remember { mutableStateOf<EstudianteConNota?>(null) }

    fun reload() {
        estudiantes = dbHelper.obtenerEstudiantesConNotaPorPractica(modulo, practicaId, query)
        practicaActual = dbHelper.obtenerPracticas(modulo).firstOrNull { it.id == practicaId }
    }

    LaunchedEffect(Unit) {
        reload()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(practicaActual?.nombre ?: modulo) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = {
                    query = it
                    reload()
                },
                label = { Text("Buscar estudiante") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            LazyColumn(
                modifier = Modifier.weight(1f)
            ) {
                items(estudiantes, key = { it.id }) { e ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable {
                                selectedEstudiante = e
                                showNotaDialog = true
                            },
                        elevation = CardDefaults.cardElevation(3.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = "${e.apellidos}, ${e.nombres}",
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                Text(
                                    text = "N° ${e.numero}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            Text(
                                text = e.nota?.toString() ?: "-",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    val nombrePractica = practicaActual?.nombre ?: "Practica"
                    compartirCsvPractica(
                        context = context,
                        dbHelper = dbHelper,
                        modulo = modulo,
                        practicaId = practicaId,
                        practicaNombre = nombrePractica
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Exportar notas")
            }
        }
    }

    if (showNotaDialog && selectedEstudiante != null) {
        NotaDialog(
            estudiante = selectedEstudiante!!,
            onDismiss = { showNotaDialog = false },
            onSetNota = { nota ->
                dbHelper.guardarOActualizarNota(
                    estudianteId = selectedEstudiante!!.id,
                    practicaId = practicaId,
                    nota = nota
                )
                showNotaDialog = false
                Toast.makeText(context, "Nota guardada: $nota", Toast.LENGTH_SHORT).show()
                reload()
            }
        )
    }
}

@Composable
private fun NotaDialog(
    estudiante: EstudianteConNota,
    onDismiss: () -> Unit,
    onSetNota: (Int) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Asignar nota") },
        text = {
            Column {
                Text("${estudiante.apellidos}, ${estudiante.nombres}")
                Spacer(modifier = Modifier.height(12.dp))

                listOf(25, 50, 75, 100).forEach { valor ->
                    Button(
                        onClick = { onSetNota(valor) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(valor.toString())
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

private fun compartirCsvPractica(
    context: Context,
    dbHelper: DBHelper,
    modulo: String,
    practicaId: Long,
    practicaNombre: String
) {
    val file: File = exportarPracticaCsv(
        context = context,
        dbHelper = dbHelper,
        practicaId = practicaId,
        modulo = modulo,
        practicaNombre = practicaNombre
    )

    val uri = FileProvider.getUriForFile(
        context,
        context.packageName + ".provider",
        file
    )

    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(android.content.Intent.EXTRA_STREAM, uri)
        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    context.startActivity(
        android.content.Intent.createChooser(intent, "Compartir CSV")
    )
}