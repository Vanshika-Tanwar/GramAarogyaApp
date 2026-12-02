package com.example.gramaarogya.Database.Clinic

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedClinicDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedClinic(clinic: SavedClinicEntity)

    @Query("DELETE FROM saved_clinics WHERE title = :title AND address = :address")
    suspend fun deleteSavedClinic(title: String, address: String)

    @Query("SELECT * FROM saved_clinics ORDER BY id DESC")
    fun getAllSavedClinicsFlow(): Flow<List<SavedClinicEntity>>

    @Query("SELECT * FROM saved_clinics ORDER BY id DESC")
    suspend fun getAllSavedClinics(): List<SavedClinicEntity>

    @Query("SELECT EXISTS(SELECT 1 FROM saved_clinics WHERE title = :title AND address = :address)")
    suspend fun isClinicSaved(title: String, address: String): Boolean
}
