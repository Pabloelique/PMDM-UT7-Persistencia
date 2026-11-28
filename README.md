# PMDM - UT7 Persistencia de Datos

Pablo Jiménez Jorquera - 2º DAM - Programación Multimedia y Dispositivos Móviles - IES Alfonso X

Proyecto Android en Kotlin (paquete `com.ies.iax.prgmdm`). Cada laboratorio está en su propia rama:

| Rama | Laboratorio | Qué se trabaja |
|------|-------------|----------------|
| `lab1` | El Registro de Guardias de la Ciudadela | SharedPreferences |
| `lab2` | Los Pergaminos de la Ciudadela Blanca | Ficheros internos y externos |
| `lab3` | El Censo de la Guardia Real | Base de datos SQLite |

## Lab 1 - El Registro de Guardias de la Ciudadela (esta rama)

`PreferenciasActivity.kt` guarda los datos del soldado con SharedPreferences en `RegistroGuardia.xml` y los carga en `onResume()`.

| Control | Tipo | Clave | Valores |
|---------|------|-------|---------|
| Nombre (EditText) | String | `KEY_SOLDADO` | Texto, no vacío |
| Rango (Spinner) | Int | `KEY_RANGO` | 0 Recluta, 1 Capitán, 2 Veterano |
| Estado (Switch) | Boolean | `KEY_ESTADO` | true En Guardia, false En Reposo |

Prueba: Aragorn, Veterano, En Guardia. Pulsar el botón, cerrar la app desde el administrador de tareas y volver a abrirla. El formulario sale relleno.

El fichero se ve en Device File Explorer: `data/data/com.ies.iax.prgmdm/shared_prefs/RegistroGuardia.xml`
