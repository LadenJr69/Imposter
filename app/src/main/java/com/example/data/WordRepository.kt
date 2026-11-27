package com.example.data

import android.content.Context
import com.example.model.WordPair
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class WordRepository(private val context: Context) {
    private val customFile: File
        get() = File(context.filesDir, CUSTOM_PAIRS_FILE)

    private val _wordPairs = MutableStateFlow<List<WordPair>>(emptyList())
    val wordPairs: StateFlow<List<WordPair>> = _wordPairs.asStateFlow()

    private val _allTopics = MutableStateFlow<List<String>>(emptyList())
    val allTopics: StateFlow<List<String>> = _allTopics.asStateFlow()

    suspend fun loadWordPairs(): List<WordPair> = withContext(Dispatchers.IO) {
        val basePairs = loadBundledPairs()
        val workingList = if (customFile.exists()) {
            runCatching {
                val json = customFile.readText(Charsets.UTF_8)
                parsePairsFromJson(json)
            }.getOrNull()?.takeIf { it.isNotEmpty() } ?: basePairs
        } else {
            basePairs
        }
        updateState(workingList)
        workingList
    }

    fun loadBundledPairs(): List<WordPair> {
        val jsonText = context.assets.open(ASSET_FILE).bufferedReader(Charsets.UTF_8).use {
            it.readText()
        }
        return parsePairsFromJson(jsonText)
    }

    fun parsePairsFromJson(jsonText: String): List<WordPair> {
        val trimmed = jsonText.trim()
        val array = if (trimmed.startsWith("[")) {
            JSONArray(trimmed)
        } else {
            val root = JSONObject(trimmed)
            root.optJSONArray("pairs") ?: JSONArray()
        }

        val parsed = mutableListOf<WordPair>()
        val seenIds = mutableSetOf<String>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val pair = validateAndMap(obj) ?: continue
            if (seenIds.add(pair.id)) {
                parsed.add(pair)
            }
        }
        return parsed
    }

    fun validateAndMap(obj: JSONObject): WordPair? {
        val id = obj.optString("id").trim()
        val region = obj.optString("region").trim()
        val topic = obj.optString("topic").trim()
        val playerWord = obj.optString("player_word").trim()
            .ifEmpty { obj.optString("playerWord").trim() }
        val imposterWord = obj.optString("imposter_word").trim()
            .ifEmpty { obj.optString("imposterWord").trim() }
        val difficulty = obj.optString("difficulty").trim()
        val custom = obj.optBoolean("custom", false)

        if (id.isEmpty() || region.isEmpty() || topic.isEmpty() ||
            playerWord.isEmpty() || imposterWord.isEmpty() || difficulty.isEmpty()
        ) {
            return null
        }
        return WordPair(
            id = id,
            region = region,
            topic = topic,
            playerWord = playerWord,
            imposterWord = imposterWord,
            difficulty = difficulty,
            custom = custom
        )
    }

    suspend fun addOrUpdatePair(pair: WordPair): Result<WordPair> = withContext(Dispatchers.IO) {
        runCatching {
            require(pair.id.isNotBlank()) { "ID is required" }
            require(pair.region.isNotBlank()) { "Region is required" }
            require(pair.topic.isNotBlank()) { "Topic is required" }
            require(pair.playerWord.isNotBlank()) { "Player word is required" }
            require(pair.imposterWord.isNotBlank()) { "Imposter word is required" }
            require(pair.difficulty.isNotBlank()) { "Difficulty is required" }

            val current = _wordPairs.value.ifEmpty { loadBundledPairs() }.toMutableList()
            val idx = current.indexOfFirst { it.id.equals(pair.id.trim(), ignoreCase = true) }
            val normalized = pair.copy(
                id = pair.id.trim(),
                region = pair.region.trim(),
                topic = pair.topic.trim(),
                playerWord = pair.playerWord.trim(),
                imposterWord = pair.imposterWord.trim(),
                difficulty = pair.difficulty.trim()
            )
            if (idx >= 0) {
                current[idx] = normalized
            } else {
                current.add(0, normalized)
            }
            savePairsToDisk(current)
            updateState(current)
            normalized
        }
    }

    suspend fun deletePair(pairId: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val current = _wordPairs.value.ifEmpty { loadBundledPairs() }.toMutableList()
            current.removeAll { it.id == pairId }
            savePairsToDisk(current)
            updateState(current)
        }
    }

    suspend fun importJson(jsonText: String): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val imported = parsePairsFromJson(jsonText)
            require(imported.isNotEmpty()) { "No valid word pairs found in JSON." }
            val currentMap = _wordPairs.value.ifEmpty { loadBundledPairs() }
                .associateBy { it.id }
                .toMutableMap()
            imported.forEach { pair ->
                currentMap[pair.id] = pair.copy(custom = true)
            }
            val merged = currentMap.values.toList()
            savePairsToDisk(merged)
            updateState(merged)
            imported.size
        }
    }

    suspend fun resetToBundled500(): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            if (customFile.exists()) customFile.delete()
            val bundled = loadBundledPairs()
            updateState(bundled)
            bundled.size
        }
    }

    fun exportToJsonString(pairs: List<WordPair> = _wordPairs.value): String {
        val array = JSONArray()
        pairs.forEach { p ->
            array.put(
                JSONObject().apply {
                    put("id", p.id)
                    put("region", p.region)
                    put("topic", p.topic)
                    put("player_word", p.playerWord)
                    put("imposter_word", p.imposterWord)
                    put("difficulty", p.difficulty)
                    if (p.custom) put("custom", true)
                }
            )
        }
        val root = JSONObject().apply {
            put("game", "Imposter Word Bank")
            put("total_pairs", pairs.size)
            put("pairs", array)
        }
        return root.toString(2)
    }

    fun generateNextCustomId(): String {
        val current = _wordPairs.value
        var num = current.size + 1
        val existingIds = current.map { it.id }.toSet()
        while ("CST-%03d".format(num) in existingIds) {
            num++
        }
        return "CST-%03d".format(num)
    }

    private fun savePairsToDisk(pairs: List<WordPair>) {
        customFile.writeText(exportToJsonString(pairs), Charsets.UTF_8)
    }

    private fun updateState(list: List<WordPair>) {
        _wordPairs.value = list
        _allTopics.value = list.map { it.topic }.distinct().sorted()
    }

    companion object {
        const val ASSET_FILE = "word_pairs.json"
        const val CUSTOM_PAIRS_FILE = "custom_word_pairs.json"
    }
}
