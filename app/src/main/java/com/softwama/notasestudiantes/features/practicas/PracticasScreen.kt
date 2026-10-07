package com.softwama.notasestudiantes.features.practicas

import android.widget.Toast
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.softwama.notasestudiantes.features.nota.DBHelper
import com.softwama.notasestudiantes.features.nota.Practica

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticasScreen(
    modulo: String,
    dbHelper: DBHelper,
    onBack: () -> Unit,
    onOpenPractica: (Long) -> Unit
) {
    val context = LocalContext.current

    var practicas by remember { mutableStateOf<List<Practica>>(emptyList()) }

    var showCreateDialog by remember { mutableStateOf(false) }
    var nombreNuevaPractica by remember { mutableStateOf("") }

    var showEditDialog by remember { mutableStateOf(false) }
    var practicaEditando by remember { mutableStateOf<Practica?>(null) }
    var nuevoNombrePractica by remember { mutableStateOf("") }

    var showDeleteDialog by remember { mutableStateOf(false) }
    var practicaEliminando by remember { mutableStateOf<Practica?>(null) }

    fun recargar() {
        practicas = dbHelper.obtenerPracticas(modulo)
    }

    LaunchedEffect(Unit) {
        recargar()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(modulo) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateDialog = true }
            ) {
                Icon(Icons.Default.Add, contentDescription = "Nueva práctica")
            }
        }
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.padding(padding)
        ) {
            items(practicas) { practica ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    onClick = { onOpenPractica(practica.id) }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = practica.nombre,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )

                        OutlinedButton(
                            onClick = {
                                practicaEditando = practica
                                nuevoNombrePractica = practica.nombre
                                showEditDialog = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null)
                            Spacer(modifier = Modifier.padding(4.dp))
                            Text("Editar práctica")
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedButton(
                            onClick = {
                                practicaEliminando = practica
                                showDeleteDialog = true
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = null)
                            Spacer(modifier = Modifier.padding(4.dp))
                            Text("Eliminar práctica")
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Nueva práctica") },
            text = {
                OutlinedTextField(
                    value = nombreNuevaPractica,
                    onValueChange = { nombreNuevaPractica = it },
                    label = { Text("Nombre de la práctica") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ok = dbHelper.insertarPractica(nombreNuevaPractica, modulo)
                        if (ok) {
                            nombreNuevaPractica = ""
                            showCreateDialog = false
                            recargar()
                            Toast.makeText(context, "Práctica creada", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "No se pudo crear la práctica", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Crear")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showEditDialog && practicaEditando != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Editar práctica") },
            text = {
                OutlinedTextField(
                    value = nuevoNombrePractica,
                    onValueChange = { nuevoNombrePractica = it },
                    label = { Text("Nuevo nombre") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ok = dbHelper.actualizarPractica(
                            id = practicaEditando!!.id,
                            nuevoNombre = nuevoNombrePractica
                        )
                        if (ok) {
                            showEditDialog = false
                            recargar()
                            Toast.makeText(context, "Práctica actualizada", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "No se pudo actualizar la práctica", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showEditDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showDeleteDialog && practicaEliminando != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Eliminar práctica") },
            text = {
                Text("¿Deseas eliminar la práctica ${practicaEliminando!!.nombre}? También se borrarán sus notas.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ok = dbHelper.eliminarPractica(practicaEliminando!!.id)
                        if (ok) {
                            showDeleteDialog = false
                            recargar()
                            Toast.makeText(context, "Práctica eliminada", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "No se pudo eliminar la práctica", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}