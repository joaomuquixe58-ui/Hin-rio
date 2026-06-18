package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Hymn
import com.example.ui.HymnViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditScreen(
    viewModel: HymnViewModel,
    hymnId: Int? = null, // if null, we are adding new; if not, we are editing.
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf("") }
    var numberStr by remember { mutableStateOf("") }
    var lyrics by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("") }
    var author by remember { mutableStateOf("") }
    var observations by remember { mutableStateOf("") }
    var isFavorite by remember { mutableStateOf(false) }
    var audioPath by remember { mutableStateOf<String?>(null) }

    var isEditMode by remember { mutableStateOf(false) }
    var isLoadingHymn by remember { mutableStateOf(false) }

    // Errors
    var numberError by remember { mutableStateOf(false) }
    var titleError by remember { mutableStateOf(false) }
    var lyricsError by remember { mutableStateOf(false) }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val num = numberStr.trim().toIntOrNull() ?: 1
            val path = viewModel.copyUriToInternalStorage(context, uri, num)
            if (path != null) {
                audioPath = path
                viewModel.showMessage("Áudio de acompanhamento anexado offline!")
            } else {
                viewModel.showMessage("Não foi possível copiar o arquivo de áudio.")
            }
        }
    }

    LaunchedEffect(hymnId) {
        if (hymnId != null && hymnId > 0) {
            isEditMode = true
            isLoadingHymn = true
            viewModel.getHymnById(hymnId).collect { hymn ->
                if (hymn != null) {
                    title = hymn.title
                    numberStr = hymn.number.toString()
                    lyrics = hymn.lyrics
                    category = hymn.category ?: ""
                    author = hymn.author ?: ""
                    observations = hymn.observations ?: ""
                    isFavorite = hymn.isFavorite
                    audioPath = hymn.audioPath
                    isLoadingHymn = false
                }
            }
        }
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            if (isEditMode) "Editar Hino" else "Adicionar Novo Hino",
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Serif,
                            color = MaterialTheme.colorScheme.tertiary,
                            fontSize = 20.sp
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(
                                Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Voltar",
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f), thickness = 1.dp)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (isLoadingHymn) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.secondary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Number Field
                OutlinedTextField(
                    value = numberStr,
                    onValueChange = {
                        numberStr = it
                        if (it.toIntOrNull() != null) numberError = false
                    },
                    label = { Text("Número do Hino *") },
                    placeholder = { Text("Ex: 105") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = numberError,
                    supportingText = {
                        if (numberError) {
                            Text("Favor insira um número válido", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hymn_number_field"),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                // Title Field
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (it.trim().isNotEmpty()) titleError = false
                    },
                    label = { Text("Título do Hino *") },
                    placeholder = { Text("Ex: Grandioso és Tu") },
                    isError = titleError,
                    supportingText = {
                        if (titleError) {
                            Text("O título é obrigatório", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hymn_title_field"),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                // Lyrics Field (Larger multi-line height for entering lyrics comfortably)
                OutlinedTextField(
                    value = lyrics,
                    onValueChange = {
                        lyrics = it
                        if (it.trim().isNotEmpty()) lyricsError = false
                    },
                    label = { Text("Letra Completa *") },
                    placeholder = { Text("Insira a letra do hino, separando as estrofes por linhas...") },
                    isError = lyricsError,
                    supportingText = {
                        if (lyricsError) {
                            Text("A letra do hino é obrigatória", color = MaterialTheme.colorScheme.error)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .testTag("hymn_lyrics_field"),
                    minLines = 6,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                // Category Field
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Categoria (Opcional)") },
                    placeholder = { Text("Ex: Adoração, Louvor, Ceia") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hymn_category_field"),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                // Author Field
                OutlinedTextField(
                    value = author,
                    onValueChange = { author = it },
                    label = { Text("Autor (Opcional)") },
                    placeholder = { Text("Ex: Harpa Cristã, Sarah Poulton") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hymn_author_field"),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                // Observations Field
                OutlinedTextField(
                    value = observations,
                    onValueChange = { observations = it },
                    label = { Text("Observações / Acordes / Tons (Opcional)") },
                    placeholder = { Text("Ex: Cantar suavemente. Tom: G") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .testTag("hymn_observations_field"),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    )
                )

                // Audio Attachment Section
                Text(
                    "Áudio de Acompanhamento (Opcional)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Serif,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 8.dp)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (audioPath != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MusicNote,
                                        contentDescription = "Áudio Anexado",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            "Áudio Anexado com Sucesso",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = audioPath!!.substringAfterLast("/"),
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { 
                                        audioPath = null
                                        viewModel.showMessage("Áudio removido do hino.")
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remover áudio",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1.5f)) {
                                    Text(
                                        "Sem áudio anexado",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                    Text(
                                        "Anexe um áudio instrumental ou cantado para guiar a congregação.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                }
                                Button(
                                    onClick = { audioPickerLauncher.launch("audio/*") },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.secondary,
                                        contentColor = MaterialTheme.colorScheme.onSecondary
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Anexar", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = onBack,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("cancel_hymn_button")
                    ) {
                        Text("Cancelar", fontSize = 16.sp)
                    }

                    Button(
                        onClick = {
                            val num = numberStr.trim().toIntOrNull()
                            val tEmpty = title.trim().isEmpty()
                            val lEmpty = lyrics.trim().isEmpty()

                            if (num == null) numberError = true
                            if (tEmpty) titleError = true
                            if (lEmpty) lyricsError = true

                            if (num != null && !tEmpty && !lEmpty) {
                                if (isEditMode && hymnId != null) {
                                    viewModel.updateHymn(
                                        id = hymnId,
                                        number = num,
                                        title = title.trim(),
                                        lyrics = lyrics.trim(),
                                        category = category,
                                        author = author,
                                        observations = observations,
                                        isFavorite = isFavorite,
                                        audioPath = audioPath
                                    )
                                } else {
                                    viewModel.addHymn(
                                        number = num,
                                        title = title.trim(),
                                        lyrics = lyrics.trim(),
                                        category = category,
                                        author = author,
                                        observations = observations,
                                        audioPath = audioPath
                                    )
                                }
                                onBack()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .weight(1.5f)
                            .height(52.dp)
                            .testTag("save_hymn_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isEditMode) "Salvar Alterações" else "Salvar Hino", fontSize = 16.sp)
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}
