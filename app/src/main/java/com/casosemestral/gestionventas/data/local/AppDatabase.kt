package com.casosemestral.gestionventas.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [VentaEntity::class, UsuarioEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun ventaDao(): VentaDao

    abstract fun usuarioDao(): UsuarioDao

    companion object {

        // Migración 1 -> 2: agrega la tabla "usuarios" SIN borrar las ventas ya guardadas
        val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `usuarios` (" +
                            "`usuario` TEXT NOT NULL, " +
                            "`clave` TEXT NOT NULL, " +
                            "`nombre` TEXT NOT NULL, " +
                            "`correo` TEXT NOT NULL, " +
                            "`rol` TEXT NOT NULL, " +
                            "PRIMARY KEY(`usuario`))"
                )
            }
        }

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(
            context: Context
        ): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance =
                    Room.databaseBuilder(
                        context.applicationContext,
                        AppDatabase::class.java,
                        "ventas_db"
                    )
                        .addMigrations(MIGRACION_1_2)
                        .build()

                INSTANCE = instance

                instance
            }
        }
    }
}
