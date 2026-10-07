package com.softwama.notasestudiantes.features.nota

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) : SQLiteOpenHelper(context, "notas.db", null, 5) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS Modulos (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL UNIQUE
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS Estudiantes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                numero INTEGER NOT NULL,
                apellidos TEXT NOT NULL,
                nombres TEXT NOT NULL,
                modulo TEXT NOT NULL,
                nota INTEGER,
                correo TEXT,
                carnet TEXT,
                apellido_paterno TEXT,
                apellido_materno TEXT
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS Practicas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nombre TEXT NOT NULL,
                modulo TEXT NOT NULL,
                fecha TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE IF NOT EXISTS Notas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                estudianteId INTEGER NOT NULL,
                practicaId INTEGER NOT NULL,
                nota INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL("CREATE INDEX IF NOT EXISTS idx_est_mod ON Estudiantes(modulo)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_est_nom ON Estudiantes(apellidos, nombres)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_prac_mod ON Practicas(modulo)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_notas_est ON Notas(estudianteId)")
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_notas_prac ON Notas(practicaId)")

        insertarModuloInicial(db, "MEDIO I")
        insertarModuloInicial(db, "MEDIO II")
        insertarModuloInicial(db, "BASICO")
        insertarModuloInicial(db, "AUXILIAR")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.beginTransaction()
        try {
            if (oldVersion < 2) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS Practicas (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        nombre TEXT NOT NULL,
                        modulo TEXT NOT NULL,
                        fecha TEXT NOT NULL
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS Notas (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        estudianteId INTEGER NOT NULL,
                        practicaId INTEGER NOT NULL,
                        nota INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }

            if (oldVersion < 3) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS Modulos (
                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                        nombre TEXT NOT NULL UNIQUE
                    )
                    """.trimIndent()
                )

                val modCursor = db.rawQuery(
                    "SELECT DISTINCT modulo FROM Estudiantes WHERE modulo IS NOT NULL AND TRIM(modulo) <> ''",
                    null
                )

                while (modCursor.moveToNext()) {
                    val modulo = modCursor.getString(0)
                    val values = ContentValues().apply {
                        put("nombre", modulo)
                    }
                    db.insertWithOnConflict(
                        "Modulos",
                        null,
                        values,
                        SQLiteDatabase.CONFLICT_IGNORE
                    )
                }
                modCursor.close()
            }

            if (oldVersion < 4) {
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_est_mod ON Estudiantes(modulo)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_est_nom ON Estudiantes(apellidos, nombres)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_prac_mod ON Practicas(modulo)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notas_est ON Notas(estudianteId)")
                db.execSQL("CREATE INDEX IF NOT EXISTS idx_notas_prac ON Notas(practicaId)")

                migrarNotasAntiguas(db)
            }

            if (oldVersion < 5) {
                try {
                    db.execSQL("ALTER TABLE Estudiantes ADD COLUMN correo TEXT")
                } catch (_: Exception) {
                }

                try {
                    db.execSQL("ALTER TABLE Estudiantes ADD COLUMN carnet TEXT")
                } catch (_: Exception) {
                }

                try {
                    db.execSQL("ALTER TABLE Estudiantes ADD COLUMN apellido_paterno TEXT")
                } catch (_: Exception) {
                }

                try {
                    db.execSQL("ALTER TABLE Estudiantes ADD COLUMN apellido_materno TEXT")
                } catch (_: Exception) {
                }
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun insertarModuloInicial(db: SQLiteDatabase, nombre: String) {
        val values = ContentValues().apply {
            put("nombre", nombre)
        }
        db.insertWithOnConflict(
            "Modulos",
            null,
            values,
            SQLiteDatabase.CONFLICT_IGNORE
        )
    }

    private fun migrarNotasAntiguas(db: SQLiteDatabase) {
        val notasNuevasCursor = db.rawQuery("SELECT COUNT(*) FROM Notas", null)
        var yaHayNotasNuevas = false
        if (notasNuevasCursor.moveToFirst()) {
            yaHayNotasNuevas = notasNuevasCursor.getInt(0) > 0
        }
        notasNuevasCursor.close()

        if (yaHayNotasNuevas) return

        val modulosConNotasCursor = db.rawQuery(
            """
            SELECT DISTINCT modulo
            FROM Estudiantes
            WHERE nota IS NOT NULL
              AND modulo IS NOT NULL
              AND TRIM(modulo) <> ''
            """.trimIndent(),
            null
        )

        while (modulosConNotasCursor.moveToNext()) {
            val modulo = modulosConNotasCursor.getString(0)

            val practicaValues = ContentValues().apply {
                put("nombre", "Práctica inicial")
                put("modulo", modulo)
                put("fecha", System.currentTimeMillis().toString())
            }

            val practicaId = db.insert("Practicas", null, practicaValues)

            val estudiantesConNotaCursor = db.rawQuery(
                """
                SELECT id, nota
                FROM Estudiantes
                WHERE modulo = ?
                  AND nota IS NOT NULL
                """.trimIndent(),
                arrayOf(modulo)
            )

            while (estudiantesConNotaCursor.moveToNext()) {
                val estudianteId = estudiantesConNotaCursor.getLong(0)
                val nota = estudiantesConNotaCursor.getInt(1)

                val notaValues = ContentValues().apply {
                    put("estudianteId", estudianteId)
                    put("practicaId", practicaId)
                    put("nota", nota)
                }

                db.insert("Notas", null, notaValues)
            }

            estudiantesConNotaCursor.close()
        }

        modulosConNotasCursor.close()
    }

    fun obtenerModulos(): List<Modulo> {
        val db = readableDatabase
        val c = db.rawQuery(
            "SELECT id, nombre FROM Modulos ORDER BY nombre ASC",
            null
        )

        val lista = mutableListOf<Modulo>()
        while (c.moveToNext()) {
            lista.add(
                Modulo(
                    id = c.getLong(0),
                    nombre = c.getString(1)
                )
            )
        }
        c.close()
        return lista
    }

    fun insertarModulo(nombre: String): Boolean {
        val limpio = nombre.trim()
        if (limpio.isBlank()) return false

        val db = writableDatabase
        return try {
            val values = ContentValues().apply {
                put("nombre", limpio)
            }
            db.insertOrThrow("Modulos", null, values)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun actualizarModulo(id: Long, nombreNuevo: String, nombreAnterior: String): Boolean {
        val nuevo = nombreNuevo.trim()
        if (nuevo.isBlank()) return false

        val db = writableDatabase
        db.beginTransaction()
        return try {
            val valuesModulo = ContentValues().apply {
                put("nombre", nuevo)
            }
            db.update("Modulos", valuesModulo, "id=?", arrayOf(id.toString()))

            val valuesEstudiantes = ContentValues().apply {
                put("modulo", nuevo)
            }
            db.update("Estudiantes", valuesEstudiantes, "modulo=?", arrayOf(nombreAnterior))

            val valuesPracticas = ContentValues().apply {
                put("modulo", nuevo)
            }
            db.update("Practicas", valuesPracticas, "modulo=?", arrayOf(nombreAnterior))

            db.setTransactionSuccessful()
            true
        } catch (_: Exception) {
            false
        } finally {
            db.endTransaction()
        }
    }

    fun moduloTieneEstudiantes(nombreModulo: String): Boolean {
        val db = readableDatabase
        val c = db.rawQuery(
            "SELECT 1 FROM Estudiantes WHERE modulo=? LIMIT 1",
            arrayOf(nombreModulo)
        )
        val existe = c.moveToFirst()
        c.close()
        return existe
    }

    fun contarEstudiantesPorModulo(nombreModulo: String): Int {
        val db = readableDatabase
        val c = db.rawQuery(
            "SELECT COUNT(*) FROM Estudiantes WHERE modulo=?",
            arrayOf(nombreModulo)
        )
        var total = 0
        if (c.moveToFirst()) {
            total = c.getInt(0)
        }
        c.close()
        return total
    }

    fun eliminarModulo(nombreModulo: String): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        return try {
            val practicasIdsCursor = db.rawQuery(
                "SELECT id FROM Practicas WHERE modulo=?",
                arrayOf(nombreModulo)
            )

            val practicasIds = mutableListOf<Long>()
            while (practicasIdsCursor.moveToNext()) {
                practicasIds.add(practicasIdsCursor.getLong(0))
            }
            practicasIdsCursor.close()

            practicasIds.forEach { practicaId ->
                db.delete("Notas", "practicaId=?", arrayOf(practicaId.toString()))
            }

            db.delete("Practicas", "modulo=?", arrayOf(nombreModulo))
            db.delete("Estudiantes", "modulo=?", arrayOf(nombreModulo))
            db.delete("Modulos", "nombre=?", arrayOf(nombreModulo))

            db.setTransactionSuccessful()
            true
        } catch (_: Exception) {
            false
        } finally {
            db.endTransaction()
        }
    }

    fun moduloTieneLista(modulo: String): Boolean {
        val db = readableDatabase
        val c = db.rawQuery(
            "SELECT 1 FROM Estudiantes WHERE modulo=? LIMIT 1",
            arrayOf(modulo)
        )
        val exists = c.moveToFirst()
        c.close()
        return exists
    }

    fun reemplazarListaModulo(modulo: String, estudiantes: List<Estudiante>) {
        val db = writableDatabase
        db.beginTransaction()
        try {
            db.delete("Estudiantes", "modulo=?", arrayOf(modulo))

            estudiantes.forEach { e ->
                val v = ContentValues().apply {
                    put("numero", e.numero)
                    put("apellidos", e.apellidos)
                    put("nombres", e.nombres)
                    put("modulo", modulo)
                    putNull("nota")
                    put("correo", e.correo)
                    put("carnet", e.carnet)
                    put("apellido_paterno", e.apellidoPaterno)
                    put("apellido_materno", e.apellidoMaterno)
                }
                db.insert("Estudiantes", null, v)
            }

            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun obtenerEstudiantesPorModulo(modulo: String, query: String): List<Estudiante> {
        val db = readableDatabase
        val q = query.trim()

        val sql: String
        val args: Array<String>

        if (q.isEmpty()) {
            sql = """
                SELECT id, numero, apellidos, nombres, modulo, nota, correo, carnet, apellido_paterno, apellido_materno
                FROM Estudiantes
                WHERE modulo=?
                ORDER BY numero ASC, apellidos ASC, nombres ASC
            """.trimIndent()
            args = arrayOf(modulo)
        } else {
            sql = """
                SELECT id, numero, apellidos, nombres, modulo, nota, correo, carnet, apellido_paterno, apellido_materno
                FROM Estudiantes
                WHERE modulo=?
                  AND (
                    apellidos LIKE ? OR
                    nombres LIKE ? OR
                    CAST(numero AS TEXT) LIKE ? OR
                    correo LIKE ? OR
                    carnet LIKE ?
                  )
                ORDER BY numero ASC, apellidos ASC, nombres ASC
            """.trimIndent()
            val like = "%$q%"
            args = arrayOf(modulo, like, like, like, like, like)
        }

        val c = db.rawQuery(sql, args)
        val list = mutableListOf<Estudiante>()

        while (c.moveToNext()) {
            list.add(
                Estudiante(
                    id = c.getLong(0),
                    numero = c.getInt(1),
                    apellidos = c.getString(2),
                    nombres = c.getString(3),
                    modulo = c.getString(4),
                    nota = if (c.isNull(5)) null else c.getInt(5),
                    correo = c.getString(6) ?: "",
                    carnet = c.getString(7) ?: "",
                    apellidoPaterno = c.getString(8) ?: "",
                    apellidoMaterno = c.getString(9) ?: ""
                )
            )
        }
        c.close()
        return list
    }

    fun insertarPractica(nombre: String, modulo: String): Boolean {
        val limpio = nombre.trim()
        if (limpio.isBlank()) return false

        val db = writableDatabase
        return try {
            val values = ContentValues().apply {
                put("nombre", limpio)
                put("modulo", modulo)
                put("fecha", System.currentTimeMillis().toString())
            }
            db.insertOrThrow("Practicas", null, values)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun obtenerPracticas(modulo: String): List<Practica> {
        val db = readableDatabase
        val c = db.rawQuery(
            "SELECT id, nombre, fecha FROM Practicas WHERE modulo=? ORDER BY id DESC",
            arrayOf(modulo)
        )

        val lista = mutableListOf<Practica>()
        while (c.moveToNext()) {
            lista.add(
                Practica(
                    id = c.getLong(0),
                    nombre = c.getString(1),
                    fecha = c.getString(2)
                )
            )
        }
        c.close()
        return lista
    }

    fun actualizarPractica(id: Long, nuevoNombre: String): Boolean {
        val limpio = nuevoNombre.trim()
        if (limpio.isBlank()) return false

        val db = writableDatabase
        return try {
            val values = ContentValues().apply {
                put("nombre", limpio)
            }
            db.update("Practicas", values, "id=?", arrayOf(id.toString()))
            true
        } catch (_: Exception) {
            false
        }
    }

    fun eliminarPractica(practicaId: Long): Boolean {
        val db = writableDatabase
        db.beginTransaction()
        return try {
            db.delete("Notas", "practicaId=?", arrayOf(practicaId.toString()))
            db.delete("Practicas", "id=?", arrayOf(practicaId.toString()))
            db.setTransactionSuccessful()
            true
        } catch (_: Exception) {
            false
        } finally {
            db.endTransaction()
        }
    }

    fun guardarOActualizarNota(estudianteId: Long, practicaId: Long, nota: Int) {
        val db = writableDatabase

        val c = db.rawQuery(
            "SELECT id FROM Notas WHERE estudianteId=? AND practicaId=? LIMIT 1",
            arrayOf(estudianteId.toString(), practicaId.toString())
        )

        val existe = c.moveToFirst()
        val notaId = if (existe) c.getLong(0) else -1L
        c.close()

        val values = ContentValues().apply {
            put("estudianteId", estudianteId)
            put("practicaId", practicaId)
            put("nota", nota)
        }

        if (existe) {
            db.update("Notas", values, "id=?", arrayOf(notaId.toString()))
        } else {
            db.insert("Notas", null, values)
        }
    }

    fun obtenerEstudiantesConNotaPorPractica(modulo: String, practicaId: Long, query: String): List<EstudianteConNota> {
        val db = readableDatabase
        val q = query.trim()

        val sql: String
        val args: Array<String>

        if (q.isEmpty()) {
            sql = """
                SELECT 
                    e.id,
                    e.numero,
                    e.apellidos,
                    e.nombres,
                    e.modulo,
                    n.nota
                FROM Estudiantes e
                LEFT JOIN Notas n
                    ON e.id = n.estudianteId
                   AND n.practicaId = ?
                WHERE e.modulo = ?
                ORDER BY e.numero ASC, e.apellidos ASC, e.nombres ASC
            """.trimIndent()
            args = arrayOf(practicaId.toString(), modulo)
        } else {
            val like = "%$q%"
            sql = """
                SELECT 
                    e.id,
                    e.numero,
                    e.apellidos,
                    e.nombres,
                    e.modulo,
                    n.nota
                FROM Estudiantes e
                LEFT JOIN Notas n
                    ON e.id = n.estudianteId
                   AND n.practicaId = ?
                WHERE e.modulo = ?
                  AND (
                    e.apellidos LIKE ? OR
                    e.nombres LIKE ? OR
                    CAST(e.numero AS TEXT) LIKE ? OR
                    e.correo LIKE ? OR
                    e.carnet LIKE ?
                  )
                ORDER BY e.numero ASC, e.apellidos ASC, e.nombres ASC
            """.trimIndent()
            args = arrayOf(practicaId.toString(), modulo, like, like, like, like, like)
        }

        val c = db.rawQuery(sql, args)
        val lista = mutableListOf<EstudianteConNota>()

        while (c.moveToNext()) {
            lista.add(
                EstudianteConNota(
                    id = c.getLong(0),
                    numero = c.getInt(1),
                    apellidos = c.getString(2),
                    nombres = c.getString(3),
                    modulo = c.getString(4),
                    nota = if (c.isNull(5)) null else c.getInt(5)
                )
            )
        }

        c.close()
        return lista
    }

    fun obtenerCursorExportacion(practicaId: Long, modulo: String): Cursor {
        val db = readableDatabase
        return db.rawQuery(
            """
        SELECT 
            COALESCE(e.correo, ''),
            COALESCE(e.apellidos, ''),
            COALESCE(e.nombres, ''),
            COALESCE(CAST(n.nota AS TEXT), '')
        FROM Estudiantes e
        LEFT JOIN Notas n
            ON e.id = n.estudianteId
           AND n.practicaId = ?
        WHERE e.modulo = ?
        ORDER BY e.numero ASC, e.apellidos ASC, e.nombres ASC
        """.trimIndent(),
            arrayOf(practicaId.toString(), modulo)
        )
    }
}

data class Estudiante(
    val id: Long = 0,
    val numero: Int,
    val apellidos: String,
    val nombres: String,
    val modulo: String = "",
    val nota: Int? = null,
    val correo: String = "",
    val carnet: String = "",
    val apellidoPaterno: String = "",
    val apellidoMaterno: String = ""
)

data class Modulo(
    val id: Long,
    val nombre: String
)

data class EstudianteConNota(
    val id: Long,
    val numero: Int,
    val apellidos: String,
    val nombres: String,
    val modulo: String,
    val nota: Int?
)