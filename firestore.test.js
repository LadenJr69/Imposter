const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const HOST_UID = "host_alice";
const PLAYER2_UID = "player_bob";
const PLAYER3_UID = "player_charlie";
const OUTSIDER_UID = "outsider_eve";
const ADMIN_EMAIL = "soundlesstricks07@gmail.com";
const ROOM_CODE = "BDG789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function pastTimestamp(msAgo = 1500) {
  return new Date(Date.now() - msAgo);
}

function buildRoomPayload(hostUid, roomCode = ROOM_CODE, ts = pastTimestamp()) {
  return {
    roomCode,
    roomName: "Dhaka Squad",
    hostUid,
    status: "lobby",
    currentRound: 0,
    totalRounds: 5,
    maxPlayers: 6,
    imposterCount: 1,
    difficulty: "Mixed",
    region: "All",
    selectedTopics: [],
    clueTimerSeconds: 45,
    discussionTimerEnabled: true,
    discussionTimerSeconds: 90,
    votingTimerEnabled: false,
    votingTimerSeconds: 45,
    memberUids: [hostUid],
    turnOrder: [],
    currentTurnIndex: 0,
    revoteCount: 0,
    eligibleCandidateUids: [],
    usedPairIds: [],
    playerWordHash: "",
    voteTally: {},
    revealedImposterUids: [],
    phaseStartedAt: ts,
    createdAt: ts,
    updatedAt: ts,
  };
}

function buildPlayerPayload(uid, roomCode, memberUids, host = false, ts = pastTimestamp()) {
  return {
    uid,
    roomCode,
    memberUids,
    displayName: uid,
    avatarId: 0,
    score: 0,
    roundsWon: 0,
    connected: true,
    host,
    wordRevealed: false,
    clueCompleted: false,
    hasVoted: false,
    joinedAt: ts,
    updatedAt: ts,
  };
}

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

test("Unauthenticated users cannot read or write rooms, secrets, votes, or word_pairs", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("rooms").doc(ROOM_CODE).get());
  await assertFails(unauthDb.collection("rooms").get());
  await assertFails(
    unauthDb.collection("rooms").doc(ROOM_CODE).set(buildRoomPayload(HOST_UID))
  );
  await assertFails(unauthDb.collection("word_pairs").get());
});

