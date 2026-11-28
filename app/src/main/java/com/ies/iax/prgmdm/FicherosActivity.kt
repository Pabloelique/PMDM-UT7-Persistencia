package com.ies.iax.prgmdm

import android.content.Context
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.io.FileNotFoundException

/**
 * Lab 2 UT7 - Los Pergaminos de la Ciudadela Blanca (almacenamiento interno).
 * Guardo y leo los pergaminos en la memoria interna de la app con
 * openFileOutput y openFileInput. Se guardan en data/data/com.ies.iax.prgmdm/files
 *
 * @autor Pablo Jiménez Jorquera
 * @fecha 18/11/2026
 * @modificado 28/11/2026 - lo dejo como el ejercicio de la parte 2 y paso lo externo a otra pantalla
 */
class FicherosActivity : AppCompatActivity() {

    private lateinit var etNombreArchivo: EditText
    private lateinit var etContenido: EditText
    private lateinit var btnEscribir: Button
    private lateinit var btnLeer: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_ficheros)

        etNombreArchivo = findViewById(R.id.etNombreArchivo)
        etContenido = findViewById(R.id.etContenidoFichero)
        btnEscribir = findViewById(R.id.btnEscribirFichero)
        btnLeer = findViewById(R.id.btnLeerFichero)

        // Botón de guardar: escribo el texto en un fichero interno
        btnEscribir.setOnClickListener {
            val nombre = etNombreArchivo.text.toString().trim()
            val texto = etContenido.text.toString()

            if (nombre.isNotEmpty()) {
                try {
                    // MODE_PRIVATE hace que solo mi app pueda ver el fichero y si ya existe lo sobrescribe.
                    // El .use { } cierra el flujo solo cuando termina, aunque salte un error
                    openFileOutput(nombre, Context.MODE_PRIVATE).use { flujoSalida ->
                        flujoSalida.write(texto.toByteArray())
                    }
                    Toast.makeText(this, "Pergamino guardado en files/", Toast.LENGTH_SHORT).show()
                    etContenido.text.clear()
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al escribir: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } else {
                etNombreArchivo.error = "Pon un nombre para el pergamino"
            }
        }

        // Botón de leer: abro el fichero interno y pongo su texto en pantalla
        btnLeer.setOnClickListener {
            val nombre = etNombreArchivo.text.toString().trim()

            if (nombre.isNotEmpty()) {
                try {
                    // Leo todo el fichero y lo paso a String. El .use { } también lo cierra al acabar
                    val textoLeido = openFileInput(nombre).bufferedReader().use { lector ->
                        lector.readText()
                    }
                    etContenido.setText(textoLeido)
                    Toast.makeText(this, "Pergamino leído", Toast.LENGTH_SHORT).show()
                } catch (e: FileNotFoundException) {
                    // Si el fichero no existe aviso en vez de que se cierre la app
                    etNombreArchivo.error = "Ese pergamino no existe en la ciudadela"
                    Toast.makeText(this, "Fichero no encontrado", Toast.LENGTH_SHORT).show()
                } catch (e: Exception) {
                    Toast.makeText(this, "Error al leer: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            } else {
                etNombreArchivo.error = "Pon el nombre del pergamino que quieres leer"
            }
        }
    }
}
