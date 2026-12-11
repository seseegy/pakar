const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_uid_123";
const BOB_UID = "bob_uid_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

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

test("Unauthenticated user cannot read or write user profile, progress, or quiz attempts", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice",
      username: "alice_umpku",
      authProvider: "GOOGLE",
      onboardingCompleted: false,
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("learning_progress").get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").get());
});

test("Owner can create and partially update UserProfile; immutable fields and shadow fields rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Siti Rahmawati",
      username: "siti_pakar",
      authProvider: "GOOGLE",
      onboardingCompleted: false,
      createdAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Siti Rahmawati S.Kep",
      onboardingCompleted: true,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt cannot be modified
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow field must be rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Cross-user read/write must fail
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      fullName: "Hijacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner can create, update, and list learning_progress; invalid moduleId or cross-user rejected", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 3000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("learning_progress").doc("m1_p1").set({
      userId: ALICE_UID,
      moduleId: 1,
      optionId: "m1_p1",
      completed: true,
      completedAt: past,
      updatedAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("learning_progress").get()
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("learning_progress").doc("m9_p1").set({
      userId: ALICE_UID,
      moduleId: 9,
      optionId: "m9_p1",
      completed: true,
      completedAt: past,
      updatedAt: past,
    })
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("learning_progress").get()
  );
});

test("Owner can create and list immutable 14-question quiz_attempts; updates and invalid totals fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const past = new Date(Date.now() - 2000);
  const validAnswers = [1, 0, 1, 1, 1, 1, 1, 1, 0, 1, 1, 0, 1, 1];

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").doc("attempt_1").set({
      userId: ALICE_UID,
      fullName: "Siti Rahmawati",
      username: "siti_pakar",
      correctCount: 14,
      wrongCount: 0,
      scorePercent: 100,
      category: "Baik",
      answers: validAnswers,
      completedAtMillis: Date.now() - 2000,
      createdAt: past,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").get()
  );

  // Quiz attempts are immutable
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").doc("attempt_1").update({
      scorePercent: 50,
    })
  );

  // Wrong answer count or tampered sum fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").doc("attempt_2").set({
      userId: ALICE_UID,
      fullName: "Siti Rahmawati",
      username: "siti_pakar",
      correctCount: 10,
      wrongCount: 10,
      scorePercent: 71,
      category: "Cukup",
      answers: validAnswers,
      completedAtMillis: Date.now() - 2000,
      createdAt: past,
    })
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("quiz_attempts").get()
  );
});
