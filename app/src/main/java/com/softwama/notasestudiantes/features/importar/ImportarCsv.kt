package com.softwama.notasestudiantes.features.importar

import com.softwama.notasestudiantes.features.nota.Estudiante
import java.io.InputStream
import java.nio.charset.Charset

fun parseCsvEstudiantes(inputStream: InputStream): List<Estudiante> {
    val bytes = inputStream.readBytes()
    if (bytes.isEmpty()) return emptyList()

    val text = decodeSmart(bytes)

    val lines = text
        .replace("\r\n", "\n")
        .replace("\r", "\n")
        .split("\n")
        .map { it.trim() }
        .filter { it.isNotEmpty() }

    if (lines.isEmpty()) return emptyList()

    val first = lines.first().lowercase()

    // ✅ Validar cabecera obligatoria
    if (!first.contains("correo") || !first.contains("carnet")) {
        throw Exception("El CSV debe tener cabeceras: correo,carnet,apellido_paterno,apellido_materno,nombres")
    }

    val estudiantes = mutableListOf<Estudiante>()

    for (i in 1 until lines.size) {
        val parts = lines[i].split(",", ";").map { it.trim() }

        if (parts.size < 5) continue

        val correo = parts[0]
        val carnet = parts[1]
        val apellidoPaterno = parts[2]
        val apellidoMaterno = parts[3]
        val nombres = parts[4]

        // ✅ Validación básica
        if (correo.isBlank() || carnet.isBlank() || nombres.isBlank()) continue

        estudiantes.add(
            Estudiante(
                numero = carnet.toIntOrNull() ?: 0,
                apellidos = "$apellidoPaterno $apellidoMaterno".trim(),
                nombres = nombres,
                correo = correo,
                carnet = carnet,
                apellidoPaterno = apellidoPaterno,
                apellidoMaterno = apellidoMaterno
            )
        )
    }

    return estudiantes
}

private fun decodeSmart(bytes: ByteArray): String {
    if (bytes.size >= 3 &&
        bytes[0] == 0xEF.toByte() &&
        bytes[1] == 0xBB.toByte() &&
        bytes[2] == 0xBF.toByte()
    ) {
        return bytes.copyOfRange(3, bytes.size).toString(Charsets.UTF_8)
    }

    if (bytes.size >= 2 &&
        bytes[0] == 0xFF.toByte() &&
        bytes[1] == 0xFE.toByte()
    ) {
        return bytes.copyOfRange(2, bytes.size).toString(Charsets.UTF_16LE)
    }

    if (bytes.size >= 2 &&
        bytes[0] == 0xFE.toByte() &&
        bytes[1] == 0xFF.toByte()
    ) {
        return bytes.copyOfRange(2, bytes.size).toString(Charsets.UTF_16BE)
    }

    val utf8 = bytes.toString(Charsets.UTF_8)
    val win1252 = bytes.toString(Charset.forName("windows-1252"))

    return if (score(win1252) < score(utf8)) win1252 else utf8
}

private fun score(t: String): Int {
    var s = 0
    s += t.count { it == '\uFFFD' } * 10
    s += countSub(t, "Ã") * 3
    s += countSub(t, "Â") * 2
    return s
}

private fun countSub(t: String, sub: String): Int {
    var c = 0
    var i = 0
    while (true) {
        val p = t.indexOf(sub, i)
        if (p == -1) break
        c++
        i = p + sub.length
    }
    return c
}