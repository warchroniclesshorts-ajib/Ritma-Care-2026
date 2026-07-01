package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.Drug
import com.example.data.Patient
import com.example.data.Report
import com.example.data.RitmaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RitmaViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: RitmaRepository

    // Auth States
    private val _isLoggedIn = MutableStateFlow(false)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    // Theme States
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    fun toggleDarkMode() {
        _isDarkMode.value = !_isDarkMode.value
    }

    private val _loginError = MutableStateFlow<String?>(null)
    val loginError: StateFlow<String?> = _loginError.asStateFlow()

    // Observable states from Database
    val patients: StateFlow<List<Patient>>
    val drugs: StateFlow<List<Drug>>
    val reports: StateFlow<List<Report>>

    init {
        val database = AppDatabase.getDatabase(application)
        repository = RitmaRepository(
            database.patientDao(),
            database.drugDao(),
            database.reportDao()
        )

        patients = repository.allPatients.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        drugs = repository.allDrugs.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        reports = repository.allReports.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Seed data if empty
        viewModelScope.launch {
            checkAndSeedData()
        }
    }

    private suspend fun checkAndSeedData() {
        val currentPatients = repository.allPatients.first()
        if (currentPatients.isEmpty()) {
            // Seed Patients
            repository.insertPatient(Patient(fullName = "Budi Santoso", major = "Teknik Informatika", semester = "6", roomNumber = "Kamar 102", requestedMedicine = "Paracetamol 500mg"))
            repository.insertPatient(Patient(fullName = "Siti Rahma", major = "Farmasi", semester = "4", roomNumber = "Kamar 205", requestedMedicine = "Antasida Doen"))
            repository.insertPatient(Patient(fullName = "Ahmad Fauzi", major = "Teknik Elektro", semester = "2", roomNumber = "Kamar 301", requestedMedicine = "OBH Syrup"))
        }

        val currentDrugs = repository.allDrugs.first()
        if (currentDrugs.isEmpty()) {
            // Seed Drugs
            repository.insertDrug(Drug(name = "Paracetamol 500mg", stock = 150, unit = "Tablet", description = "Meredakan demam, pusing, dan nyeri ringan"))
            repository.insertDrug(Drug(name = "Amoxicillin 500mg", stock = 80, unit = "Tablet", description = "Antibiotik spektrum luas untuk infeksi bakteri"))
            repository.insertDrug(Drug(name = "Antasida Doen", stock = 200, unit = "Tablet", description = "Mengurangi gejala maag dan asam lambung berlebih"))
            repository.insertDrug(Drug(name = "OBH Syrup", stock = 25, unit = "Botol", description = "Meredakan batuk berdahak dan menghangatkan tenggorokan"))
            repository.insertDrug(Drug(name = "Vitamin C 1000mg", stock = 300, unit = "Tablet", description = "Suplemen untuk menjaga daya tahan tubuh"))
        }

        val currentReports = repository.allReports.first()
        if (currentReports.isEmpty()) {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val today = sdf.format(Date())
            // Seed Reports
            repository.insertReport(Report(patientName = "Budi Santoso", diagnosis = "Demam tinggi dan sakit kepala sejak semalam", medicationGiven = "Paracetamol 500mg (3x1)", notes = "Pasien diinstruksikan istirahat total dan banyak minum air hangat.", date = today))
            repository.insertReport(Report(patientName = "Siti Rahma", diagnosis = "Nyeri ulu hati lambung kambuh", medicationGiven = "Antasida Doen (3x1 sebelum makan)", notes = "Hindari makanan pedas dan asam selama beberapa hari.", date = today))
        }
    }

    // Auth Actions
    fun login(username: String, emailOrPass: String): Boolean {
        if (username.trim() == "admin" && emailOrPass == "ritmacare2026") {
            _isLoggedIn.value = true
            _loginError.value = null
            return true
        } else {
            _loginError.value = "Username atau password salah!"
            return false
        }
    }

    fun logout() {
        _isLoggedIn.value = false
    }

    fun clearLoginError() {
        _loginError.value = null
    }

    // CRUD Patient
    fun addPatient(fullName: String, major: String, semester: String, roomNumber: String, requestedMedicine: String) {
        viewModelScope.launch {
            repository.insertPatient(
                Patient(
                    fullName = fullName,
                    major = major,
                    semester = semester,
                    roomNumber = roomNumber,
                    requestedMedicine = requestedMedicine
                )
            )
        }
    }

    fun updatePatient(id: Int, fullName: String, major: String, semester: String, roomNumber: String, requestedMedicine: String) {
        viewModelScope.launch {
            repository.updatePatient(
                Patient(
                    id = id,
                    fullName = fullName,
                    major = major,
                    semester = semester,
                    roomNumber = roomNumber,
                    requestedMedicine = requestedMedicine
                )
            )
        }
    }

    fun deletePatient(patient: Patient) {
        viewModelScope.launch {
            repository.deletePatient(patient)
        }
    }

    fun deletePatientById(id: Int) {
        viewModelScope.launch {
            repository.deletePatientById(id)
        }
    }

    // CRUD Drug
    fun addDrug(name: String, stock: Int, unit: String, description: String) {
        viewModelScope.launch {
            repository.insertDrug(
                Drug(
                    name = name,
                    stock = stock,
                    unit = unit,
                    description = description
                )
            )
        }
    }

    fun updateDrug(id: Int, name: String, stock: Int, unit: String, description: String) {
        viewModelScope.launch {
            repository.updateDrug(
                Drug(
                    id = id,
                    name = name,
                    stock = stock,
                    unit = unit,
                    description = description
                )
            )
        }
    }

    fun deleteDrug(drug: Drug) {
        viewModelScope.launch {
            repository.deleteDrug(drug)
        }
    }

    fun deleteDrugById(id: Int) {
        viewModelScope.launch {
            repository.deleteDrugById(id)
        }
    }

    // CRUD Report
    fun addReport(patientName: String, diagnosis: String, medicationGiven: String, notes: String, date: String) {
        viewModelScope.launch {
            repository.insertReport(
                Report(
                    patientName = patientName,
                    diagnosis = diagnosis,
                    medicationGiven = medicationGiven,
                    notes = notes,
                    date = date
                )
            )
        }
    }

    fun updateReport(id: Int, patientName: String, diagnosis: String, medicationGiven: String, notes: String, date: String) {
        viewModelScope.launch {
            repository.updateReport(
                Report(
                    id = id,
                    patientName = patientName,
                    diagnosis = diagnosis,
                    medicationGiven = medicationGiven,
                    notes = notes,
                    date = date
                )
            )
        }
    }

    fun deleteReport(report: Report) {
        viewModelScope.launch {
            repository.deleteReport(report)
        }
    }

    fun deleteReportById(id: Int) {
        viewModelScope.launch {
            repository.deleteReportById(id)
        }
    }
}
