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
 * Pantalla para reclutar (insertar), licenciar (borrar) y pasar revista (consultar)
 * a los batallones guardados en la base de datos SQLite ejercito.db
 *
 * @autor Pablo Jiménez Jorquera
 * @fecha 28/11/2026
 * @modificado 28/11/2026 - añado licenciar (borrar) y pasar revista (consultar)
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
                    // Pulso yo el botón de consultar para que se actualice la lista
                    btnConsultar.performClick()
                } else {
                    Toast.makeText(this, "Error al guardar el batallón", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Rellena el nombre, la región y los soldados", Toast.LENGTH_SHORT).show()
            }
        }

        // 2. LICENCIAR: borro el batallón que tenga el nombre escrito
        btnEliminar.setOnClickListener {
            val nombre = etNombre.text.toString().trim()

            if (nombre.isNotEmpty()) {
                val db = helper.writableDatabase
                // delete() devuelve cuántas filas ha borrado. El ? se cambia por el nombre
                val cantidad = db.delete("batallones", "nombre=?", arrayOf(nombre))
                db.close()

                etNombre.text.clear()
                etRegion.text.clear()
                etSoldados.text.clear()

                if (cantidad > 0) {
                    Toast.makeText(this, "Batallón licenciado del ejército", Toast.LENGTH_SHORT).show()
                    btnConsultar.performClick()
                } else {
                    Toast.makeText(this, "No existe ningún batallón con ese nombre", Toast.LENGTH_SHORT).show()
                }
            } else {
                etNombre.error = "Escribe el batallón que quieres licenciar"
            }
        }

        // 3. PASAR REVISTA: leo todos los batallones y los enseño en la consola
        btnConsultar.setOnClickListener {
            // Para leer me basta con abrirla en modo lectura
            val db = helper.readableDatabase
            val cursor = db.rawQuery("SELECT nombre, region, soldados FROM batallones ORDER BY soldados DESC", null)

            val sb = StringBuilder()
            sb.append("REPORTE DE FUERZAS OPERATIVAS:\n")
            sb.append("==============================\n\n")

            // Recorro el cursor fila a fila. Las columnas van por orden: 0 nombre, 1 region, 2 soldados
            if (cursor.moveToFirst()) {
                do {
                    val nombre = cursor.getString(0)
                    val region = cursor.getString(1)
                    val soldados = cursor.getInt(2)
                    sb.append("- $nombre ($region): $soldados soldados\n")
                } while (cursor.moveToNext())
            } else {
                sb.append("Las tierras están en calma. No hay batallones registrados.")
            }

            tvConsola.text = sb.toString()
            // Cierro el cursor y la base de datos para no dejar nada abierto
            cursor.close()
            db.close()
        }
    }
}
