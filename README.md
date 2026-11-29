# PMDM - UT7 Persistencia de Datos

Pablo Jiménez Jorquera - 2º DAM - Programación Multimedia y Dispositivos Móviles - IES Alfonso X

Proyecto Android en Kotlin (paquete `com.ies.iax.prgmdm`). Cada laboratorio está en su propia rama:

| Rama | Laboratorio | Qué se trabaja |
|------|-------------|----------------|
| `lab1` | El Registro de Guardias de la Ciudadela | SharedPreferences |
| `lab2` | Los Pergaminos de la Ciudadela Blanca | Ficheros internos y externos |
| `lab3` | El Censo del Ejército Real | Base de datos SQLite |

## Lab 1 - El Registro de Guardias de la Ciudadela

`PreferenciasActivity.kt` guarda los datos del soldado con SharedPreferences en `RegistroGuardia.xml` y los carga en `onResume()`.

| Control | Tipo | Clave | Valores |
|---------|------|-------|---------|
| Nombre (EditText) | String | `KEY_SOLDADO` | Texto, no vacío |
| Rango (Spinner) | Int | `KEY_RANGO` | 0 Recluta, 1 Capitán, 2 Veterano |
| Estado (Switch) | Boolean | `KEY_ESTADO` | true En Guardia, false En Reposo |

Prueba: Aragorn, Veterano, En Guardia. Pulsar el botón, cerrar la app desde el administrador de tareas y volver a abrirla. El formulario sale relleno.

El fichero se ve en Device File Explorer: `data/data/com.ies.iax.prgmdm/shared_prefs/RegistroGuardia.xml`

## Lab 2 - Los Pergaminos de la Ciudadela Blanca

Sigue desde el Lab 1. En el menú hay dos botones nuevos:

- Los Pergaminos (interno), `FicherosActivity.kt`: `openFileOutput` y `openFileInput` con `Context.MODE_PRIVATE` y `.use { }` para cerrar el flujo. Si el fichero no existe se captura `FileNotFoundException`.
- Mapa de Fronteras (externo), `AlmacenamientoExternoActivity.kt`: `getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)`. Antes de escribir o leer se comprueba `Environment.getExternalStorageState()` y antes de leer se mira `.exists()`.

Prueba: escribir el reporte de Faramir y guardarlo como `cronica.txt` en el interno y como `mapa_oeste.txt` en el externo. Después leer los dos y probar un nombre que no existe.

Device File Explorer:

- Interno: `data/data/com.ies.iax.prgmdm/files/cronica.txt`
- Externo: `sdcard/Android/data/com.ies.iax.prgmdm/files/Documents/mapa_oeste.txt`

## Lab 3 - El Censo del Ejército Real (esta rama)

Sigue desde el Lab 2. En el menú hay un botón nuevo que abre `SQLiteActivity.kt`.

- `AdminSQLiteOpenHelper.kt`: crea la base de datos `ejercito.db` con la tabla `batallones` (nombre TEXT PRIMARY KEY, soldados INTEGER NOT NULL).
- Reclutar: `insertWithOnConflict` con `CONFLICT_REPLACE` (si el batallón ya existe se actualiza).
- Licenciar: `delete("batallones", "nombre=?", ...)`.
- Pasar revista: `rawQuery` con `ORDER BY soldados DESC` y recorrido del `Cursor`.
- La base de datos y el cursor se cierran siempre en un `finally`.

La tabla se puede ver con App Inspection > Database Inspector (ejercito.db > batallones).
