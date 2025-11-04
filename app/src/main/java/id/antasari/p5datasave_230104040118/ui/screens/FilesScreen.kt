package id.antasari.p5datasave_230104040118.ui.screens

import android.content.Context
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.compose.viewModel
import id.antasari.p5datasave_230104040118.data.files.FilesRepository
import id.antasari.p5datasave_230104040118.data.files.NoteMeta

// ---------------------- ViewModel ----------------------
class FilesViewModel(private val repo: FilesRepository) : ViewModel() {
    var currentId by mutableStateOf<String?>(null)
    var title by mutableStateOf("")
    var note by mutableStateOf("")
    var newFileMode by mutableStateOf(false)
    var notes by mutableStateOf(listOf<NoteMeta>())

    fun refreshList() {
        notes = repo.listNotes()
    }

    fun setNewFileModeFlag(enable: Boolean) {
        newFileMode = enable
        if (enable) {
            currentId = null
            title = ""
            note = ""
        }
    }

    fun loadNote(id: String) {
        repo.readNote(id)?.let { (meta, content) ->
            currentId = meta.id
            title = meta.title
            note = content
            newFileMode = false
            refreshList()
        }
    }

    fun save() {
        val id = repo.saveNote(
            title = title,
            content = note,
            id = if (newFileMode) null else currentId
        )
        currentId = id
        newFileMode = false
        refreshList()
    }

    fun deleteById(id: String) {
        if (repo.deleteNote(id)) {
            if (currentId == id) {
                currentId = null
                title = ""
                note = ""
                newFileMode = false
            }
            refreshList()
        }
    }

    companion object {
        fun factory(context: Context): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(
                    modelClass: Class<T>,
                    extras: CreationExtras
                ): T {
                    return FilesViewModel(FilesRepository(context.applicationContext)) as T
                }
            }
    }
}


// -------------------- UI Screen --------------------

@Composable
fun FilesScreen() {
    val ctx = LocalContext.current
    val vm: FilesViewModel = viewModel(factory = FilesViewModel.factory(ctx))
    var showReadDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) } // Diubah dari val menjadi var

    // Refresh list saat pertama kali layar dibuka
    LaunchedEffect(Unit) { vm.refreshList() }

    // ===== Dialog pilih file untuk READ =====
    if (showReadDialog) {
        ListDialog(
            title = "Select a file to read",
            items = vm.notes,
            onDismiss = { showReadDialog = false },
            onItemClick = { meta ->
                vm.loadNote(meta.id)
                showReadDialog = false
            }
        )
    }

    // ===== Dialog pilih file untuk DELETE =====
    if (showDeleteDialog) {
        ListDialog(
            title = "Select a file to delete",
            items = vm.notes,
            onDismiss = { showDeleteDialog = false },
            onItemClick = { meta ->
                vm.deleteById(meta.id)
                // Dialog tidak perlu ditutup otomatis, karena daftar akan refresh
                // Jika ingin ditutup, tambahkan: showDeleteDialog = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- ITEM 1: KONTEN UTAMA (FORM INPUT) ---
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                tonalElevation = 1.dp
            ) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        "File Handling Demo",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center
                    )

                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    ) {
                        val info = buildString {
                            append("Saved files: ${vm.notes.size}")
                            if (vm.currentId != null) append(" • Selected")
                        }
                        Text(
                            text = info,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }

                    OutlinedTextField(
                        value = vm.title,
                        onValueChange = { vm.title = it },
                        label = { Text("Title") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = vm.note,
                        onValueChange = { vm.note = it },
                        label = { Text("Your Note") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 180.dp),
                        maxLines = Int.MAX_VALUE
                    )

                    Text(
                        "Character count: ${vm.note.length}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("New File")
                            Text(
                                "Clear editor for a fresh note",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = vm.newFileMode,
                            onCheckedChange = { vm.setNewFileModeFlag(it) }
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FilledTonalButton(
                            onClick = { vm.save() },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) { Text("SAVE") }

                        OutlinedButton(
                            onClick = {
                                vm.refreshList()
                                showReadDialog = true
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) { Text("READ") }

                        OutlinedButton(
                            onClick = {
                                vm.refreshList()
                                showDeleteDialog = true // Ini sekarang berfungsi
                            },
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(vertical = 12.dp)
                        ) { Text("DELETE") }
                    }
                }
            }
        }

        // --- ITEM 2: JUDUL DAFTAR FILE ---
        if (vm.notes.isNotEmpty()) {
            item {
                Text(
                    "Saved Files",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp) // Beri sedikit jarak atas
                )
            }
        }

        // --- ITEM 3 (DAN SETERUSNYA): DAFTAR FILE ---
        items(items = vm.notes, key = { it.id }) { meta ->
            FileListItem(
                meta = meta,
                onClick = { vm.loadNote(meta.id) }
            )
        }
    }
}

// Composable terpisah untuk menampilkan daftar file di dalam dialog
@Composable
private fun ListDialog(
    title: String,
    items: List<NoteMeta>,
    onDismiss: () -> Unit,
    onItemClick: (NoteMeta) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            if (items.isEmpty()) {
                Text("No saved files.")
            } else {
                // Menggunakan LazyColumn di dalam dialog untuk performa yang lebih baik
                LazyColumn(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(items, key = { it.id }) { meta ->
                        FilePickRow(meta = meta, onClick = { onItemClick(meta) })
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } }
    )
}

// Composable untuk satu baris item file di daftar utama
@Composable
private fun FileListItem(meta: NoteMeta, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 2.dp // Sedikit lebih menonjol
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            Text(meta.title, style = MaterialTheme.typography.bodyLarge)
            Text("Last modified: ${meta.lastModifiedString}", style = MaterialTheme.typography.labelMedium)
        }
    }
}

// Composable untuk satu baris item file di dalam dialog
@Composable
private fun FilePickRow(meta: NoteMeta, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        tonalElevation = 1.dp
    ) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(meta.title, style = MaterialTheme.typography.bodyMedium)
            Text(meta.lastModifiedString, style = MaterialTheme.typography.labelSmall)
        }
    }
}
