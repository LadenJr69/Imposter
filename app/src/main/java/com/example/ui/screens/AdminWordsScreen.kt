package com.example.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import com.example.ui.theme.AppIcons
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.localization.Strings
import com.example.model.WordPair
import com.example.ui.theme.DeshChiniBackground
import com.example.ui.theme.DeshChiniTopBar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminWordsScreen(
    strings: Strings,
    isAdmin: Boolean,
    wordPairs: List<WordPair>,
    allTopics: List<String>,
    generateNewId: () -> String,
    exportJsonProvider: () -> String,
    onBack: () -> Unit,
    onSavePair: (WordPair) -> Unit,
    onDeletePair: (String) -> Unit,
    onImportJson: (String) -> Unit,
    onReset500: () -> Unit
) {
    if (!isAdmin) {
        DeshChiniBackground {
            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                topBar = { DeshChiniTopBar(title = strings.adminTitle, onBack = onBack) }
            ) { innerPadding ->
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding).padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Admin access required.",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
        return
    }

    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var regionFilter by remember { mutableStateOf("All") }
    var difficultyFilter by remember { mutableStateOf("All") }
    var topicFilter by remember { mutableStateOf("All") }

    var editingPair by remember { mutableStateOf<WordPair?>(null) }
    var deletingPair by remember { mutableStateOf<WordPair?>(null) }

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
            }.getOrNull()?.let { json ->
                onImportJson(json)
                Toast.makeText(context, "JSON Imported", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(exportJsonProvider().toByteArray(Charsets.UTF_8))
                }
            }.onSuccess {
                Toast.makeText(context, "JSON Exported", Toast.LENGTH_SHORT).show()
            }
        }
    }

    val filteredPairs = remember(wordPairs, searchQuery, regionFilter, difficultyFilter, topicFilter) {
        wordPairs.filter { p ->
            val matchQuery = searchQuery.isBlank() ||
                p.playerWord.contains(searchQuery, ignoreCase = true) ||
                p.imposterWord.contains(searchQuery, ignoreCase = true) ||
                p.topic.contains(searchQuery, ignoreCase = true) ||
                p.id.contains(searchQuery, ignoreCase = true)
            val matchRegion = regionFilter == "All" || p.region.equals(regionFilter, ignoreCase = true)
            val matchDifficulty = difficultyFilter == "All" || p.difficulty.equals(difficultyFilter, ignoreCase = true)
            val matchTopic = topicFilter == "All" || p.topic.equals(topicFilter, ignoreCase = true)
            matchQuery && matchRegion && matchDifficulty && matchTopic
        }
    }

    DeshChiniBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                DeshChiniTopBar(
                    title = strings.adminTitle,
                    onBack = onBack,
                    backContentDescription = strings.back,
                    actions = {
                        IconButton(
                            onClick = { importLauncher.launch(arrayOf("application/json", "text/plain")) },
                            modifier = Modifier.testTag("admin_import_json_button")
                        ) {
                            Icon(AppIcons.Upload, contentDescription = strings.importJsonBtn)
                        }
                        IconButton(
                            onClick = { exportLauncher.launch("desh_chini_word_pairs.json") },
                            modifier = Modifier.testTag("admin_export_json_button")
                        ) {
                            Icon(AppIcons.Download, contentDescription = strings.exportJsonBtn)
                        }
                        IconButton(
                            onClick = onReset500,
                            modifier = Modifier.testTag("admin_reset_500_button")
                        ) {
                            Icon(AppIcons.RestartAlt, contentDescription = strings.reset500Btn)
                        }
                    }
                )
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = {
                        editingPair = WordPair(
                            id = generateNewId(),
                            region = "Bangladesh",
                            topic = allTopics.firstOrNull() ?: "Bangladesh Landmarks",
                            playerWord = "",
                            imposterWord = "",
                            difficulty = "Easy",
                            custom = true
                        )
                    },
                    modifier = Modifier.testTag("admin_add_pair_fab")
                ) {
                    Icon(Icons.Default.Add, contentDescription = strings.addWordPairBtn)
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Stats Header
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${strings.totalPairsCount}: ${wordPairs.size}",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Showing ${filteredPairs.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.searchWordsHint) },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_search_input")
                    )

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("All", "Bangladesh", "International").forEach { reg ->
                            FilterChip(
                                selected = regionFilter == reg,
                                onClick = { regionFilter = reg },
                                label = { Text(reg) }
                            )
                        }
                        listOf("All", "Easy", "Medium", "Hard").forEach { diff ->
                            FilterChip(
                                selected = difficultyFilter == diff,
                                onClick = { difficultyFilter = diff },
                                label = { Text(diff) }
                            )
                        }
                    }

                    // Topic quick filter row
                    if (allTopics.isNotEmpty()) {
                        androidx.compose.foundation.lazy.LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item {
                                FilterChip(
                                    selected = topicFilter == "All",
                                    onClick = { topicFilter = "All" },
                                    label = { Text(strings.allCategories) }
                                )
                            }
                            items(allTopics) { topic ->
                                FilterChip(
                                    selected = topicFilter == topic,
                                    onClick = { topicFilter = topic },
                                    label = { Text(topic) }
                                )
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(filteredPairs, key = { it.id }) { pair ->
                            Card(
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = MaterialTheme.shapes.small,
                                                color = MaterialTheme.colorScheme.surfaceVariant
                                            ) {
                                                Text(
                                                    text = pair.id,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            Text(
                                                text = "${pair.region} • ${pair.difficulty}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${pair.playerWord}  →  ${pair.imposterWord}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = pair.topic,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(onClick = { editingPair = pair }) {
                                        Icon(Icons.Default.Edit, contentDescription = strings.edit)
                                    }
                                    IconButton(onClick = { deletingPair = pair }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = strings.delete,
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingPair?.let { draft ->
        var id by remember(draft.id) { mutableStateOf(draft.id) }
        var region by remember(draft.id) { mutableStateOf(draft.region) }
        var topic by remember(draft.id) { mutableStateOf(draft.topic) }
        var playerWord by remember(draft.id) { mutableStateOf(draft.playerWord) }
        var imposterWord by remember(draft.id) { mutableStateOf(draft.imposterWord) }
        var difficulty by remember(draft.id) { mutableStateOf(draft.difficulty) }

        AlertDialog(
            onDismissRequest = { editingPair = null },
            title = { Text(if (draft.playerWord.isEmpty()) strings.addWordPairBtn else strings.edit) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(value = id, onValueChange = { id = it }, label = { Text("ID") }, singleLine = true)
                    OutlinedTextField(value = playerWord, onValueChange = { playerWord = it }, label = { Text(strings.playerWordField) }, singleLine = true)
                    OutlinedTextField(value = imposterWord, onValueChange = { imposterWord = it }, label = { Text(strings.imposterWordField) }, singleLine = true)
                    OutlinedTextField(value = topic, onValueChange = { topic = it }, label = { Text(strings.topicField) }, singleLine = true)
                    OutlinedTextField(value = region, onValueChange = { region = it }, label = { Text(strings.regionField) }, singleLine = true)
                    OutlinedTextField(value = difficulty, onValueChange = { difficulty = it }, label = { Text(strings.difficultyField) }, singleLine = true)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSavePair(
                            WordPair(
                                id = id,
                                region = region,
                                topic = topic,
                                playerWord = playerWord,
                                imposterWord = imposterWord,
                                difficulty = difficulty,
                                custom = true
                            )
                        )
                        editingPair = null
                    },
                    enabled = id.isNotBlank() && playerWord.isNotBlank() && imposterWord.isNotBlank() && topic.isNotBlank()
                ) { Text(strings.save) }
            },
            dismissButton = {
                TextButton(onClick = { editingPair = null }) { Text(strings.cancel) }
            }
        )
    }

    deletingPair?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingPair = null },
            title = { Text(strings.deleteConfirmTitle) },
            text = { Text("${strings.deleteConfirmMsg}\n(${target.id}: ${target.playerWord})") },
            confirmButton = {
                Button(onClick = {
                    onDeletePair(target.id)
                    deletingPair = null
                }) { Text(strings.delete) }
            },
            dismissButton = {
                TextButton(onClick = { deletingPair = null }) { Text(strings.cancel) }
            }
        )
    }
}
