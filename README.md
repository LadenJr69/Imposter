# DESH CHINI – The Undercover Game

> **Know the World. Discover the Imposter.**

DESH CHINI is a modern, mobile-first Android social deduction word game built with Kotlin and Jetpack Compose (Material 3). Designed around Bangladesh and international general knowledge, players receive a secret word—while one or more hidden Imposters receive only a broader category or related hint—and must deduce who does not know the exact word through clues, discussion, and secret voting.

---

## Core Features

- **Bilingual Experience (Bangla Default + English Toggle)**:
  - Launches in Bangla (`বাংলা`) by default and switches cleanly between Bangla and English at any time.
- **Two Playable Game Modes**:
  - **Local Pass & Play (Fully Offline)**: Single-device pass-and-play for 3–10 players with explicit handoff confirmation, immediate word hiding before passing, clue turn timers, discussion, secret pass-the-phone ballots, revotes, and scoring.
  - **Online Multiplayer (Firebase Firestore + Google Sign-In)**: Private 6-character room codes, host-controlled settings and round lifecycle, live player connection status, reconnection support, strict late-join blocking after a match starts, and cryptographic/Firestore-rule secret isolation.
- **500 Curated Word Pairs**:
  - Imports all 500 original word pairs (`BDG-001` through `BDG-500`, spanning 240 Bangladesh and 260 International entries across Easy, Medium, and Hard difficulties) without substitution.
  - Supports region, difficulty, and topic/category filtering and guarantees non-repeating pairs within a session.
- **Full Deduction & Scoring Rules**:
  - Supports 3–10 players and dynamic Imposter caps (1 Imposter for 3–5 players, up to 2 for 6–8, up to 3 for 9–10).
  - Rounds (`3, 5, 7, 10`), Clue timers (`30s, 45s, 60s`), optional Discussion & Voting timers, Sound effects, and Haptic feedback.
  - **Tie Handling**: First tie triggers a restricted revote among tied candidates; a second consecutive tie awards the round to the Imposter.
  - **Imposter Final Guess**: Caught Imposters get one final attempt to guess the Citizens' exact word to steal the round.
  - **Scoring**: `+1` to Citizens who vote out the Imposter (when the Imposter misses the final guess); `+2` to the Imposter for surviving or guessing the exact word.
- **Knowledge Cards & Persistent Leaderboard**:
  - Post-round bilingual educational cards explaining the topic and verified cultural/general-knowledge facts.
- **Admin Word Management**:
  - Restricted to verified admin accounts (`soundlesstricks07@gmail.com` or `/admins/{uid}` allowlist) for searching, filtering, adding/editing/deleting pairs, and JSON import/export.

---

## Firestore Database Schema & Zero-Trust Privacy

The backend targets the single provisioned Firestore database defined in `app/src/main/res/values/firebase_applet_config.xml` (`firestore_database_id`).

| Collection Path | Purpose & Access Control |
|---|---|
| `/rooms/{roomCode}` | Public lobby state, game settings, turn order, eligible candidates, and `playerWordHash` (SHA-256 of normalized player word). Plain words and imposter UIDs are never stored here during active gameplay. |
| `/rooms/{roomCode}/players/{playerUid}` | Player display name, avatar, connection status, readiness flags, scores, and denormalized `memberUids` for O(1) rule-enforced list queries. |
| `/rooms/{roomCode}/secrets/{playerUid}` | Strictly isolated per-player secret (`assignedWord`, `role`, `round`). Readable **only** by `request.auth.uid == playerUid`; collection `list` is permanently disabled. |
| `/rooms/{roomCode}/round_meta/current` | Host-only round resolution record (`playerWord`, `imposterWord`, `imposterUids`, `topic`, `region`, `difficulty`). |
| `/rooms/{roomCode}/votes/{voteId}` | Secret ballots keyed by `{round}_{revote}_{voterUid}`. Prevents self-voting and duplicate ballots; non-host players can only read votes once `revealed == true`. |
| `/word_pairs/{pairId}` | Admin-managed cloud word bank additions/edits (`isAdmin()` enforced). |
| `/admins/{uid}` | Server-managed admin UID markers (`list` and client writes disabled). |

---

## Setup & Deployment Instructions

1. **Firebase & Google Sign-In**:
   - Online multiplayer requires Google Sign-In via Jetpack Credential Manager (`GetSignInWithGoogleOption`) and Firebase Authentication.
   - `app/google-services.json` and `app/src/main/res/values/firebase_applet_config.xml` hold the provisioned Firebase project and database ID.
   - Local Pass & Play mode, all 500 bundled word pairs (`app/src/main/assets/word_pairs.json`), Knowledge Cards, and User Settings work completely offline without signing in.
2. **Environment Variables (`.env`)**:
   - Never hardcode secrets or API keys in Kotlin or Gradle source files. Use AI Studio Secrets / `.env` (see `.env.example`) if extending third-party APIs.
3. **Security Rules & Local Testing**:
   - Security rules live in `firestore.rules` (mirrored by `firebase-blueprint.json`).
   - Run local rules verification against the Firestore Emulator (port `8085`):
     ```bash
     firebase emulators:exec --only firestore --project demo-no-project "node --test firestore.test.js"
     ```
4. **Build & Run Tests**:
   ```bash
   gradle :app:compileDebugKotlin
   gradle :app:testDebugUnitTest
   gradle :app:assembleDebug
   ```
5. **Deploying Firestore Rules**:
   - Deploy `firestore.rules` to the configured named database before releasing to players.
