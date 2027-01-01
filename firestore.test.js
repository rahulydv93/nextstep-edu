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
const ADMIN_UID = "admin_rahul";
const ADMIN_EMAIL = "rahulmotla5005@gmail.com";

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
  if (testEnv) await testEnv.cleanup();
});

beforeEach(async () => {
  if (testEnv) await testEnv.clearFirestore();
});

test("Unauthenticated users cannot read or write profiles, bookmarks, or enquiries", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("savedItems").get());
  await assertFails(
    unauthDb.collection("enquiries").doc("enq_1").set({
      userId: ALICE_UID,
      enquiryType: "Student",
      fullName: "Alice",
      email: "alice@example.com",
      createdAt: now,
    })
  );
});

test("Owner can create/update profile and cannot spoof role or mutate createdAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Student",
      email: "alice@example.com",
      currentClass: "Class 10",
      targetStream: "Science (PCM)",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Valid partial update preserving createdAt
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      targetStream: "Commerce + Maths",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field / role escalation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      role: "ADMIN",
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

  // Cross-user read rejected
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
});

test("Saved items & stream results enforce strict owner isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedItems").doc("COLLEGE_1").set({
      itemType: "COLLEGE",
      itemId: 1,
      savedAt: now,
    })
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("savedItems").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("savedItems").get());

  // Stream selector result
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("streamResults").doc("res_1").set({
      recommendedStream: "Science (PCM)",
      fitScore: 86,
      summary: "Strong fit for analytical engineering and tech careers.",
      createdAt: now,
    })
  );
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("streamResults").get());

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("savedItems").doc("COLLEGE_2").set({
      itemType: "COLLEGE",
      itemId: 2,
      savedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Enquiries: owner filtered query succeeds; spoofed admin denied; verified admin reads all", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const spoofAdminDb = testEnv
    .authenticatedContext(BOB_UID, { email: ADMIN_EMAIL, email_verified: false })
    .firestore();
  const realAdminDb = testEnv
    .authenticatedContext(ADMIN_UID, { email: ADMIN_EMAIL, email_verified: true })
    .firestore();
  const now = new Date(Date.now() - 1000);

  await assertSucceeds(
    aliceDb.collection("enquiries").doc("enq_alice").set({
      userId: ALICE_UID,
      enquiryType: "Student",
      fullName: "Alice",
      email: "alice@example.com",
      phone: "",
      currentClassOrStream: "Class 10",
      targetGoal: "Science Stream",
      message: "Need advice on PCM vs PCB.",
      createdAt: now,
    })
  );

  await assertSucceeds(aliceDb.collection("enquiries").where("userId", "==", ALICE_UID).get());
  await assertFails(aliceDb.collection("enquiries").get());
  await assertFails(spoofAdminDb.collection("enquiries").get());
  await assertSucceeds(realAdminDb.collection("enquiries").get());
});
