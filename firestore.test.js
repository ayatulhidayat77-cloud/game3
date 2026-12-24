const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "family_alice_123";
const BOB_UID = "family_bob_456";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function makeProfilePayload(userId, profileKey, displayName, ts) {
  return {
    userId,
    profileKey,
    displayName,
    stars: 0,
    bestStreak: 0,
    arcadeBest: 0,
    tambahCorrect: 0,
    tambahTotal: 0,
    kurangCorrect: 0,
    kurangTotal: 0,
    kaliCorrect: 0,
    kaliTotal: 0,
    bagiCorrect: 0,
    bagiTotal: 0,
    bacaCorrect: 0,
    bacaTotal: 0,
    bahasaCorrect: 0,
    bahasaTotal: 0,
    lastAgeTier: "tunas",
    createdAt: ts,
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

test("Unauthenticated user cannot read or write learner_profiles", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const ts = new Date(Date.now() - 2000);

  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("learner_profiles").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("learner_profiles")
      .doc("ali")
      .set(makeProfilePayload(ALICE_UID, "ali", "Ali", ts))
  );
});

test("Owner can list empty subcollection, create, update progress, change age tier, and reset", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const profilesCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("learner_profiles");

  // Empty subcollection list query must succeed (mirrors observeProfiles)
  await assertSucceeds(profilesCol.get());

  // Create ali profile matching Kotlin create map (no @DocumentId `id` field)
  await assertSucceeds(
    profilesCol.doc("ali").set(makeProfilePayload(ALICE_UID, "ali", "Ali", created))
  );

  // Get single profile
  await assertSucceeds(profilesCol.doc("ali").get());

  // Partial progress update (mirrors recordAnswer / recordArcadeScore including bahasa)
  await assertSucceeds(
    profilesCol.doc("ali").update({
      stars: 12,
      bestStreak: 5,
      arcadeBest: 65,
      tambahCorrect: 5,
      tambahTotal: 5,
      bahasaCorrect: 4,
      bahasaTotal: 5,
      lastAgeTier: "cerdas",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Partial preference update (mirrors updateAgeTier)
  await assertSucceeds(
    profilesCol.doc("ali").update({
      lastAgeTier: "juara",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reset progress (all counters back to 0)
  await assertSucceeds(
    profilesCol.doc("ali").update({
      stars: 0,
      bestStreak: 0,
      arcadeBest: 0,
      tambahCorrect: 0,
      tambahTotal: 0,
      kurangCorrect: 0,
      kurangTotal: 0,
      kaliCorrect: 0,
      kaliTotal: 0,
      bagiCorrect: 0,
      bagiTotal: 0,
      bacaCorrect: 0,
      bacaTotal: 0,
      bahasaCorrect: 0,
      bahasaTotal: 0,
      updatedAt: new Date(Date.now() - 200),
    })
  );
});

test("Cross-user access is strictly denied", async () => {
  const ts = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    await ctx
      .firestore()
      .collection("users")
      .doc(BOB_UID)
      .collection("learner_profiles")
      .doc("dila")
      .set(makeProfilePayload(BOB_UID, "dila", "Dila", ts));
  });

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobRef = aliceDb
    .collection("users")
    .doc(BOB_UID)
    .collection("learner_profiles")
    .doc("dila");

  await assertFails(bobRef.get());
  await assertFails(
    aliceDb.collection("users").doc(BOB_UID).collection("learner_profiles").get()
  );
  await assertFails(
    bobRef.update({
      stars: 999,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertFails(bobRef.delete());
});

test("Schema validation rejects ghost fields, invalid keys, future timestamps, impossible stats, and immutable mutations", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);
  const profilesCol = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("learner_profiles");

  // Reject @DocumentId `id` field inside body
  await assertFails(
    profilesCol.doc("syifa").set({
      ...makeProfilePayload(ALICE_UID, "syifa", "Syifa", created),
      id: "syifa",
    })
  );

  // Reject ghost field
  await assertFails(
    profilesCol.doc("syifa").set({
      ...makeProfilePayload(ALICE_UID, "syifa", "Syifa", created),
      isAdmin: true,
    })
  );

  // Reject mismatched profileId / unknown profileKey
  await assertFails(
    profilesCol.doc("unknown").set(
      makeProfilePayload(ALICE_UID, "unknown", "Unknown", created)
    )
  );

  // Reject future timestamp
  await assertFails(
    profilesCol.doc("dila").set(
      makeProfilePayload(ALICE_UID, "dila", "Dila", new Date(Date.now() + 60000))
    )
  );

  // Valid create for update tests
  await assertSucceeds(
    profilesCol.doc("dila").set(makeProfilePayload(ALICE_UID, "dila", "Dila", created))
  );

  // Reject correct > total
  await assertFails(
    profilesCol.doc("dila").update({
      tambahCorrect: 6,
      tambahTotal: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid age tier
  await assertFails(
    profilesCol.doc("dila").update({
      lastAgeTier: "master",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    profilesCol.doc("dila").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable displayName modification
  await assertFails(
    profilesCol.doc("dila").update({
      displayName: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Custom materials: owner can list, create, update, and delete; unauth & cross-user denied", async () => {
  const ts = new Date(Date.now() - 5000);
  const validMaterial = {
    userId: ALICE_UID,
    title: "Latihan Perkalian 6",
    category: "kali",
    ageTier: "cerdas",
    question: "Berapakah hasil dari 6 x 4?",
    correctAnswer: "24",
    wrongOption1: "20",
    wrongOption2: "18",
    wrongOption3: "28",
    explanation: "6 x 4 sama dengan 6 + 6 + 6 + 6 = 24.",
    createdAt: ts,
    updatedAt: ts,
  };

  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("custom_materials").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("custom_materials").doc("mat_1").set(validMaterial)
  );

  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const matCol = aliceDb.collection("users").doc(ALICE_UID).collection("custom_materials");

  // Empty list query succeeds
  await assertSucceeds(matCol.get());

  // Valid create succeeds
  await assertSucceeds(matCol.doc("mat_1").set(validMaterial));

  // Valid partial edit succeeds
  await assertSucceeds(
    matCol.doc("mat_1").update({
      title: "Perkalian 6 Lanjutan",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field or invalid category
  await assertFails(
    matCol.doc("mat_2").set({
      ...validMaterial,
      id: "mat_2",
    })
  );
  await assertFails(
    matCol.doc("mat_3").set({
      ...validMaterial,
      category: "invalid_cat",
    })
  );

  // Cross-user read/write/delete denied
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const aliceMatFromBob = bobDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("custom_materials")
    .doc("mat_1");
  await assertFails(aliceMatFromBob.get());
  await assertFails(aliceMatFromBob.delete());

  // Owner delete succeeds
  await assertSucceeds(matCol.doc("mat_1").delete());
});

