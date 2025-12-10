package sgr.dam.sqlite_libros

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import android.provider.BaseColumns

class MainActivity : ComponentActivity() {

    private val TAG_LOG = "miDebug"
    private lateinit var dbHelper: LibroDbHelper
    private lateinit var db: SQLiteDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d(TAG_LOG, "----- INICIO DE LA APP -----")

        // Crear helper y abrir base de datos
        dbHelper = LibroDbHelper(this)
        db = dbHelper.writableDatabase
        Log.d(TAG_LOG, "Base de datos abierta correctamente")

        // Insertar libros
        insertarLibro("El Quijote", "Miguel de Cervantes", 10)
        insertarLibro("1984", "George Orwell", 9)
        insertarLibro("Cien Años de Soledad", "Gabriel García Márquez", 10)

        // Mostrar libros
        Log.d(TAG_LOG, "Mostrando todos los libros:")
        mostrarLibros()

        // Actualizar puntuación
        actualizarPuntuacion("1984", 10)

        // Mostrar libros después de actualizar
        Log.d(TAG_LOG, "Mostrando todos los libros después de actualizar:")
        mostrarLibros()
    }

    override fun onDestroy() {
        super.onDestroy()
        dbHelper.close()
        Log.d(TAG_LOG, "Base de datos cerrada en onDestroy")
    }


    /**
     * Clase interna
     * Define la estructura de la tabla de libros
     */
    object LibroContract {
        object LibroEntry : BaseColumns {
            const val TABLE_NAME = "libros"
            const val COLUMN_NAME_TITULO = "titulo"
            const val COLUMN_NAME_AUTOR = "autor"
            const val COLUMN_NAME_PUNTUACION = "puntuacion"
        }
    }

    /**
     * Base de datos SQLite
     */
    class LibroDbHelper(context: MainActivity) :
        SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

        private val TAG_LOG = "miDebugBD"
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(SQL_CREATE_ENTRIES) //Crear tabla
            Log.d(TAG_LOG, "Tabla LIBROS creada")
        }

        //Borrar tabla existente y volver a crearla
        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            db.execSQL(SQL_DELETE_ENTRIES)
            Log.d(TAG_LOG, "Tabla 'libros' eliminada por upgrade")
            onCreate(db)
        }

        //
        override fun onDowngrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
            onUpgrade(db, oldVersion, newVersion)
        }

        companion object {
            const val DATABASE_VERSION = 1
            const val DATABASE_NAME = "Libros.db"

            private const val SQL_CREATE_ENTRIES =
                "CREATE TABLE ${LibroContract.LibroEntry.TABLE_NAME} (" +
                        "${BaseColumns._ID} INTEGER PRIMARY KEY," +
                        "${LibroContract.LibroEntry.COLUMN_NAME_TITULO}TEXT," +
                        "${LibroContract.LibroEntry.COLUMN_NAME_AUTOR} TEXT," +
                        "${LibroContract.LibroEntry.COLUMN_NAME_PUNTUACION} INTEGER)"

            private const val SQL_DELETE_ENTRIES =
                "DROP TABLE IF EXISTS ${LibroContract.LibroEntry.TABLE_NAME}"
        }
    }


    //Inserta libro
    private fun insertarLibro(titulo: String, autor: String, puntuacion: Int) {
        val values = ContentValues().apply {
            put(LibroContract.LibroEntry.COLUMN_NAME_TITULO, titulo)
            put(LibroContract.LibroEntry.COLUMN_NAME_AUTOR, autor)
            put(LibroContract.LibroEntry.COLUMN_NAME_PUNTUACION, puntuacion)
        }
        val id = db.insertWithOnConflict(
            LibroContract.LibroEntry.TABLE_NAME,
            null,
            values,
            SQLiteDatabase.CONFLICT_IGNORE
        )
        Log.d(TAG_LOG, "Intento insertar: $titulo, ID resultante: $id")
    }

    private fun actualizarPuntuacion(titulo: String, nuevaPuntuacion: Int) {
        val values = ContentValues().apply {
            put(LibroContract.LibroEntry.COLUMN_NAME_PUNTUACION, nuevaPuntuacion)
        }
        val selection = "${LibroContract.LibroEntry.COLUMN_NAME_TITULO} = ?"
        val selectionArgs = arrayOf(titulo)
        val count = db.update(LibroContract.LibroEntry.TABLE_NAME, values, selection, selectionArgs)
        Log.d(TAG_LOG, "Puntuación actualizada, filas modificadas: $count")
    }

    private fun seleccionarLibros(): List<Libro> {
        val projection = arrayOf(
            BaseColumns._ID,
            LibroContract.LibroEntry.COLUMN_NAME_TITULO,
            LibroContract.LibroEntry.COLUMN_NAME_AUTOR,
            LibroContract.LibroEntry.COLUMN_NAME_PUNTUACION
        )

        val cursor = db.query(
            LibroContract.LibroEntry.TABLE_NAME,
            projection,
            null,
            null,
            null,
            null,
            null
        )

        val lista = mutableListOf<Libro>()
        with(cursor) {
            while (moveToNext()) {
                val id = getLong(getColumnIndexOrThrow(BaseColumns._ID))
                val titulo = getString(getColumnIndexOrThrow(LibroContract.LibroEntry.COLUMN_NAME_TITULO))
                val autor = getString(getColumnIndexOrThrow(LibroContract.LibroEntry.COLUMN_NAME_AUTOR))
                val puntuacion = getInt(getColumnIndexOrThrow(LibroContract.LibroEntry.COLUMN_NAME_PUNTUACION))
                lista.add(Libro(id, titulo, autor, puntuacion))
            }
        }
        cursor.close()
        return lista
    }

    private fun mostrarLibros() {
        val libros = seleccionarLibros()
        if (libros.isEmpty()) {
            Log.d(TAG_LOG, "No hay libros en la base de datos")
        } else {
            for (libro in libros) {
                Log.d(TAG_LOG, libro.toString())
            }
        }
    }

    data class Libro(val id: Long, val titulo: String, val autor: String, val puntuacion: Int)
}
