package com.example.ui

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Hymn
import com.example.data.HymnDatabase
import com.example.data.HymnRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class SortOrder {
    NUMBER_ASC,
    NUMBER_DESC,
    TITLE_ASC,
    TITLE_DESC,
    CATEGORY
}

class HymnViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: HymnRepository
    private val prefs = application.getSharedPreferences("hinario_prefs", Context.MODE_PRIVATE)

    val searchQuery = MutableStateFlow("")
    val sortOrder = MutableStateFlow(SortOrder.NUMBER_ASC)
    
    // User preferences
    val fontScale = MutableStateFlow(prefs.getFloat("font_scale", 1.0f))
    val darkTheme = MutableStateFlow(
        if (prefs.contains("dark_theme")) prefs.getBoolean("dark_theme", false) else null
    )

    // SnackBar feedback
    private val _message = MutableSharedFlow<String>()
    val message = _message.asSharedFlow()

    init {
        val database = HymnDatabase.getDatabase(application)
        repository = HymnRepository(database.hymnDao())
    }

    // Reactive list of filtered of hymns
    val hymns: StateFlow<List<Hymn>> = combine(
        repository.allHymns,
        searchQuery,
        sortOrder
    ) { list, query, sort ->
        var result = list
        if (query.isNotEmpty()) {
            result = result.filter {
                it.title.contains(query, ignoreCase = true) ||
                it.number.toString().contains(query) ||
                (it.category?.contains(query, ignoreCase = true) ?: false) ||
                (it.author?.contains(query, ignoreCase = true) ?: false)
            }
        }
        when (sort) {
            SortOrder.NUMBER_ASC -> result.sortedBy { it.number }
            SortOrder.NUMBER_DESC -> result.sortedByDescending { it.number }
            SortOrder.TITLE_ASC -> result.sortedBy { it.title.lowercase() }
            SortOrder.TITLE_DESC -> result.sortedByDescending { it.title.lowercase() }
            SortOrder.CATEGORY -> result.sortedWith(
                compareBy<Hymn> { it.category?.lowercase() ?: "zzz" }
                    .thenBy { it.number }
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteHymns: StateFlow<List<Hymn>> = hymns.map { list ->
        list.filter { it.isFavorite }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Fetch individual hymn flow
    fun getHymnById(id: Int): Flow<Hymn?> {
        return repository.getHymnById(id)
    }

    fun showMessage(msg: String) {
        viewModelScope.launch {
            _message.emit(msg)
        }
    }

    // CRUD operations
    fun addHymn(number: Int, title: String, lyrics: String, category: String?, author: String?, observations: String?, audioPath: String? = null) {
        viewModelScope.launch {
            val hymn = Hymn(
                number = number,
                title = title,
                lyrics = lyrics,
                category = category?.trim()?.takeIf { it.isNotEmpty() },
                author = author?.trim()?.takeIf { it.isNotEmpty() },
                observations = observations?.trim()?.takeIf { it.isNotEmpty() },
                audioPath = audioPath
            )
            repository.insert(hymn)
            showMessage("Hino $number \"$title\" adicionado com sucesso!")
        }
    }

    fun updateHymn(id: Int, number: Int, title: String, lyrics: String, category: String?, author: String?, observations: String?, isFavorite: Boolean, audioPath: String? = null) {
        viewModelScope.launch {
            val hymn = Hymn(
                id = id,
                number = number,
                title = title,
                lyrics = lyrics,
                category = category?.trim()?.takeIf { it.isNotEmpty() },
                author = author?.trim()?.takeIf { it.isNotEmpty() },
                observations = observations?.trim()?.takeIf { it.isNotEmpty() },
                isFavorite = isFavorite,
                audioPath = audioPath
            )
            repository.update(hymn)
            showMessage("Hino $number \"$title\" atualizado!")
        }
    }

    // Helper to copy selected file uri into private application directory for full offline compliance
    fun copyUriToInternalStorage(context: Context, uri: android.net.Uri, hymnNumber: Int): String? {
        return try {
            val contentResolver = context.contentResolver
            val extension = "mp3" // Default fall back, or extract extension
            val fileName = "hymn_audio_${hymnNumber}_${System.currentTimeMillis()}.$extension"
            val directory = java.io.File(context.filesDir, "audios")
            if (!directory.exists()) {
                directory.mkdirs()
            }
            val destFile = java.io.File(directory, fileName)
            contentResolver.openInputStream(uri)?.use { inputStream ->
                java.io.FileOutputStream(destFile).use { outputStream ->
                    inputStream.copyTo(outputStream)
                }
            }
            destFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun toggleFavorite(id: Int, isFav: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(id, isFav)
        }
    }

    fun deleteHymn(hymn: Hymn) {
        viewModelScope.launch {
            repository.delete(hymn)
            showMessage("Hino ${hymn.number} excluído com sucesso.")
        }
    }

    fun clearAll() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    fun updateFontScale(scale: Float) {
        viewModelScope.launch {
            fontScale.value = scale
            prefs.edit().putFloat("font_scale", scale).apply()
        }
    }

    fun updateTheme(themeMode: Boolean?) {
        viewModelScope.launch {
            darkTheme.value = themeMode
            if (themeMode == null) {
                prefs.edit().remove("dark_theme").apply()
            } else {
                prefs.edit().putBoolean("dark_theme", themeMode).apply()
            }
        }
    }

    // Shareable Backup & Restore text format
    fun exportBackup(): String {
        return repository.exportBackup(hymns.value)
    }

    fun importBackup(jsonString: String) {
        viewModelScope.launch {
            repository.importBackup(jsonString.trim())
                .onSuccess { count ->
                    showMessage("Backup restaurado! $count hinos importados.")
                }
                .onFailure { t ->
                    showMessage("Erro de importação: backup inválido.")
                }
        }
    }
}
