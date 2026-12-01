const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProfilePayload(uid, createdDate) {
  return {
    userId: uid,
    displayName: "Aarav",
    activeMode: "FOCUSED",
    mood: "HAPPY",
    autoMood: true,
    wallpaper: "PURPLE_NEON",
    glowIntensity: 0.85,
    voiceEnabled: true,
    voicePitch: 1.12,
    voiceRate: 1.0,
    hinglishLevel: "BALANCED",
    shortReplies: true,
    alwaysSayAi: true,
    appLockEnabled: false,
    pinCode: "",
    geminiModel: "gemini-3.8-flash",
    activeKeySlot: 1,
    licenseKey: "",
    licenseTier: "FREE",
    memorySummary: "Likes neon aesthetics and content planning.",
    glbAutoRotate: true,
    createdAt: createdDate,
    updatedAt: createdDate,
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

test("Unauthenticated user cannot read or write profile or messages", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, past))
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("messages").get()
  );
});

test("Owner can create, read, and partially update UserProfile; rejects ghost fields & future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  // Partial update mirroring Kotlin repository update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      mood: "SAD",
      activeMode: "CALM",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field (shadow update)
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject tampered future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      mood: "ANGRY",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation: Alice cannot read or write Bob's profile or messages", async () => {
  await testEnv.withSecurityRulesDisabled(async (context) => {
    const db = context.firestore();
    const past = new Date(Date.now() - 10000);
    await db.collection("users").doc(BOB_UID).set(validProfilePayload(BOB_UID, past));
    await db
      .collection("users")
      .doc(BOB_UID)
      .collection("messages")
      .doc("msg_1")
      .set({
        userId: BOB_UID,
        sender: "USER",
        text: "Secret message",
        mood: "HAPPY",
        mode: "FOCUSED",
        createdAt: past,
      });
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(aliceDb.collection("users").doc(BOB_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).update({ displayName: "Hacked" })
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("messages").get()
  );
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("messages").doc("msg_1").delete()
  );
});

test("Owner can create, list, and delete messages; rejects @DocumentId `id` field and invalid sender", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const now = new Date(Date.now() - 2000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("messages")
      .doc("msg_1")
      .set({
        userId: ALICE_UID,
        sender: "USER",
        text: "Help me plan content for tomorrow",
        mood: "HAPPY",
        mode: "FOCUSED",
        createdAt: now,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("messages")
      .orderBy("createdAt", "asc")
      .get()
  );

  // Reject extra @DocumentId 'id' field
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("messages")
      .doc("msg_2")
      .set({
        id: "msg_2",
        userId: ALICE_UID,
        sender: "MAYA",
        text: "Hi!",
        mood: "HAPPY",
        mode: "FOCUSED",
        createdAt: now,
      })
  );

  // Reject invalid sender enum
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("messages")
      .doc("msg_3")
      .set({
        userId: ALICE_UID,
        sender: "ADMIN",
        text: "Invalid",
        mood: "HAPPY",
        mode: "FOCUSED",
        createdAt: now,
      })
  );

  // Allow delete by owner
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("messages")
      .doc("msg_1")
      .delete()
  );
});
