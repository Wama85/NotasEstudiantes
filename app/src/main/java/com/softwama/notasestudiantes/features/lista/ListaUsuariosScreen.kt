package com.softwama.notasestudiantes.features.lista

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.softwama.notasestudiantes.features.nota.DBHelper
import java.io.File

@Composable
fun ListaUsuariosScreen(
    usuarios: List<Usuario>,
    dbHelper: DBHelper,
    onUsuarioClick: (Usuario) -> Unit
) {
    val (query, setQuery) = remember { mutableStateOf("") }
    val filtered = usuarios.filter { it.nombre.contains(query, ignoreCase = true) }

    val context = LocalContext.current

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        OutlinedTextField(
            value = query,
            onValueChange = setQuery,
            label = { Text("Buscar usuario") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        LazyColumn (modifier = Modifier
            .weight(1f)){
            items(filtered, key = { it.id }) { usuario ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable { onUsuarioClick(usuario) },
                    elevation = CardDefaults.cardElevation(4.dp)
                ) {
                    Text(
                        text = usuario.nombre,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                exportarYCompartirNotas(dbHelper, context)
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Exportar notas")
        }
        Spacer(Modifier.height(8.dp))

        Button(
            onClick = {
                dbHelper.limpiarNotas()
                android.widget.Toast.makeText(context, "Notas eliminadas", Toast.LENGTH_SHORT).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Limpiar notas")
        }

        val showDialog = remember { mutableStateOf(false) }

        if (showDialog.value) {
            AlertDialog(
                onDismissRequest = { showDialog.value = false },
                title = { Text("Confirmar") },
                text = { Text("¿Deseas eliminar todas las notas?") },
                confirmButton = {
                    Button(onClick = {
                        dbHelper.limpiarNotas()
                        showDialog.value = false
                        Toast.makeText(context, "Notas eliminadas", Toast.LENGTH_SHORT).show()
                    }) { Text("Sí") }
                },
                dismissButton = {
                    Button(onClick = { showDialog.value = false }) { Text("No") }
                }
            )
        }


    }
}

fun exportarYCompartirNotas(dbHelper: DBHelper, context: Context) {
    val cursor = dbHelper.obtenerNotas()

    // Archivo temporal en caché
    val file = File(context.cacheDir, "NotasExportadas.csv")

    file.bufferedWriter().use { out ->
        out.write("IdUsuario,Nombre,Modulo,Practica,Nota\n")
        while (cursor.moveToNext()) {
            val id = cursor.getInt(0)
            val nombre = cursor.getString(1)
            val modulo = cursor.getString(2)
            val practica = cursor.getInt(3)
            val nota = cursor.getInt(4)
            out.write("$id,$nombre,$modulo,$practica,$nota\n")
        }
    }
    cursor.close()

    // Obtener URI usando FileProvider
    val uri = androidx.core.content.FileProvider.getUriForFile(
        context,
        context.packageName + ".provider", // debe coincidir con el manifest
        file
    )

    // Intent para compartir
    val intent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
        type = "text/csv"
        putExtra(android.content.Intent.EXTRA_STREAM, uri)
        addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    // Mostrar el chooser para que el usuario seleccione (WhatsApp, Gmail, etc.)
    context.startActivity(
        android.content.Intent.createChooser(intent, "Compartir notas")
    )
}
