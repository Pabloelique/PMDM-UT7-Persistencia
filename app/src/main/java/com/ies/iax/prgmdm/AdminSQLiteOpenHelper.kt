package com.ies.iax.prgmdm

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

/**
 * Lab 3 UT7 - El Censo de la Guardia Real.
 * Esta clase crea la base de datos ejercito.db y la tabla batallones.
 * Es como el AdminSQLiteOpenHelper del ejercicio 4, pero le añado la columna region
 * porque el enunciado dice que cada batallón tiene una región asignada.
 *
 * @autor Pablo Jiménez Jorquera
 * @fecha 28/11/2026
 */
class AdminSQLiteOpenHelper(
    context: Context,
    name: String,
    factory: SQLiteDatabase.CursorFactory?,
    version: Int
) : SQLiteOpenHelper(context, name, factory, version) {

    // Se ejecuta solo la primera vez, cuando el fichero ejercito.db todavía no existe
    override fun onCreate(db: SQLiteDatabase) {
        // El nombre es la clave primaria, así no puede haber dos batallones con el mismo nombre
        db.execSQL(
            "CREATE TABLE batallones (" +
                    "nombre TEXT PRIMARY KEY, " +
                    "region TEXT, " +
                    "soldados INTEGER)"
        )
    }

    // Se ejecuta si subo el número de versión. Borro la tabla y la vuelvo a crear
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS batallones")
        onCreate(db)
    }
}
