package com.ies.iax.prgmdm

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Lab 3 UT7 - El Censo del Ejército Real.
 * Esta clase crea la base de datos ejercito.db (versión 1) y la tabla batallones.
 * Es como el AdminSQLiteOpenHelper del ejercicio 4 de clase.
 *
 * @autor Pablo Jiménez Jorquera
 * @fecha 28/11/2026
 * @modificado 29/11/2026 - quito la columna region y pongo NOT NULL en soldados como pide el enunciado
 */
class AdminSQLiteOpenHelper(
    context: Context,
    name: String,
    factory: SQLiteDatabase.CursorFactory?,
    version: Int
) : SQLiteOpenHelper(context, name, factory, version) {

    // Se ejecuta solo la primera vez, cuando el fichero ejercito.db todavía no existe
    override fun onCreate(db: SQLiteDatabase) {
        // El nombre es la clave primaria, así no puede haber dos batallones con el mismo nombre.
        // Los soldados no pueden quedar vacíos (NOT NULL)
        db.execSQL(
            "CREATE TABLE batallones (" +
                    "nombre TEXT PRIMARY KEY, " +
                    "soldados INTEGER NOT NULL)"
        )
    }

    // Se ejecuta si subo el número de versión. Borro la tabla y la vuelvo a crear
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS batallones")
        onCreate(db)
    }
}
