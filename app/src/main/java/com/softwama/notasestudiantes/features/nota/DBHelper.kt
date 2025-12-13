package com.softwama.notasestudiantes.features.nota

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DBHelper(context: Context) :
    SQLiteOpenHelper(context, "notas.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE Notas (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                idUsuario INTEGER,
                nombre TEXT,
                modulo TEXT,
                practica INTEGER,
                nota INTEGER
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS Notas")
        onCreate(db)
    }

    fun insertarNota(idUsuario: Int, nombreUsuario: String, modulo: String, practica: Int, nota: Int) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("idUsuario", idUsuario)
            put("nombre", nombreUsuario)
            put("modulo", modulo)
            put("practica", practica)
            put("nota", nota)
        }
        db.insert("Notas", null, values)
    }

    // Si ya tienes los nombres en la lista puedes devolverlos directo desde allí
    private fun obtenerNombreUsuario(idUsuario: Int): String {
        // ⚠️ Aquí podrías resolverlo mejor:
        //   - Pasando también el nombre a insertarNota
        //   - O consultando de otra tabla
        return "Usuario $idUsuario"
    }

    fun obtenerNotas(): Cursor {
        val db = readableDatabase
        return db.rawQuery("SELECT idUsuario,nombre, modulo, practica, nota FROM Notas", null)
    }
    fun limpiarNotas() {
        val db = writableDatabase
        db.delete("Notas", null, null) // elimina todos los registros
    }
}
