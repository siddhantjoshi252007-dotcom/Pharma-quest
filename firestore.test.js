const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_pharma_123";
const BOB_UID = "bob_pharma_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfile(uid, now) {
  return {
    userId: uid,
    displayName: "Aarav Sharma",
    currentSemester: 1,
    xp: 120,
    coins: 50,
    hearts: 5,
    streakDays: 3,
    streakFreezes: 1,
    lastStudyDayKey: "2026-12-18",
    dailyGoalMinutes: 30,
    avatarTheme: "EMERALD",
    unlockedThemes: ["EMERALD"],
    unlockedBadges: ["first_quest"],
    claimedChestIds: [],
    totalStudyMinutes: 45,
    totalQuestsWon: 2,
    createdAt: now,
    updatedAt: now,
  };
}

function validNodeProgress(uid, nodeId, now) {
  return {
    userId: uid,
    nodeId,
    semester: 1,
    stars: 3,
    bestScore: 100,
    completedTopics: ["t1", "t2"],
    questCleared: true,
    flashcardsReviewed: 5,
    createdAt: now,
    updatedAt: now,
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

test("Unauthenticated user cannot read or write any user collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, now)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("nodeProgress").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("studyLogs").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("notes").get());
});

test("Owner can create, read, and partially update UserProfile; rejects ghost fields & future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const later = new Date(Date.now() - 1000);

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created)));
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Valid partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 200,
      coins: 80,
      hearts: 4,
      updatedAt: later,
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: later,
      updatedAt: later,
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      xp: 220,
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Reject shadow/ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: later,
    })
  );

  // Reject invalid theme enum
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      avatarTheme: "NAVY_BLACK",
      updatedAt: later,
    })
  );

  // Reject extra @DocumentId field on create
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).set({
      ...validProfile(BOB_UID, created),
      id: BOB_UID,
    })
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's data", async () => {
  const created = new Date(Date.now() - 10000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(ALICE_UID).set(validProfile(ALICE_UID, created));
    await db.collection("users").doc(ALICE_UID).collection("nodeProgress").doc("sem1_bp101t_u1")
      .set(validNodeProgress(ALICE_UID, "sem1_bp101t_u1", created));
    await db.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      userId: ALICE_UID,
      title: "Anatomy Revision",
      body: "Memorize cranial nerves",
      subjectCode: "BP101T",
      emoji: "🧠",
      done: false,
      createdAt: created,
      updatedAt: created,
    });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ xp: 99999, updatedAt: new Date(Date.now() - 1000) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("nodeProgress").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("notes").get());
});

test("Owner nodeProgress, studyLogs, and notes follow exact Kotlin shapes and bounds", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const later = new Date(Date.now() - 1000);

  // nodeProgress create + list + partial update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("nodeProgress").doc("sem1_bp101t_u1")
      .set(validNodeProgress(ALICE_UID, "sem1_bp101t_u1", created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("nodeProgress").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("nodeProgress").doc("sem1_bp101t_u1")
      .update({
        completedTopics: ["t1", "t2", "t3"],
        flashcardsReviewed: 8,
        updatedAt: later,
      })
  );
  // Reject stars > 3
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("nodeProgress").doc("sem1_bp101t_u1")
      .update({ stars: 5, updatedAt: later })
  );
  // Reject mismatched nodeId
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("nodeProgress").doc("sem1_bp101t_u2")
      .set(validNodeProgress(ALICE_UID, "wrong_id", created))
  );

  // studyLogs create (immutable, no update allowed) + list
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studyLogs").doc("log_1").set({
      userId: ALICE_UID,
      subjectCode: "BP103T",
      subjectTitle: "Pharmaceutics I",
      emoji: "💊",
      minutes: 25,
      xpEarned: 60,
      coinsEarned: 20,
      dayKey: "2026-12-18",
      createdAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("studyLogs").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("studyLogs").doc("log_1")
      .update({ minutes: 90 })
  );

  // notes create + list + update + delete
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").set({
      userId: ALICE_UID,
      title: "Titration Lab",
      body: "Standardize NaOH before viva",
      subjectCode: "BP102T",
      emoji: "🧪",
      done: false,
      createdAt: created,
      updatedAt: created,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").get()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").update({
      done: true,
      updatedAt: later,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("notes").doc("note_1").delete()
  );
});
