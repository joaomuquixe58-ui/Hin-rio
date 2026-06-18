package com.example.data

import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject

class HymnRepository(private val hymnDao: HymnDao) {
    val allHymns: Flow<List<Hymn>> = hymnDao.getAllHymns()

    fun getHymnById(id: Int): Flow<Hymn?> = hymnDao.getHymnById(id)

    suspend fun insert(hymn: Hymn): Long = hymnDao.insertHymn(hymn)

    suspend fun update(hymn: Hymn) = hymnDao.updateHymn(hymn)

    suspend fun delete(hymn: Hymn) = hymnDao.deleteHymn(hymn)

    suspend fun deleteById(id: Int) = hymnDao.deleteHymnById(id)

    suspend fun toggleFavorite(id: Int, isFav: Boolean) = hymnDao.updateFavoriteStatus(id, isFav)

    suspend fun clearAll() = hymnDao.clearAllHymns()

    // Export hymns to JSON String
    fun exportBackup(hymnsList: List<Hymn>): String {
        val root = JSONObject()
        val array = JSONArray()
        for (h in hymnsList) {
            val obj = JSONObject()
            obj.put("n", h.number)
            obj.put("t", h.title)
            obj.put("l", h.lyrics)
            obj.put("c", h.category ?: "")
            obj.put("a", h.author ?: "")
            obj.put("o", h.observations ?: "")
            obj.put("f", h.isFavorite)
            obj.put("ap", h.audioPath ?: "")
            array.put(obj)
        }
        root.put("hymns", array)
        root.put("version", 2)
        root.put("exportedAt", System.currentTimeMillis())
        return root.toString(2)
    }

    // Import hymns from JSON String
    suspend fun importBackup(jsonString: String): Result<Int> {
        return try {
            val root = JSONObject(jsonString)
            val array = root.getJSONArray("hymns")
            var count = 0
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                val hymn = Hymn(
                    number = obj.getInt("n"),
                    title = obj.getString("t"),
                    lyrics = obj.getString("l"),
                    category = obj.optString("c").takeIf { it.isNotEmpty() },
                    author = obj.optString("a").takeIf { it.isNotEmpty() },
                    observations = obj.optString("o").takeIf { it.isNotEmpty() },
                    isFavorite = obj.optBoolean("f", false),
                    audioPath = obj.optString("ap").takeIf { it.isNotEmpty() }
                )
                hymnDao.insertHymn(hymn)
                count++
            }
            Result.success(count)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
