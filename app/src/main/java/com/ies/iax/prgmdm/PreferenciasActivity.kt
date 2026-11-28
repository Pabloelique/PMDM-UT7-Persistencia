package com.ies.iax.prgmdm

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

/**
 * Lab 1 UT7 - El Registro de Guardias de la Ciudadela.
 * Guardo el nombre, el rango y el estado del soldado con SharedPreferences
 * en el fichero RegistroGuardia.xml y lo vuelvo a cargar en onResume().
 *
 * @autor Pablo Jiménez Jorquera
 * @fecha 18/11/2026
 * @modificado 18/11/2026 - guardo y cargo los datos con SharedPreferences
 * @modificado 28/11/2026 - lo dejo más parecido al ejercicio resuelto 1 de clase
 */
class PreferenciasActivity : AppCompatActivity() {

    private lateinit var etSoldado: EditText
    private lateinit var spRango: Spinner
    private lateinit var swEstado: Switch
    private lateinit var btnGuardar: Button
    private lateinit var tvUltimoRegistro: TextView

    // Aquí guardo la posición que está elegida en el Spinner (0 Recluta, 1 Capitán, 2 Veterano)
    private var rangoSeleccionado = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preferencias)

        etSoldado = findViewById(R.id.etSoldado)
        spRango = findViewById(R.id.spRango)
        swEstado = findViewById(R.id.swEstado)
        btnGuardar = findViewById(R.id.btnGuardarPref)
        tvUltimoRegistro = findViewById(R.id.tvUltimoRegistro)

        // Relleno el Spinner con un ArrayAdapter usando los rangos que tengo en strings.xml
        val rangos = resources.getStringArray(R.array.rangos)
        val adaptador = ArrayAdapter(this, android.R.layout.simple_list_item_1, rangos)
        spRango.adapter = adaptador

        // Cada vez que elijo un rango me guardo su posición
        spRango.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                rangoSeleccionado = position
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {}
        }

        // Cuando cambio el Switch le cambio también el texto
        swEstado.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                swEstado.text = "En Guardia"
            } else {
                swEstado.text = "En Reposo"
            }
        }

        // Al pulsar el botón guardo los datos si el nombre no está vacío
        btnGuardar.setOnClickListener {
            val nombre = etSoldado.text.toString().trim()

            if (nombre.isNotEmpty()) {
                guardarPreferencias(nombre, rangoSeleccionado, swEstado.isChecked)
                // Después del apply() ya puedo limpiar el EditText
                etSoldado.text.clear()
                actualizarUltimoRegistro()
                Toast.makeText(this, "Datos guardados en RegistroGuardia.xml", Toast.LENGTH_SHORT).show()
            } else {
                etSoldado.error = "El nombre no puede estar vacío"
            }
        }
    }

    // Cargo los datos en onResume() porque se ejecuta cada vez que la pantalla vuelve
    // a estar visible (al abrir la app, después de una llamada, al desbloquear...)
    override fun onResume() {
        super.onResume()
        cargarPreferencias()
        actualizarUltimoRegistro()
    }

    private fun guardarPreferencias(nombre: String, rango: Int, enGuardia: Boolean) {
        val prefs = getSharedPreferences("RegistroGuardia", Context.MODE_PRIVATE)
        val editor = prefs.edit()
        editor.putString("KEY_SOLDADO", nombre)
        editor.putInt("KEY_RANGO", rango)
        editor.putBoolean("KEY_ESTADO", enGuardia)
        // Uso apply() y no commit() porque apply() guarda en segundo plano y no bloquea la pantalla
        editor.apply()
    }

    private fun cargarPreferencias() {
        val prefs = getSharedPreferences("RegistroGuardia", Context.MODE_PRIVATE)

        // Si no hay nada guardado uso los valores por defecto: vacío, Recluta y En Reposo
        val nombre = prefs.getString("KEY_SOLDADO", "")
        val rango = prefs.getInt("KEY_RANGO", 0)
        val enGuardia = prefs.getBoolean("KEY_ESTADO", false)

        // Pongo en el formulario lo que había guardado
        etSoldado.setText(nombre)
        spRango.setSelection(rango)
        swEstado.isChecked = enGuardia
    }

    private fun actualizarUltimoRegistro() {
        val prefs = getSharedPreferences("RegistroGuardia", Context.MODE_PRIVATE)
        val nombre = prefs.getString("KEY_SOLDADO", "Ninguno")
        val rango = prefs.getInt("KEY_RANGO", 0)
        val enGuardia = prefs.getBoolean("KEY_ESTADO", false)

        // Saco el nombre del rango del propio Spinner
        val nombreRango = spRango.getItemAtPosition(rango).toString()
        var estado = "En Reposo"
        if (enGuardia) {
            estado = "En Guardia"
        }

        // Si todavía no se ha guardado nada solo pongo Ninguno
        if (nombre == "Ninguno") {
            tvUltimoRegistro.text = "Último soldado guardado: Ninguno"
        } else {
            tvUltimoRegistro.text = "Último soldado guardado: $nombre - $nombreRango - $estado"
        }
    }
}
