package com.pycompany.smartcontactmanager

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "contacts",
    indices = [
        Index(value = ["firstName"]),
        Index(value = ["lastName"])
    ]
)
data class Contact(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val firstName: String,
    val lastName: String,
    val phone: String,
    val email: String = "",
    val category: String = "Personal",
    val createdAt: Long = System.currentTimeMillis()
)