package com.example.data

import kotlinx.coroutines.flow.Flow

class RitmaRepository(
    private val patientDao: PatientDao,
    private val drugDao: DrugDao,
    private val reportDao: ReportDao
) {
    val allPatients: Flow<List<Patient>> = patientDao.getAllPatients()
    val allDrugs: Flow<List<Drug>> = drugDao.getAllDrugs()
    val allReports: Flow<List<Report>> = reportDao.getAllReports()

    suspend fun insertPatient(patient: Patient) {
        patientDao.insertPatient(patient)
    }

    suspend fun updatePatient(patient: Patient) {
        patientDao.updatePatient(patient)
    }

    suspend fun deletePatient(patient: Patient) {
        patientDao.deletePatient(patient)
    }

    suspend fun deletePatientById(id: Int) {
        patientDao.deletePatientById(id)
    }

    suspend fun insertDrug(drug: Drug) {
        drugDao.insertDrug(drug)
    }

    suspend fun updateDrug(drug: Drug) {
        drugDao.updateDrug(drug)
    }

    suspend fun deleteDrug(drug: Drug) {
        drugDao.deleteDrug(drug)
    }

    suspend fun deleteDrugById(id: Int) {
        drugDao.deleteDrugById(id)
    }

    suspend fun insertReport(report: Report) {
        reportDao.insertReport(report)
    }

    suspend fun updateReport(report: Report) {
        reportDao.updateReport(report)
    }

    suspend fun deleteReport(report: Report) {
        reportDao.deleteReport(report)
    }

    suspend fun deleteReportById(id: Int) {
        reportDao.deleteReportById(id)
    }
}
