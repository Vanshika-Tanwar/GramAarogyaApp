package com.example.gramaarogya.Screens.nearby

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.gramaarogya.Database.Clinic.SavedClinicDao
import com.example.gramaarogya.Database.Clinic.SavedClinicEntity
import com.example.gramaarogya.Models.Clinics
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SavedClinicViewModel(
    private val savedClinicDao: SavedClinicDao
) : ViewModel() {

    val savedClinics: StateFlow<List<SavedClinicEntity>> = savedClinicDao.getAllSavedClinicsFlow()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun toggleSaveClinic(clinic: Clinics) {
        viewModelScope.launch {
            val isSaved = savedClinicDao.isClinicSaved(clinic.title, clinic.address)
            if (isSaved) {
                savedClinicDao.deleteSavedClinic(clinic.title, clinic.address)
            } else {
                savedClinicDao.insertSavedClinic(
                    SavedClinicEntity(
                        title = clinic.title,
                        address = clinic.address,
                        phoneNo = clinic.phoneNo,
                        lat = clinic.lat,
                        lng = clinic.lng
                    )
                )
            }
        }
    }

    fun removeSavedClinic(clinic: SavedClinicEntity) {
        viewModelScope.launch {
            savedClinicDao.deleteSavedClinic(clinic.title, clinic.address)
        }
    }
}

class SavedClinicViewModelFactory(
    private val savedClinicDao: SavedClinicDao
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(SavedClinicViewModel::class.java)) {
            return SavedClinicViewModel(savedClinicDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
