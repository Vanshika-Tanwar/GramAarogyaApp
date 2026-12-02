package com.example.gramaarogya.Database.Clinic

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_clinics")
data class SavedClinicEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String = "",
    val address: String = "",
    val phoneNo: Long = 0L,
    val lat: Double = 0.0,
    val lng: Double = 0.0
)