test("Host creates room + player batch; Bob joins in lobby; Bob blocked after game starts", async () => {
  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const bobDb = testEnv.authenticatedContext(PLAYER2_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(PLAYER3_UID).firestore();
  const ts = pastTimestamp();

  const createBatch = hostDb.batch();
  createBatch.set(hostDb.collection("rooms").doc(ROOM_CODE), buildRoomPayload(HOST_UID, ROOM_CODE, ts));
  createBatch.set(
    hostDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(HOST_UID),
    buildPlayerPayload(HOST_UID, ROOM_CODE, [HOST_UID], true, ts)
  );
  await assertSucceeds(createBatch.commit());

  // Bob joins in lobby via batch updating room.memberUids + creating players/bob
  const membersWithBob = [HOST_UID, PLAYER2_UID];
  const joinBatch = bobDb.batch();
  joinBatch.update(bobDb.collection("rooms").doc(ROOM_CODE), {
    memberUids: membersWithBob,
    updatedAt: pastTimestamp(500),
  });
  joinBatch.set(
    bobDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(PLAYER2_UID),
    buildPlayerPayload(PLAYER2_UID, ROOM_CODE, membersWithBob, false, pastTimestamp(500))
  );
  await assertSucceeds(joinBatch.commit());

  // Move room status to 'reveal' as host
  await assertSucceeds(
    hostDb.collection("rooms").doc(ROOM_CODE).update({
      status: "reveal",
      currentRound: 1,
      updatedAt: pastTimestamp(200),
    })
  );

  // Charlie cannot join once status != 'lobby'
  const lateBatch = charlieDb.batch();
  lateBatch.update(charlieDb.collection("rooms").doc(ROOM_CODE), {
    memberUids: [HOST_UID, PLAYER2_UID, PLAYER3_UID],
    updatedAt: pastTimestamp(100),
  });
  lateBatch.set(
    charlieDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(PLAYER3_UID),
    buildPlayerPayload(PLAYER3_UID, ROOM_CODE, [HOST_UID, PLAYER2_UID, PLAYER3_UID], false, pastTimestamp(100))
  );
  await assertFails(lateBatch.commit());
});

test("Secret word isolation: each player can only get their own secret; list denied; round_meta host-only", async () => {
  const ts = pastTimestamp();
  const members = [HOST_UID, PLAYER2_UID, PLAYER3_UID];
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    const room = buildRoomPayload(HOST_UID, ROOM_CODE, ts);
    room.status = "reveal";
    room.currentRound = 1;
    room.memberUids = members;
    room.turnOrder = members;
    room.eligibleCandidateUids = members;
    await adminDb.collection("rooms").doc(ROOM_CODE).set(room);
    await adminDb.collection("rooms").doc(ROOM_CODE).collection("secrets").doc(HOST_UID).set({
      uid: HOST_UID,
      roomCode: ROOM_CODE,
      round: 1,
      assignedWord: "Shakib Al Hasan",
      role: "citizen",
      updatedAt: ts,
    });
    await adminDb.collection("rooms").doc(ROOM_CODE).collection("secrets").doc(PLAYER2_UID).set({
      uid: PLAYER2_UID,
      roomCode: ROOM_CODE,
      round: 1,
      assignedWord: "Cricketer",
      role: "imposter",
      updatedAt: ts,
    });
    await adminDb.collection("rooms").doc(ROOM_CODE).collection("round_meta").doc("current").set({
      roomCode: ROOM_CODE,
      hostUid: HOST_UID,
      round: 1,
      pairId: "BDG-001",
      topic: "Bangladeshi Cricketers",
      region: "Bangladesh",
      difficulty: "Easy",
      playerWord: "Shakib Al Hasan",
      imposterWord: "Cricketer",
      imposterUids: [PLAYER2_UID],
      updatedAt: ts,
    });
  });

  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const bobDb = testEnv.authenticatedContext(PLAYER2_UID).firestore();
  const outsiderDb = testEnv.authenticatedContext(OUTSIDER_UID).firestore();

  // Each player can read ONLY their own secret
  await assertSucceeds(hostDb.collection("rooms").doc(ROOM_CODE).collection("secrets").doc(HOST_UID).get());
  await assertSucceeds(bobDb.collection("rooms").doc(ROOM_CODE).collection("secrets").doc(PLAYER2_UID).get());

  // Cross-player secret reads and listing all secrets are denied
  await assertFails(bobDb.collection("rooms").doc(ROOM_CODE).collection("secrets").doc(HOST_UID).get());
  await assertFails(hostDb.collection("rooms").doc(ROOM_CODE).collection("secrets").doc(PLAYER2_UID).get());
  await assertFails(hostDb.collection("rooms").doc(ROOM_CODE).collection("secrets").get());
  await assertFails(outsiderDb.collection("rooms").doc(ROOM_CODE).collection("secrets").doc(PLAYER2_UID).get());

  // Host can read round_meta/current; non-host cannot
  await assertSucceeds(hostDb.collection("rooms").doc(ROOM_CODE).collection("round_meta").doc("current").get());
  await assertFails(bobDb.collection("rooms").doc(ROOM_CODE).collection("round_meta").doc("current").get());
  await assertFails(outsiderDb.collection("rooms").doc(ROOM_CODE).collection("round_meta").doc("current").get());
});

