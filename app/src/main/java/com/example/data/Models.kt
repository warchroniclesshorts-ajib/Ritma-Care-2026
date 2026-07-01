package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "patients")
data class Patient(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val fullName: String,
    val major: String,
    val semester: String,
    val roomNumber: String,
    val requestedMedicine: String,
    val createdAt: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "drugs")
data class Drug(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val stock: Int,
    val unit: String, // e.g. Tablet, Botol, Kapsul, ml
    val description: String,
    val createdAt: Long = System.currentTimeMillis()
) : Serializable

@Entity(tableName = "reports")
data class Report(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val patientName: String,
    val diagnosis: String,
    val medicationGiven: String,
    val notes: String,
    val date: String, // format: YYYY-MM-DD
    val createdAt: Long = System.currentTimeMillis()
) : Serializable
