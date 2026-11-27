package com.example.data

import android.content.Context
import com.example.R
import com.example.engine.GameEngine
import com.example.model.GamePhase
import com.example.model.GamePlayer
import com.example.model.GameSettings
import com.example.model.OnlinePlayerDto
import com.example.model.OnlineRoomDto
import com.example.model.OnlineWordPairDto
import com.example.model.PlayerRole
import com.example.model.PlayerSecretDto
import com.example.model.RoundMetaDto
import com.example.model.RoundWinner
import com.example.model.VoteRecordDto
import com.example.model.WordPair
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class OnlineGameRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        val uid = auth.currentUser?.uid
        check(!uid.isNullOrBlank()) { "User must be signed in with Google before accessing Firestore." }
        return uid
    }

    fun observeRoom(roomCode: String): Flow<OnlineRoomDto?> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank() || roomCode.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "rooms/$roomCode"
        emitAll(
            db.collection("rooms").document(roomCode)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(OnlineRoomDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observePlayers(roomCode: String): Flow<List<OnlinePlayerDto>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank() || roomCode.isBlank()) {
            emit(emptyList())
            return@flow
        }
        val path = "rooms/$roomCode/players"
        emitAll(
            db.collection("rooms").document(roomCode).collection("players")
                .whereArrayContains("memberUids", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(OnlinePlayerDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMySecret(roomCode: String): Flow<PlayerSecretDto?> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank() || roomCode.isBlank()) {
            emit(null)
            return@flow
        }
        val path = "rooms/$roomCode/secrets/$uid"
        emitAll(
            db.collection("rooms").document(roomCode).collection("secrets").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) null
                    else snapshot.toObject(PlayerSecretDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.GET, path)
                    }
                    throw error
                }
        )
    }

    fun observeVotesForRound(roomCode: String, round: Int, revote: Int, isHost: Boolean): Flow<List<VoteRecordDto>> = flow {
        val uid = auth.currentUser?.uid
        if (uid.isNullOrBlank() || roomCode.isBlank() || round <= 0) {
            emit(emptyList())
            return@flow
        }
        val path = "rooms/$roomCode/votes"
        val baseQuery = db.collection("rooms").document(roomCode).collection("votes")
            .whereArrayContains("memberUids", uid)
            .whereEqualTo("round", round.toLong())
            .whereEqualTo("revote", revote.toLong())
        val scopedQuery = if (isHost) {
            baseQuery.whereEqualTo("hostUid", uid)
        } else {
            baseQuery.whereEqualTo("revealed", true)
        }

        emitAll(
            scopedQuery.snapshots()
                .map { snapshot ->
                    snapshot.toObjects(VoteRecordDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    val firestoreError = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (firestoreError == null && error is CancellationException) throw error
                    val toLog = firestoreError ?: (error as? Exception)
                    if (toLog != null && auth.currentUser?.uid == uid) {
                        handleFirestoreError(toLog, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMyHostedRooms(): Flow<List<OnlineRoomDto>> {
        val uid = auth.currentUser?.uid ?: return emptyFlow()
        if (uid.isBlank()) return emptyFlow()
        val path = "rooms"
        return db.collection("rooms")
            .whereArrayContains("memberUids", uid)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(OnlineRoomDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val toLog = firestoreError ?: (error as? Exception)
                if (toLog != null && auth.currentUser?.uid == uid) {
                    handleFirestoreError(toLog, OperationType.LIST, path)
                }
                throw error
            }
    }

    suspend fun createRoom(
        roomName: String,
        hostDisplayName: String,
        avatarId: Int,
        settings: GameSettings
    ): Result<String> {
        var currentPath = "rooms"
        return try {
            val uid = requireUserId()
            val cleanRoomName = roomName.trim().ifEmpty { "Imposter Room" }.take(40)
            val cleanPlayerName = hostDisplayName.trim().ifEmpty { "Host" }.take(30)

            var roomCode = GameEngine.generateRoomCode()
            var attempts = 0
            while (attempts < 5) {
                val existing = db.collection("rooms").document(roomCode).get().await()
                if (!existing.exists()) break
                roomCode = GameEngine.generateRoomCode()
                attempts++
            }
            currentPath = "rooms/$roomCode"

            val roomRef = db.collection("rooms").document(roomCode)
            val playerRef = roomRef.collection("players").document(uid)
            val members = listOf(uid)

            val roomData = mapOf(
                "roomCode" to roomCode,
                "roomName" to cleanRoomName,
                "hostUid" to uid,
                "status" to GamePhase.LOBBY.wireValue,
                "currentRound" to 0L,
                "totalRounds" to settings.totalRounds.toLong(),
                "maxPlayers" to settings.maxPlayers.coerceIn(3, 10).toLong(),
                "imposterCount" to settings.imposterCount.coerceIn(1, 3).toLong(),
                "difficulty" to settings.difficulty.wireValue,
                "region" to settings.region.wireValue,
                "selectedTopics" to settings.selectedTopics.take(30),
                "clueTimerSeconds" to settings.clueTimerSeconds.toLong(),
                "discussionTimerEnabled" to settings.discussionTimerEnabled,
                "discussionTimerSeconds" to settings.discussionTimerSeconds.toLong(),
                "votingTimerEnabled" to settings.votingTimerEnabled,
                "votingTimerSeconds" to settings.votingTimerSeconds.toLong(),
                "memberUids" to members,
                "turnOrder" to emptyList<String>(),
                "currentTurnIndex" to 0L,
                "revoteCount" to 0L,
                "eligibleCandidateUids" to emptyList<String>(),
                "usedPairIds" to emptyList<String>(),
                "playerWordHash" to "",
                "voteTally" to emptyMap<String, Long>(),
                "revealedImposterUids" to emptyList<String>(),
                "phaseStartedAt" to FieldValue.serverTimestamp(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val playerData = mapOf(
                "uid" to uid,
                "roomCode" to roomCode,
                "memberUids" to members,
                "displayName" to cleanPlayerName,
                "avatarId" to avatarId.coerceIn(0, 9).toLong(),
                "score" to 0L,
                "roundsWon" to 0L,
                "connected" to true,
                "host" to true,
                "wordRevealed" to false,
                "clueCompleted" to false,
                "hasVoted" to false,
                "joinedAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(roomRef, roomData)
            batch.set(playerRef, playerData)
            batch.commit().await()

            Result.success(roomCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, currentPath)
            Result.failure(e)
        }
    }

    suspend fun joinRoom(
        rawCode: String,
        displayName: String,
        avatarId: Int
    ): Result<String> {
        val roomCode = rawCode.trim().uppercase()
        val path = "rooms/$roomCode"
        return try {
            val uid = requireUserId()
            require(roomCode.matches(Regex("^[A-Z0-9]{6}$"))) { "Room code must be 6 letters/numbers." }
            val cleanName = displayName.trim().ifEmpty { "Player" }.take(30)

            val roomRef = db.collection("rooms").document(roomCode)
            val snapshot = roomRef.get().await()
            if (!snapshot.exists()) {
                return Result.failure(IllegalStateException("Room $roomCode not found."))
            }
            val room = snapshot.toObject(OnlineRoomDto::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: return Result.failure(IllegalStateException("Invalid room data."))

            val alreadyMember = uid in room.memberUids
            if (!alreadyMember && room.status != GamePhase.LOBBY.wireValue) {
                return Result.failure(IllegalStateException("Game already started. New players cannot join."))
            }
            if (!alreadyMember && room.memberUids.size >= room.maxPlayers.toInt()) {
                return Result.failure(IllegalStateException("Room is full."))
            }

            if (alreadyMember) {
                // Reconnect existing player
                roomRef.collection("players").document(uid).update(
                    mapOf(
                        "connected" to true,
                        "displayName" to cleanName,
                        "avatarId" to avatarId.coerceIn(0, 9).toLong(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
                return Result.success(roomCode)
            }

            val updatedMembers = (room.memberUids + uid).distinct()
            val batch = db.batch()
            batch.update(
                roomRef,
                mapOf(
                    "memberUids" to FieldValue.arrayUnion(uid),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                roomRef.collection("players").document(uid),
                mapOf(
                    "uid" to uid,
                    "roomCode" to roomCode,
                    "memberUids" to updatedMembers,
                    "displayName" to cleanName,
                    "avatarId" to avatarId.coerceIn(0, 9).toLong(),
                    "score" to 0L,
                    "roundsWon" to 0L,
                    "connected" to true,
                    "host" to false,
                    "wordRevealed" to false,
                    "clueCompleted" to false,
                    "hasVoted" to false,
                    "joinedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()

            Result.success(roomCode)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun syncMemberUidsAcrossPlayers(roomCode: String, members: List<String>) {
        try {
            val uid = auth.currentUser?.uid ?: return
            val docs = db.collection("rooms").document(roomCode).collection("players")
                .whereArrayContains("memberUids", uid)
                .get()
                .await()
            if (docs.isEmpty) return
            val batch = db.batch()
            var hasUpdates = false
            docs.documents.forEach { doc ->
                val currentMembers = (doc.get("memberUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                if (currentMembers.toSet() != members.toSet()) {
                    batch.update(
                        doc.reference,
                        mapOf(
                            "memberUids" to members,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    hasUpdates = true
                }
            }
            if (hasUpdates) {
                batch.commit().await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, "rooms/$roomCode/players")
        }
    }

    suspend fun updateSettings(roomCode: String, settings: GameSettings, playerCount: Int): Result<Unit> {
        val path = "rooms/$roomCode"
        return try {
            requireUserId()
            val clampedImposters = GameSettings.clampImposterCount(settings.imposterCount, playerCount)
            db.collection("rooms").document(roomCode).update(
                mapOf(
                    "maxPlayers" to settings.maxPlayers.coerceIn(3, 10).toLong(),
                    "imposterCount" to clampedImposters.toLong(),
                    "totalRounds" to settings.totalRounds.toLong(),
                    "difficulty" to settings.difficulty.wireValue,
                    "region" to settings.region.wireValue,
                    "selectedTopics" to settings.selectedTopics.take(30),
                    "clueTimerSeconds" to settings.clueTimerSeconds.toLong(),
                    "discussionTimerEnabled" to settings.discussionTimerEnabled,
                    "discussionTimerSeconds" to settings.discussionTimerSeconds.toLong(),
                    "votingTimerEnabled" to settings.votingTimerEnabled,
                    "votingTimerSeconds" to settings.votingTimerSeconds.toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun startNewRound(
        room: OnlineRoomDto,
        players: List<OnlinePlayerDto>,
        allWordPairs: List<WordPair>
    ): Result<Unit> {
        val roomCode = room.roomCode
        val path = "rooms/$roomCode"
        return try {
            val uid = requireUserId()
            check(room.hostUid == uid) { "Only the host can start the round." }
            require(players.size >= 3) { "At least 3 players required." }

            val settings = GameSettings(
                maxPlayers = room.maxPlayers.toInt(),
                imposterCount = room.imposterCount.toInt(),
                totalRounds = room.totalRounds.toInt(),
                difficulty = DifficultyFilterMapper.from(room.difficulty),
                region = RegionFilterMapper.from(room.region),
                selectedTopics = room.selectedTopics.toSet(),
                clueTimerSeconds = room.clueTimerSeconds.toInt(),
                discussionTimerEnabled = room.discussionTimerEnabled,
                discussionTimerSeconds = room.discussionTimerSeconds.toInt(),
                votingTimerEnabled = room.votingTimerEnabled,
                votingTimerSeconds = room.votingTimerSeconds.toInt()
            )
            val domainPlayers = players.map {
                GamePlayer(id = it.uid, name = it.displayName, avatarId = it.avatarId.toInt())
            }
            val selectedPair = GameEngine.selectWordPair(
                allPairs = allWordPairs,
                usedPairIds = room.usedPairIds.toSet(),
                settings = settings
            )
            val assignment = GameEngine.assignRoundRoles(
                players = domainPlayers,
                wordPair = selectedPair,
                requestedImposterCount = settings.imposterCount
            )
            val nextRound = (room.currentRound + 1L).coerceAtLeast(1L)
            val updatedMembers = players.map { it.uid }
            val updatedUsedPairs = (room.usedPairIds + selectedPair.id).distinct().takeLast(90)

            val roomRef = db.collection("rooms").document(roomCode)
            val batch = db.batch()

            // Clear previous revealed fields via delete & set active round fields
            batch.update(
                roomRef,
                mapOf(
                    "status" to GamePhase.REVEAL.wireValue,
                    "currentRound" to nextRound,
                    "memberUids" to updatedMembers,
                    "turnOrder" to assignment.turnOrder,
                    "currentTurnIndex" to 0L,
                    "revoteCount" to 0L,
                    "eligibleCandidateUids" to updatedMembers,
                    "usedPairIds" to updatedUsedPairs,
                    "playerWordHash" to GameEngine.sha256Normalized(selectedPair.playerWord),
                    "votedOutUid" to FieldValue.delete(),
                    "voteTally" to emptyMap<String, Long>(),
                    "roundWinner" to FieldValue.delete(),
                    "imposterFinalGuess" to FieldValue.delete(),
                    "imposterGuessCorrect" to FieldValue.delete(),
                    "revealedPlayerWord" to FieldValue.delete(),
                    "revealedImposterWord" to FieldValue.delete(),
                    "revealedPairId" to FieldValue.delete(),
                    "revealedTopic" to FieldValue.delete(),
                    "revealedRegion" to FieldValue.delete(),
                    "revealedDifficulty" to FieldValue.delete(),
                    "revealedImposterUids" to emptyList<String>(),
                    "phaseStartedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            // Write private secret ONLY to each player's private document
            players.forEach { p ->
                val secretRef = roomRef.collection("secrets").document(p.uid)
                val role = assignment.roles[p.uid] ?: PlayerRole.CITIZEN
                val word = assignment.assignedWords[p.uid] ?: selectedPair.imposterWord
                batch.set(
                    secretRef,
                    mapOf(
                        "uid" to p.uid,
                        "roomCode" to roomCode,
                        "round" to nextRound,
                        "assignedWord" to word,
                        "role" to role.wireValue,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.update(
                    roomRef.collection("players").document(p.uid),
                    mapOf(
                        "memberUids" to updatedMembers,
                        "wordRevealed" to false,
                        "clueCompleted" to false,
                        "hasVoted" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            // Write round_meta/current readable ONLY by hostUid
            batch.set(
                roomRef.collection("round_meta").document("current"),
                mapOf(
                    "roomCode" to roomCode,
                    "hostUid" to uid,
                    "round" to nextRound,
                    "pairId" to selectedPair.id,
                    "topic" to selectedPair.topic,
                    "region" to selectedPair.region,
                    "difficulty" to selectedPair.difficulty,
                    "playerWord" to selectedPair.playerWord,
                    "imposterWord" to selectedPair.imposterWord,
                    "imposterUids" to assignment.imposterIds.toList(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun markWordReady(roomCode: String): Result<Unit> {
        var path = "rooms/$roomCode/players"
        return try {
            val uid = requireUserId()
            path = "rooms/$roomCode/players/$uid"
            db.collection("rooms").document(roomCode)
                .collection("players").document(uid)
                .update(
                    mapOf(
                        "wordRevealed" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun advancePhase(roomCode: String, newPhase: GamePhase): Result<Unit> {
        val path = "rooms/$roomCode"
        return try {
            requireUserId()
            db.collection("rooms").document(roomCode).update(
                mapOf(
                    "status" to newPhase.wireValue,
                    "phaseStartedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun advanceClueTurn(room: OnlineRoomDto, currentSpeakerUid: String): Result<Unit> {
        val roomCode = room.roomCode
        val path = "rooms/$roomCode"
        return try {
            requireUserId()
            val roomRef = db.collection("rooms").document(roomCode)
            val nextIndex = room.currentTurnIndex + 1L
            val allDone = nextIndex >= room.turnOrder.size.toLong()
            val batch = db.batch()
            batch.update(
                roomRef.collection("players").document(currentSpeakerUid),
                mapOf(
                    "clueCompleted" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val roomUpdate = mutableMapOf<String, Any>(
                "currentTurnIndex" to nextIndex,
                "status" to if (allDone) GamePhase.DISCUSSION.wireValue else GamePhase.CLUES.wireValue,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (allDone) {
                roomUpdate["phaseStartedAt"] = FieldValue.serverTimestamp()
            }
            batch.update(roomRef, roomUpdate)
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun castVote(
        room: OnlineRoomDto,
        targetUid: String
    ): Result<Unit> {
        val roomCode = room.roomCode
        var path = "rooms/$roomCode/votes"
        return try {
            val uid = requireUserId()
            require(uid != targetUid) { "Cannot vote for yourself." }
            val voteId = "${room.currentRound}_${room.revoteCount}_$uid"
            path = "rooms/$roomCode/votes/$voteId"

            val roomRef = db.collection("rooms").document(roomCode)
            val batch = db.batch()
            batch.set(
                roomRef.collection("votes").document(voteId),
                mapOf(
                    "roomCode" to roomCode,
                    "hostUid" to room.hostUid,
                    "memberUids" to room.memberUids,
                    "voterUid" to uid,
                    "targetUid" to targetUid,
                    "round" to room.currentRound,
                    "revote" to room.revoteCount,
                    "revealed" to false,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                roomRef.collection("players").document(uid),
                mapOf(
                    "hasVoted" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun tallyOnlineVotes(
        room: OnlineRoomDto,
        players: List<OnlinePlayerDto>
    ): Result<Unit> {
        val roomCode = room.roomCode
        val path = "rooms/$roomCode"
        return try {
            val uid = requireUserId()
            check(room.hostUid == uid) { "Only the host can tally votes." }

            val roomRef = db.collection("rooms").document(roomCode)
            val votesSnap = roomRef.collection("votes")
                .whereArrayContains("memberUids", uid)
                .whereEqualTo("hostUid", uid)
                .whereEqualTo("round", room.currentRound)
                .whereEqualTo("revote", room.revoteCount)
                .get()
                .await()

            val voteRecords = votesSnap.toObjects(VoteRecordDto::class.java)
            val votesByVoter = voteRecords.associate { it.voterUid to it.targetUid }
            val candidates = room.eligibleCandidateUids.ifEmpty { players.map { it.uid } }
            val summary = GameEngine.tallyVotes(votesByVoter, candidates)

            val metaSnap = roomRef.collection("round_meta").document("current").get().await()
            val meta = metaSnap.toObject(RoundMetaDto::class.java)
                ?: return Result.failure(IllegalStateException("Round metadata missing."))
            val imposterIds = meta.imposterUids.toSet()

            val batch = db.batch()
            // Mark votes revealed so all room members can view breakdown
            votesSnap.documents.forEach { doc ->
                batch.update(doc.reference, mapOf("revealed" to true))
            }

            val tallyLong = summary.tally.mapValues { it.value.toLong() }

            if (summary.isTie && room.revoteCount == 0L) {
                // First tie -> prepare vote_results showing tie & allow revote
                batch.update(
                    roomRef,
                    mapOf(
                        "status" to GamePhase.VOTE_RESULTS.wireValue,
                        "eligibleCandidateUids" to summary.topCandidateIds,
                        "voteTally" to tallyLong,
                        "votedOutUid" to FieldValue.delete(),
                        "phaseStartedAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else if (summary.isTie) {
                // Second tie -> Imposter wins!
                val domainPlayers = players.map { GamePlayer(id = it.uid, name = it.displayName, score = it.score.toInt(), roundsWon = it.roundsWon.toInt()) }
                val res = GameEngine.resolveAfterSecondTie(domainPlayers, imposterIds, summary)
                applyOnlineResolutionToBatch(batch, roomRef, room, meta, players, res)
            } else {
                val votedOut = summary.eliminatedPlayerId!!
                if (votedOut in imposterIds) {
                    // Imposter caught! Reveal imposter identity & allow final guess
                    batch.update(
                        roomRef,
                        mapOf(
                            "status" to GamePhase.VOTE_RESULTS.wireValue,
                            "votedOutUid" to votedOut,
                            "voteTally" to tallyLong,
                            "revealedImposterUids" to meta.imposterUids,
                            "phaseStartedAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    // Innocent voted out -> Imposter wins immediately!
                    val domainPlayers = players.map { GamePlayer(id = it.uid, name = it.displayName, score = it.score.toInt(), roundsWon = it.roundsWon.toInt()) }
                    val res = GameEngine.resolveWrongVoteOut(domainPlayers, imposterIds, votedOut, summary)
                    applyOnlineResolutionToBatch(batch, roomRef, room, meta, players, res)
                }
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun startRevote(room: OnlineRoomDto, players: List<OnlinePlayerDto>): Result<Unit> {
        val roomCode = room.roomCode
        val path = "rooms/$roomCode"
        return try {
            requireUserId()
            val roomRef = db.collection("rooms").document(roomCode)
            val batch = db.batch()
            batch.update(
                roomRef,
                mapOf(
                    "status" to GamePhase.VOTING.wireValue,
                    "revoteCount" to 1L,
                    "voteTally" to emptyMap<String, Long>(),
                    "phaseStartedAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            players.forEach { p ->
                batch.update(
                    roomRef.collection("players").document(p.uid),
                    mapOf(
                        "hasVoted" to false,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun submitOnlineImposterGuess(
        room: OnlineRoomDto,
        players: List<OnlinePlayerDto>,
        guess: String
    ): Result<Unit> {
        val roomCode = room.roomCode
        val path = "rooms/$roomCode"
        return try {
            val uid = requireUserId()
            val roomRef = db.collection("rooms").document(roomCode)
            // Compute correctness via playerWordHash OR if host, read round_meta;
            // Actually, if we write the guess to room doc (`imposterFinalGuess`), host finalizes, OR
            // since playerWordHash is on room doc, ANY caught imposter or host can verify guess against playerWordHash,
            // and host finalizes scores + reveals words from round_meta/current!
            val isCorrectByHash = GameEngine.sha256Normalized(guess) == room.playerWordHash
            if (room.hostUid == uid) {
                val metaSnap = roomRef.collection("round_meta").document("current").get().await()
                val meta = metaSnap.toObject(RoundMetaDto::class.java)
                    ?: return Result.failure(IllegalStateException("Round metadata missing."))
                val votesSnap = roomRef.collection("votes")
                    .whereArrayContains("memberUids", uid)
                    .whereEqualTo("hostUid", uid)
                    .whereEqualTo("round", room.currentRound)
                    .whereEqualTo("revote", room.revoteCount)
                    .get()
                    .await()
                val voteRecords = votesSnap.toObjects(VoteRecordDto::class.java)
                val summary = GameEngine.tallyVotes(
                    voteRecords.associate { it.voterUid to it.targetUid },
                    room.eligibleCandidateUids
                )
                val domainPlayers = players.map {
                    GamePlayer(id = it.uid, name = it.displayName, score = it.score.toInt(), roundsWon = it.roundsWon.toInt())
                }
                val res = GameEngine.resolveAfterImposterGuess(
                    players = domainPlayers,
                    imposterIds = meta.imposterUids.toSet(),
                    votedOutImposterId = room.votedOutUid ?: meta.imposterUids.firstOrNull().orEmpty(),
                    guess = guess,
                    actualPlayerWord = meta.playerWord,
                    voteSummary = summary
                )
                val batch = db.batch()
                applyOnlineResolutionToBatch(batch, roomRef, room, meta, players, res)
                batch.commit().await()
            } else {
                // Non-host caught Imposter submits their guess & correctness flag; host observer or room triggers finalization
                roomRef.update(
                    mapOf(
                        "imposterFinalGuess" to guess.trim().take(100),
                        "imposterGuessCorrect" to isCorrectByHash,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun finalizeImposterGuessAsHost(
        room: OnlineRoomDto,
        players: List<OnlinePlayerDto>
    ): Result<Unit> {
        val guess = room.imposterFinalGuess ?: return Result.success(Unit)
        if (room.status != GamePhase.IMPOSTER_GUESS.wireValue) return Result.success(Unit)
        return submitOnlineImposterGuess(room, players, guess)
    }

    private fun applyOnlineResolutionToBatch(
        batch: com.google.firebase.firestore.WriteBatch,
        roomRef: com.google.firebase.firestore.DocumentReference,
        room: OnlineRoomDto,
        meta: RoundMetaDto,
        players: List<OnlinePlayerDto>,
        res: com.example.model.RoundResolution
    ) {
        val nextStatus = if (room.currentRound >= room.totalRounds) {
            GamePhase.FINISHED.wireValue
        } else {
            GamePhase.ROUND_RESULTS.wireValue
        }
        val tallyLong = res.voteSummary?.tally?.mapValues { it.value.toLong() } ?: emptyMap()

        val roomUpdate = mutableMapOf<String, Any>(
            "status" to nextStatus,
            "roundWinner" to res.winner.wireValue,
            "voteTally" to tallyLong,
            "revealedPlayerWord" to meta.playerWord,
            "revealedImposterWord" to meta.imposterWord,
            "revealedPairId" to meta.pairId,
            "revealedTopic" to meta.topic,
            "revealedRegion" to meta.region,
            "revealedDifficulty" to meta.difficulty,
            "revealedImposterUids" to meta.imposterUids,
            "phaseStartedAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        res.votedOutPlayerId?.let { roomUpdate["votedOutUid"] = it }
        res.imposterFinalGuess?.let { roomUpdate["imposterFinalGuess"] = it }
        res.imposterGuessCorrect?.let { roomUpdate["imposterGuessCorrect"] = it }

        batch.update(roomRef, roomUpdate)

        players.forEach { p ->
            val delta = res.scoreDeltas[p.uid] ?: 0
            val wonRound = when (res.winner) {
                RoundWinner.CITIZENS -> p.uid !in res.imposterIds
                RoundWinner.IMPOSTER -> p.uid in res.imposterIds
            }
            val playerUpdate = mutableMapOf<String, Any>(
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (delta > 0) playerUpdate["score"] = FieldValue.increment(delta.toLong())
            if (wonRound) playerUpdate["roundsWon"] = FieldValue.increment(1L)
            batch.update(roomRef.collection("players").document(p.uid), playerUpdate)
        }
    }

    suspend fun returnToLobby(roomCode: String, resetScores: Boolean = false, players: List<OnlinePlayerDto> = emptyList()): Result<Unit> {
        val path = "rooms/$roomCode"
        return try {
            requireUserId()
            val roomRef = db.collection("rooms").document(roomCode)
            val batch = db.batch()
            val roomReset = mutableMapOf<String, Any>(
                "status" to GamePhase.LOBBY.wireValue,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (resetScores) {
                roomReset["currentRound"] = 0L
            }
            batch.update(roomRef, roomReset)
            if (resetScores) {
                players.forEach { p ->
                    batch.update(
                        roomRef.collection("players").document(p.uid),
                        mapOf(
                            "score" to 0L,
                            "roundsWon" to 0L,
                            "wordRevealed" to false,
                            "clueCompleted" to false,
                            "hasVoted" to false,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun setConnectionStatus(roomCode: String, connected: Boolean): Result<Unit> {
        var path = "rooms/$roomCode/players"
        return try {
            val uid = auth.currentUser?.uid ?: return Result.success(Unit)
            path = "rooms/$roomCode/players/$uid"
            db.collection("rooms").document(roomCode)
                .collection("players").document(uid)
                .update(
                    mapOf(
                        "connected" to connected,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- Admin Cloud Word Bank Sync ---
    suspend fun saveCloudWordPair(pair: WordPair): Result<Unit> {
        val path = "word_pairs/${pair.id}"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("word_pairs").document(pair.id)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "region" to pair.region,
                        "topic" to pair.topic,
                        "playerWord" to pair.playerWord,
                        "imposterWord" to pair.imposterWord,
                        "difficulty" to pair.difficulty,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "pairId" to pair.id,
                        "region" to pair.region,
                        "topic" to pair.topic,
                        "playerWord" to pair.playerWord,
                        "imposterWord" to pair.imposterWord,
                        "difficulty" to pair.difficulty,
                        "createdBy" to uid,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteCloudWordPair(pairId: String): Result<Unit> {
        val path = "word_pairs/$pairId"
        return try {
            requireUserId()
            db.collection("word_pairs").document(pairId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }
}

private object DifficultyFilterMapper {
    fun from(raw: String): com.example.model.DifficultyFilter =
        com.example.model.DifficultyFilter.fromWire(raw)
}

private object RegionFilterMapper {
    fun from(raw: String): com.example.model.RegionFilter =
        com.example.model.RegionFilter.fromWire(raw)
}