test("Voting rules: self-vote denied, double vote denied, non-host cannot read unrevealed votes", async () => {
  const ts = pastTimestamp();
  const members = [HOST_UID, PLAYER2_UID, PLAYER3_UID];
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    const room = buildRoomPayload(HOST_UID, ROOM_CODE, ts);
    room.status = "voting";
    room.currentRound = 1;
    room.memberUids = members;
    room.eligibleCandidateUids = members;
    await adminDb.collection("rooms").doc(ROOM_CODE).set(room);
    for (const uid of members) {
      await adminDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(uid).set(
        buildPlayerPayload(uid, ROOM_CODE, members, uid === HOST_UID, ts)
      );
    }
  });

  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const bobDb = testEnv.authenticatedContext(PLAYER2_UID).firestore();
  const votesRefBob = bobDb.collection("rooms").doc(ROOM_CODE).collection("votes");

  // Self-vote fails
  await assertFails(
    votesRefBob.doc(`1_0_${PLAYER2_UID}`).set({
      roomCode: ROOM_CODE,
      hostUid: HOST_UID,
      memberUids: members,
      voterUid: PLAYER2_UID,
      targetUid: PLAYER2_UID,
      round: 1,
      revote: 0,
      revealed: false,
      createdAt: pastTimestamp(500),
    })
  );

  // Valid vote by Bob for Charlie succeeds
  await assertSucceeds(
    votesRefBob.doc(`1_0_${PLAYER2_UID}`).set({
      roomCode: ROOM_CODE,
      hostUid: HOST_UID,
      memberUids: members,
      voterUid: PLAYER2_UID,
      targetUid: PLAYER3_UID,
      round: 1,
      revote: 0,
      revealed: false,
      createdAt: pastTimestamp(400),
    })
  );

  // Forged vote ID or changing vote directly fails
  await assertFails(
    votesRefBob.doc(`1_0_${PLAYER2_UID}`).update({
      targetUid: HOST_UID,
    })
  );

  // Unrevealed list query by Bob without revealed == true fails; with revealed == true succeeds
  await assertFails(
    votesRefBob.where("memberUids", "array-contains", PLAYER2_UID).get()
  );
  await assertSucceeds(
    votesRefBob
      .where("memberUids", "array-contains", PLAYER2_UID)
      .where("round", "==", 1)
      .where("revote", "==", 0)
      .where("revealed", "==", true)
      .get()
  );

  // Host query with hostUid == HOST_UID succeeds and host can reveal vote
  const hostVotesSnap = await assertSucceeds(
    hostDb
      .collection("rooms")
      .doc(ROOM_CODE)
      .collection("votes")
      .where("memberUids", "array-contains", HOST_UID)
      .where("hostUid", "==", HOST_UID)
      .where("round", "==", 1)
      .where("revote", "==", 0)
      .get()
  );
  await assertSucceeds(hostVotesSnap.docs[0].ref.update({ revealed: true }));
});

test("Shadow updates, future timestamps, and self-score cheating are rejected", async () => {
  const ts = pastTimestamp();
  const members = [HOST_UID, PLAYER2_UID];
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    const room = buildRoomPayload(HOST_UID, ROOM_CODE, ts);
    room.memberUids = members;
    await adminDb.collection("rooms").doc(ROOM_CODE).set(room);
    await adminDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(PLAYER2_UID).set(
      buildPlayerPayload(PLAYER2_UID, ROOM_CODE, members, false, ts)
    );
  });

  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const bobDb = testEnv.authenticatedContext(PLAYER2_UID).firestore();

  // Ghost field in room creation rejected
  const ghostRoom = buildRoomPayload(HOST_UID, "NEW123", ts);
  ghostRoom.isVerified = true;
  await assertFails(hostDb.collection("rooms").doc("NEW123").set(ghostRoom));

  // Future timestamp rejected
  await assertFails(
    hostDb.collection("rooms").doc("NEW124").set(
      buildRoomPayload(HOST_UID, "NEW124", new Date(Date.now() + 60000))
    )
  );

  // Non-host player cannot boost their own score or grant host status
  await assertFails(
    bobDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(PLAYER2_UID).update({
      score: 99,
      updatedAt: pastTimestamp(100),
    })
  );
  await assertFails(
    bobDb.collection("rooms").doc(ROOM_CODE).collection("players").doc(PLAYER2_UID).update({
      host: true,
      updatedAt: pastTimestamp(100),
    })
  );
});

test("Filtered queries match Kotlin repository; unfiltered top-level rooms list fails", async () => {
  const ts = pastTimestamp();
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx.firestore().collection("rooms").doc(ROOM_CODE).set(buildRoomPayload(HOST_UID, ROOM_CODE, ts));
  });

  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  await assertSucceeds(
    hostDb.collection("rooms").where("memberUids", "array-contains", HOST_UID).get()
  );
  await assertFails(hostDb.collection("rooms").get());
});

