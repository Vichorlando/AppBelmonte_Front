package com.example.movilbelmonte.dao

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.movilbelmonte.model.Comuna
import com.example.movilbelmonte.model.Conductor
import com.example.movilbelmonte.model.Direccion
import com.example.movilbelmonte.model.EstadoSolicitud
import com.example.movilbelmonte.model.EstadoViaje
import com.example.movilbelmonte.model.HistorialEstado
import com.example.movilbelmonte.model.Marca
import com.example.movilbelmonte.model.ModeloVehiculo
import com.example.movilbelmonte.model.Pasajero
import com.example.movilbelmonte.model.Region
import com.example.movilbelmonte.model.Rol
import com.example.movilbelmonte.model.SolicitudTraslado
import com.example.movilbelmonte.model.Usuario
import com.example.movilbelmonte.model.Vehiculo
import com.example.movilbelmonte.model.Viaje

@Database(
    entities = [
        Rol::class,
        Marca::class,
        Region::class,
        Pasajero::class,
        EstadoSolicitud::class,
        EstadoViaje::class,
        Usuario::class,
        ModeloVehiculo::class,
        Comuna::class,
        Vehiculo::class,
        Direccion::class,
        Conductor::class,
        HistorialEstado::class,
        SolicitudTraslado::class,
        Viaje::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    // Nivel 0
    abstract fun rolDao(): RolDao
    abstract fun marcaDao(): MarcaDao
    abstract fun regionDao(): RegionDao
    abstract fun pasajeroDao(): PasajeroDao
    abstract fun estadoSolicitudDao(): EstadoSolicitudDao
    abstract fun estadoViajeDao(): EstadoViajeDao

    // Nivel 1
    abstract fun usuarioDao(): UsuarioDao
    abstract fun modeloVehiculoDao(): ModeloVehiculoDao
    abstract fun comunaDao(): ComunaDao
    abstract fun vehiculoDao(): VehiculoDao
    abstract fun direccionDao(): DireccionDao

    // Nivel 2, 3 y 4
    abstract fun conductorDao(): ConductorDao
    abstract fun historialEstadoDao(): HistorialEstadoDao
    abstract fun solicitudTrasladoDao(): SolicitudTrasladoDao
    abstract fun viajeDao(): ViajeDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "movil_belmonte_db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}