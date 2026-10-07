package com.softwama.notasestudiantes.features.exportar

import android.content.Context
import com.softwama.notasestudiantes.features.nota.DBHelper
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun exportarPracticaCsv(
    context: Context,
    dbHelper: DBHelper,
    practicaId: Long,
    modulo: String,
    practicaNombre: String
): File {
    val cursor = dbHelper.obtenerCursorExportacion(practicaId, modulo)

    val fecha = SimpleDateFormat(
        "yyyy-MM-dd_HH-mm",
        Locale.getDefault()
    ).format(Date())

    val safeModulo = modulo.replace(" ", "_")
    val safePractica = practicaNombre.replace(" ", "_")

    val file = File(
        context.cacheDir,
        "Notas_${safeModulo}_${safePractica}_$fecha.csv"
    )

    file.outputStream().use { fos ->
        fos.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()))

        fos.writer(Charsets.UTF_8).use { out ->
            out.write("correo,apellidos,nombres,nota\r\n")

            while (cursor.moveToNext()) {
                val correo = cursor.getString(0) ?: ""
                val apellidos = cursor.getString(1) ?: ""
                val nombres = cursor.getString(2) ?: ""
                val nota = cursor.getString(3) ?: ""

                out.write(
                    "${csvSafe(correo)}," +
                            "${csvSafe(apellidos)}," +
                            "${csvSafe(nombres)}," +
                            "${csvSafe(nota)}\r\n"
                )
            }
        }
    }

    cursor.close()
    return file
}

private fun csvSafe(value: String): String {
    val v = value.trim()
    return if (
        v.contains(",") ||
        v.contains("\"") ||
        v.contains("\n") ||
        v.contains("\r")
    ) {
        "\"" + v.replace("\"", "\"\"") + "\""
    } else {
        v
    }
}