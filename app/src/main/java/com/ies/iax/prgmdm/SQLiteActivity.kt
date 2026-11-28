package com.ies.iax.prgmdm

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * Lab 3 UT7 - El Censo de la Guardia Real.
 * Pantalla para reclutar (insertar) batallones en la base de datos SQLite ejercito.db
 *
 * @autor Pablo Jiménez Jorquera
 * @fecha 28/11/2026
 */
class SQLiteActivity : AppCompatActivity() {

    private lateinit var etNombre: EditText
    private lateinit var etRegion: EditText
    private lateinit var etSoldados: EditText
    private lateinit var btnInsertar: Button
    private lateinit var btnEliminar: Button
    private lateinit var btnConsultar: Button
    private lateinit var tvConsola: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_sqlite)

        etNombre = findViewById(R.id.etNombreBatallon)
        etRegion = findViewById(R.id.etRegion)
        etSoldados = findViewById(R.id.etNumeroSoldados)
        btnInsertar = findViewById(R.id.btnInsertarBD)
        btnEliminar = findViewById(R.id.btnEliminarBD)
        btnConsultar = findViewById(R.id.btnConsultarBD)
        tvConsola = findViewById(R.id.tvConsolaBD)

        // Creo el helper con el nombre del fichero de la base de datos y la versión 1
        val helper = AdminSQLiteOpenHelper(this, "ejercito.db", null, 1)

        // 1. RECLUTAR: inserto el batallón (o lo actualizo si ya existe)
        btnInsertar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()
            val region = etRegion.text.toString().trim()
            val soldadosTexto = etSoldados.text.toString().trim()

            if (nombre.isNotEmpty() && region.isNotEmpty() && soldadosTexto.isNotEmpty()) {
                // Abro la base de datos para escribir
                val db = helper.writableDatabase

                // En el ContentValues pongo cada columna con su valor
                val registro = ContentValues()
                registro.put("nombre", nombre)
                registro.put("region", region)
                registro.put("soldados", soldadosTexto.toInt())

                // Con CONFLICT_REPLACE si el nombre ya existe se sustituye en vez de dar error
                val resultado = db.insertWithOnConflict("batallones", null, registro, SQLiteDatabase.CONFLICT_REPLACE)
                db.close()

                // insertWithOnConflict devuelve -1 si ha fallado
                if (resultado != -1L) {
                    Toast.makeText(this, "Batallón registrado en el censo", Toast.LENGTH_SHORT).show()
                    etNombre.text.clear()
                    etRegion.text.clear()
                    etSoldados.text.clear()
                } else {
                    Toast.makeText(this, "Error al guardar el batallón", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Rellena el nombre, la región y los soldados", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
