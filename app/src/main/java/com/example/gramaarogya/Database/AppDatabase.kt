package com.example.gramaarogya.Database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.gramaarogya.Database.Clinic.SavedClinicDao
import com.example.gramaarogya.Database.Clinic.SavedClinicEntity
import com.example.gramaarogya.Database.User.UserDao
import com.example.gramaarogya.Database.User.UserEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        SavedClinicEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun savedClinicDao(): SavedClinicDao

    companion object {

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {

            return INSTANCE ?: synchronized(this) {

                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gram_aarogya_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()

                INSTANCE = instance

                seedDrinks(instance)

                instance
            }
        }

        private fun seedDrinks(database: AppDatabase) {

            CoroutineScope(Dispatchers.IO).launch {
            }
        }
    }
}
