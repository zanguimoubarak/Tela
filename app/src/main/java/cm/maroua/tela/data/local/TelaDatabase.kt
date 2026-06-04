package cm.maroua.tela.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TelaClientEntity::class,
        TelaOrderEntity::class,
        TelaMeasurementEntity::class,
        TelaProgressStepEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class TelaDatabase : RoomDatabase() {
    abstract fun clientDao(): TelaClientDao
    abstract fun orderDao(): TelaOrderDao
    abstract fun measurementDao(): TelaMeasurementDao
    abstract fun progressStepDao(): TelaProgressStepDao

    companion object {
        @Volatile
        private var instance: TelaDatabase? = null

        fun getInstance(context: Context): TelaDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                TelaDatabase::class.java,
                "tela.db",
            ).build().also { instance = it }
        }
    }
}
