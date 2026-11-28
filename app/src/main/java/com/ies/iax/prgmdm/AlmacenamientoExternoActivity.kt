package com.ies.iax.prgmdm

import android.os.Bundle
import android.os.Environment
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.File

/**
 * Lab 2 UT7 - Los Pergaminos de la Ciudadela Blanca (almacenamiento externo privado).
 * Guardo y leo los mapas de campaña en la carpeta Documents de mi app en la memoria externa:
 * sdcard/Android/data/com.ies.iax.prgmdm/files/Documents
 *
 * @autor Pablo Jiménez Jorquera
 * @fecha 28/11/2026
 */
class AlmacenamientoExternoActivity : AppCompatActivity() {

    private lateinit var etNombreMapa: EditText
    private lateinit var etCoordenadas: EditText
    private lateinit var btnGuardar: Button
    private lateinit var btnLeer: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_externo)

        etNombreMapa = findViewById(R.id.etNombreMapa)
        etCoordenadas = findViewById(R.id.etCoordenadasMapa)
        btnGuardar = findViewById(R.id.btnEscribirExterno)
        btnLeer = findViewById(R.id.btnLeerExterno)

        // Botón de guardar el mapa en la memoria externa
        btnGuardar.setOnClickListener {
            val nombre = etNombreMapa.text.toString().trim()
            val contenido = etCoordenadas.text.toString()

            // Antes de escribir compruebo que la memoria externa está montada
            if (!esAlmacenamientoExternoEscribible()) {
                Toast.makeText(this, "Error: la memoria externa no está montada", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (nombre.isNotEmpty()) {
                try {
                    // Carpeta Documents de mi app. No hace falta pedir permisos en el Manifest
                    // porque es una carpeta privada de la app y se borra al desinstalarla
                    val rutaDirectorio = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                    val archivo = File(rutaDirectorio, nombre)
                    archivo.writeText(contenido)
                    Toast.makeText(this, "Mapa guardado en Android/data/.../Documents/", Toast.LENGTH_SHORT).show()
                    etCoordenadas.text.clear()
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al escribir: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } else {
                etNombreMapa.error = "Pon el nombre del mapa"
            }
        }

        // Botón de leer el mapa de la memoria externa
        btnLeer.setOnClickListener {
            val nombre = etNombreMapa.text.toString().trim()

            // Para leer me vale aunque la memoria esté en solo lectura
            if (!esAlmacenamientoExternoLeible()) {
                Toast.makeText(this, "Error: no se puede leer la memoria externa", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            if (nombre.isNotEmpty()) {
                try {
                    val rutaDirectorio = getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                    val archivo = File(rutaDirectorio, nombre)

                    // Miro si el fichero existe antes de leerlo
                    if (archivo.exists()) {
                        etCoordenadas.setText(archivo.readText())
                        Toast.makeText(this, "Mapa cargado", Toast.LENGTH_SHORT).show()
                    } else {
                        etNombreMapa.error = "Ese mapa no existe en este sector"
                    }
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al leer: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } else {
                etNombreMapa.error = "Pon el nombre del mapa que quieres leer"
            }
        }
    }

    // Devuelve true si la memoria externa está montada y se puede escribir
    private fun esAlmacenamientoExternoEscribible(): Boolean {
        val estado = Environment.getExternalStorageState()
        return Environment.MEDIA_MOUNTED == estado
    }

    // Devuelve true si se puede leer (montada normal o en solo lectura)
    private fun esAlmacenamientoExternoLeible(): Boolean {
        val estado = Environment.getExternalStorageState()
        return Environment.MEDIA_MOUNTED == estado || Environment.MEDIA_MOUNTED_READ_ONLY == estado
    }
}
