package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface HymnDao {
    @Query("SELECT * FROM hymns ORDER BY number ASC")
    fun getAllHymns(): Flow<List<Hymn>>

    @Query("SELECT * FROM hymns WHERE id = :id LIMIT 1")
    fun getHymnById(id: Int): Flow<Hymn?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHymn(hymn: Hymn): Long

    @Update
    suspend fun updateHymn(hymn: Hymn)

    @Delete
    suspend fun deleteHymn(hymn: Hymn)

    @Query("DELETE FROM hymns WHERE id = :id")
    suspend fun deleteHymnById(id: Int)

    @Query("UPDATE hymns SET isFavorite = :isFav WHERE id = :id")
    suspend fun updateFavoriteStatus(id: Int, isFav: Boolean)

    @Query("DELETE FROM hymns")
    suspend fun clearAllHymns()
}
