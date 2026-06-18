package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hymns")
data class Hymn(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val number: Int,
    val title: String,
    val lyrics: String,
    val category: String? = null,
    val author: String? = null,
    val observations: String? = null,
    val isFavorite: Boolean = false,
    val dateCreated: Long = System.currentTimeMillis(),
    val audioPath: String? = null
)