test("Admin word_pairs access enforces verified email or /admins/{uid}; rejects spoofed unverified email", async () => {
  const verifiedAdminDb = testEnv
    .authenticatedContext("admin_uid", { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const spoofedAdminDb = testEnv
    .authenticatedContext("spoof_uid", { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const normalUserDb = testEnv
    .authenticatedContext(PLAYER2_UID, { email: "player@example.com", email_verified: true })
    .firestore();

  const ts = pastTimestamp();
  const pairDoc = {
    pairId: "CUST-001",
    region: "Bangladesh",
    topic: "Street Food",
    playerWord: "Fuchka",
    imposterWord: "Street Snack",
    difficulty: "Easy",
    createdBy: "admin_uid",
    createdAt: ts,
    updatedAt: ts,
  };

  await assertFails(normalUserDb.collection("word_pairs").doc("CUST-001").set(pairDoc));
  await assertFails(
    spoofedAdminDb.collection("word_pairs").doc("CUST-001").set({ ...pairDoc, createdBy: "spoof_uid" })
  );
  await assertSucceeds(verifiedAdminDb.collection("word_pairs").doc("CUST-001").set(pairDoc));
  await assertSucceeds(
    verifiedAdminDb.collection("word_pairs").doc("CUST-001").update({
      playerWord: "Chotpoti",
      updatedAt: pastTimestamp(200),
    })
  );
  await assertFails(normalUserDb.collection("word_pairs").get());
  await assertSucceeds(verifiedAdminDb.collection("word_pairs").get());
});

test("Gameplay transitions: current speaker advances clue turn; caught imposter submits guess; terminal lock enforced", async () => {
  const ts = pastTimestamp();
  const members = [HOST_UID, PLAYER2_UID, PLAYER3_UID];
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const room = buildRoomPayload(HOST_UID, ROOM_CODE, ts);
    room.status = "clues";
    room.currentRound = 1;
    room.memberUids = members;
    room.turnOrder = [PLAYER2_UID, HOST_UID, PLAYER3_UID];
    room.currentTurnIndex = 0;
    room.eligibleCandidateUids = members;
    await ctx.firestore().collection("rooms").doc(ROOM_CODE).set(room);
  });

  const hostDb = testEnv.authenticatedContext(HOST_UID).firestore();
  const bobDb = testEnv.authenticatedContext(PLAYER2_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(PLAYER3_UID).firestore();

  // Charlie (not current speaker) cannot advance Bob's clue turn
  await assertFails(
    charlieDb.collection("rooms").doc(ROOM_CODE).update({
      currentTurnIndex: 1,
      status: "clues",
      updatedAt: pastTimestamp(400),
    })
  );

  // Bob (current speaker at turnIndex 0) can advance clue turn
  await assertSucceeds(
    bobDb.collection("rooms").doc(ROOM_CODE).update({
      currentTurnIndex: 1,
      status: "clues",
      updatedAt: pastTimestamp(300),
    })
  );

  // Move to imposter_guess with Bob as votedOutUid
  await assertSucceeds(
    hostDb.collection("rooms").doc(ROOM_CODE).update({
      status: "imposter_guess",
      votedOutUid: PLAYER2_UID,
      updatedAt: pastTimestamp(250),
    })
  );

  // Charlie cannot submit imposter guess; Bob (votedOutUid) can
  await assertFails(
    charlieDb.collection("rooms").doc(ROOM_CODE).update({
      imposterFinalGuess: "Shakib Al Hasan",
      imposterGuessCorrect: true,
      updatedAt: pastTimestamp(200),
    })
  );
  await assertSucceeds(
    bobDb.collection("rooms").doc(ROOM_CODE).update({
      imposterFinalGuess: "Shakib Al Hasan",
      imposterGuessCorrect: true,
      updatedAt: pastTimestamp(200),
    })
  );

  // Move to finished -> terminal lock forbids non-reset transition to 'voting', allows reset to 'lobby'
  await assertSucceeds(
    hostDb.collection("rooms").doc(ROOM_CODE).update({
      status: "finished",
      roundWinner: "imposter",
      updatedAt: pastTimestamp(150),
    })
  );
  await assertFails(
    hostDb.collection("rooms").doc(ROOM_CODE).update({
      status: "voting",
      updatedAt: pastTimestamp(100),
    })
  );
  await assertSucceeds(
    hostDb.collection("rooms").doc(ROOM_CODE).update({
      status: "lobby",
      currentRound: 0,
      updatedAt: pastTimestamp(100),
    })
  );
});

