package com.softwama.notasestudiantes.features.dashboard

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.softwama.notasestudiantes.features.importar.parseCsvEstudiantes
import com.softwama.notasestudiantes.features.nota.DBHelper
import com.softwama.notasestudiantes.features.nota.Estudiante
import com.softwama.notasestudiantes.features.nota.Modulo
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    dbHelper: DBHelper,
    onOpenModulo: (String) -> Unit
) {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val modulos = remember { mutableStateListOf<Modulo>() }

    fun recargarModulos() {
        modulos.clear()
        modulos.addAll(dbHelper.obtenerModulos())
    }

    LaunchedEffect(Unit) {
        recargarModulos()
    }

    var pendingEstudiantes by remember { mutableStateOf<List<Estudiante>>(emptyList()) }

    var showSelectModuloImport by remember { mutableStateOf(false) }
    var showConfirmReplace by remember { mutableStateOf(false) }
    var moduloImportSeleccionado by remember { mutableStateOf("") }

    var showManageModules by remember { mutableStateOf(false) }
    var showCreateModule by remember { mutableStateOf(false) }
    var showEditModule by remember { mutableStateOf(false) }
    var showDeleteModule by remember { mutableStateOf(false) }

    var moduloEditando by remember { mutableStateOf<Modulo?>(null) }
    var moduloEliminando by remember { mutableStateOf<Modulo?>(null) }

    val pickCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult

        val lista = try {
            context.contentResolver.openInputStream(uri)?.use { input ->
                parseCsvEstudiantes(input)
            } ?: emptyList()
        } catch (_: Exception) {
            Toast.makeText(context, "No se pudo leer el CSV", Toast.LENGTH_SHORT).show()
            emptyList()
        }

        if (lista.isEmpty()) {
            Toast.makeText(context, "El archivo no tiene estudiantes válidos", Toast.LENGTH_SHORT).show()
        } else {
            pendingEstudiantes = lista
            showSelectModuloImport = true
        }
    }

    fun iniciarImportacion(modulo: String) {
        moduloImportSeleccionado = modulo
        if (dbHelper.moduloTieneLista(modulo)) {
            showConfirmReplace = true
        } else {
            dbHelper.reemplazarListaModulo(modulo, pendingEstudiantes)
            Toast.makeText(context, "Lista importada en $modulo", Toast.LENGTH_SHORT).show()
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text(
                    text = "Menú",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(16.dp)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Upload, contentDescription = null) },
                    label = { Text("Subir lista CSV") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        pickCsvLauncher.launch(arrayOf("text/*", "text/csv", "application/vnd.ms-excel"))
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                NavigationDrawerItem(
                    icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                    label = { Text("Gestionar módulos") },
                    selected = false,
                    onClick = {
                        scope.launch { drawerState.close() }
                        showManageModules = true
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Notas estudiantes") },
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } }
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Menú")
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(onClick = { showCreateModule = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Añadir módulo")
                }
            }
        ) { padding ->
            if (modulos.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "No hay módulos creados",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { showCreateModule = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Crear módulo")
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.padding(padding)
                ) {
                    items(modulos) { modulo ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            onClick = { onOpenModulo(modulo.nombre) }
                        ) {
                            Text(
                                text = modulo.nombre,
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSelectModuloImport) {
        AlertDialog(
            onDismissRequest = { showSelectModuloImport = false },
            title = { Text("Selecciona un módulo") },
            text = {
                Column {
                    if (modulos.isEmpty()) {
                        Text("No hay módulos creados. Primero crea uno.")
                    } else {
                        modulos.forEach { modulo ->
                            OutlinedButton(
                                onClick = {
                                    showSelectModuloImport = false
                                    iniciarImportacion(modulo.nombre)
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(modulo.nombre)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showSelectModuloImport = false }) {
                    Text("Cerrar")
                }
            }
        )
    }

    if (showConfirmReplace) {
        AlertDialog(
            onDismissRequest = { showConfirmReplace = false },
            title = { Text("Lista existente") },
            text = {
                Text("El módulo $moduloImportSeleccionado ya tiene estudiantes. ¿Deseas reemplazar la lista?")
            },
            confirmButton = {
                Button(
                    onClick = {
                        dbHelper.reemplazarListaModulo(moduloImportSeleccionado, pendingEstudiantes)
                        showConfirmReplace = false
                        Toast.makeText(context, "Lista reemplazada", Toast.LENGTH_SHORT).show()
                    }
                ) {
                    Text("Reemplazar")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showConfirmReplace = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    if (showManageModules) {
        ManageModulesDialog(
            modulos = modulos,
            dbHelper = dbHelper,
            onClose = { showManageModules = false },
            onCreate = { showCreateModule = true },
            onEdit = {
                moduloEditando = it
                showEditModule = true
            },
            onDelete = {
                moduloEliminando = it
                showDeleteModule = true
            }
        )
    }

    if (showCreateModule) {
        CreateModuleDialog(
            onDismiss = { showCreateModule = false },
            onSave = { nombre ->
                val ok = dbHelper.insertarModulo(nombre)
                if (ok) {
                    recargarModulos()
                    showCreateModule = false
                    Toast.makeText(context, "Módulo creado", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "No se pudo crear el módulo", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (showEditModule && moduloEditando != null) {
        EditModuleDialog(
            modulo = moduloEditando!!,
            onDismiss = { showEditModule = false },
            onSave = { nuevoNombre ->
                val ok = dbHelper.actualizarModulo(
                    id = moduloEditando!!.id,
                    nombreNuevo = nuevoNombre,
                    nombreAnterior = moduloEditando!!.nombre
                )
                if (ok) {
                    recargarModulos()
                    showEditModule = false
                    Toast.makeText(context, "Módulo actualizado", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "No se pudo actualizar el módulo", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    if (showDeleteModule && moduloEliminando != null) {
        val total = dbHelper.contarEstudiantesPorModulo(moduloEliminando!!.nombre)

        AlertDialog(
            onDismissRequest = { showDeleteModule = false },
            title = { Text("Eliminar módulo") },
            text = {
                if (total > 0) {
                    Text("Estás por eliminar el módulo ${moduloEliminando!!.nombre}, que contiene $total estudiante(s). Esta acción borrará también esos datos.")
                } else {
                    Text("¿Deseas eliminar el módulo ${moduloEliminando!!.nombre}?")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ok = dbHelper.eliminarModulo(moduloEliminando!!.nombre)
                        if (ok) {
                            recargarModulos()
                            Toast.makeText(context, "Módulo eliminado", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "No se pudo eliminar el módulo", Toast.LENGTH_SHORT).show()
                        }
                        showDeleteModule = false
                    }
                ) {
                    Icon(Icons.Default.Delete, contentDescription = null)
                    Spacer(modifier = Modifier.height(0.dp))
                    Text("Eliminar")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteModule = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun ManageModulesDialog(
    modulos: List<Modulo>,
    dbHelper: DBHelper,
    onClose: () -> Unit,
    onCreate: () -> Unit,
    onEdit: (Modulo) -> Unit,
    onDelete: (Modulo) -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        title = { Text("Gestionar módulos") },
        text = {
            Column {
                Button(
                    onClick = onCreate,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Añadir módulo")
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (modulos.isEmpty()) {
                    Text("No hay módulos disponibles")
                } else {
                    LazyColumn(
                        modifier = Modifier.height(300.dp)
                    ) {
                        items(modulos) { modulo ->
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                            ) {
                                Text(modulo.nombre)
                                Spacer(modifier = Modifier.height(6.dp))

                                OutlinedButton(
                                    onClick = { onEdit(modulo) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Editar")
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                OutlinedButton(
                                    onClick = { onDelete(modulo) },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Eliminar")
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onClose) {
                Text("Cerrar")
            }
        }
    )
}

@Composable
private fun CreateModuleDialog(
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var nombre by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nuevo módulo") },
        text = {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del módulo") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onSave(nombre) }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun EditModuleDialog(
    modulo: Modulo,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var nombre by remember { mutableStateOf(modulo.nombre) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Editar módulo") },
        text = {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre del módulo") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(onClick = { onSave(nombre) }) {
                Text("Guardar")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}