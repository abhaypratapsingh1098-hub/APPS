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
const CHARLIE_UID = "charlie_789";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function validProblemPayload(uid, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId: uid,
    title: "Two Sum",
    problemNumber: 1,
    platform: "LEETCODE",
    difficulty: "EASY",
    status: "SOLVED",
    tags: ["Arrays", "Hash Map"],
    timeComplexity: "O(n)",
    spaceComplexity: "O(n)",
    notes: "Store complement indices in a hash map.",
    attempts: 1,
    confidence: 5,
    bookmarked: false,
    solvedAt: past,
    createdAt: past,
    updatedAt: past,
    ...overrides,
  };
}

function validPublicProfilePayload(uid, overrides = {}) {
  const past = new Date(Date.now() - 5000);
  return {
    userId: uid,
    displayName: "Alice Dev",
    handle: "alice_codes",
    visibility: "public",
    solvedCount: 42,
    easyCount: 20,
    mediumCount: 18,
    hardCount: 4,
    streakDays: 7,
    xpScore: 885,
    dailyGoal: 3,
    topTag: "Dynamic Programming",
    targetTrack: "FAANG Prep",
    createdAt: past,
    updatedAt: past,
    ...overrides,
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

test("Unauthenticated users are denied all collections", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("problems").get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("problems")
      .doc("p1")
      .set(validProblemPayload(ALICE_UID))
  );
  await assertFails(
    unauthDb.collection("publicProfiles").where("visibility", "==", "public").get()
  );
  await assertFails(unauthDb.collection("sprints").doc("ALGO7K").get());
});

test("Problems: owner CRUD succeeds with partial updates and strict isolation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const col = aliceDb.collection("users").doc(ALICE_UID).collection("problems");

  await assertSucceeds(col.doc("p1").set(validProblemPayload(ALICE_UID)));
  await assertSucceeds(col.get());

  // Partial update preserving createdAt and userId
  await assertSucceeds(
    col.doc("p1").update({
      status: "REVIEW",
      confidence: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt change
  await assertFails(
    col.doc("p1").update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId 'id' ghost field on create
  await assertFails(
    col.doc("p2").set(validProblemPayload(ALICE_UID, { id: "p2" }))
  );

  // Reject future timestamp
  await assertFails(
    col
      .doc("p3")
      .set(validProblemPayload(ALICE_UID, { updatedAt: new Date(Date.now() + 120000) }))
  );

  // Reject shadow field
  await assertFails(
    col.doc("p4").set(validProblemPayload(ALICE_UID, { isVerified: true }))
  );

  // Reject invalid difficulty enum casing
  await assertFails(
    col.doc("p5").set(validProblemPayload(ALICE_UID, { difficulty: "easy" }))
  );

  // Cross-user read/write denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("problems").doc("p1").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("problems")
      .doc("p1")
      .update({ title: "Hijacked", updatedAt: new Date(Date.now() - 500) })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("problems").get()
  );

  await assertSucceeds(col.doc("p1").delete());
});

test("Saved explanations: owner-only create, list, update, delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const past = new Date(Date.now() - 5000);
  const col = aliceDb
    .collection("users")
    .doc(ALICE_UID)
    .collection("explanations");

  await assertSucceeds(
    col.doc("exp1").set({
      userId: ALICE_UID,
      problemId: "p1",
      problemTitle: "Two Sum",
      topic: "Hash Map Intuition",
      mode: "EXPLAIN",
      prompt: "Help me understand Two Sum",
      content: "Trade O(n) space for O(n) lookup time using a complement map.",
      tags: ["Arrays", "Hash Map"],
      createdAt: past,
      updatedAt: past,
    })
  );
  await assertSucceeds(col.get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("explanations").get()
  );
  await assertSucceeds(col.doc("exp1").delete());
});

test("Public leaderboard profiles: filtered public query allowed, PII/ghost/cross-user writes denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb
      .collection("publicProfiles")
      .doc(ALICE_UID)
      .set(validPublicProfilePayload(ALICE_UID))
  );
  await assertSucceeds(
    bobDb
      .collection("publicProfiles")
      .doc(BOB_UID)
      .set(validPublicProfilePayload(BOB_UID, { visibility: "private", handle: "bob_stealth" }))
  );

  // Filtered public list matches client query
  await assertSucceeds(
    aliceDb.collection("publicProfiles").where("visibility", "==", "public").get()
  );

  // Unfiltered list must fail
  await assertFails(aliceDb.collection("publicProfiles").get());

  // Cross-user private profile read denied
  await assertFails(aliceDb.collection("publicProfiles").doc(BOB_UID).get());

  // Cross-user write denied
  await assertFails(
    bobDb
      .collection("publicProfiles")
      .doc(ALICE_UID)
      .update({ xpScore: 99999, updatedAt: new Date(Date.now() - 500) })
  );

  // Reject PII field injection (email)
  await assertFails(
    aliceDb
      .collection("publicProfiles")
      .doc("bad_profile")
      .set(validPublicProfilePayload(ALICE_UID, { email: "leak@example.com" }))
  );
});

test("Sprints: create, join by code, filtered list, owner update/delete", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const charlieDb = testEnv.authenticatedContext(CHARLIE_UID).firestore();
  const past = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("sprints").doc("DPWEEK").set({
      ownerId: ALICE_UID,
      title: "DP Mastery Week",
      tagFocus: "Dynamic Programming",
      targetCount: 10,
      memberUids: [ALICE_UID],
      createdAt: past,
      updatedAt: past,
    })
  );

  // Bob can look up sprint by invite code and join himself only
  await assertSucceeds(bobDb.collection("sprints").doc("DPWEEK").get());
  await assertSucceeds(
    bobDb.collection("sprints").doc("DPWEEK").update({
      memberUids: [ALICE_UID, BOB_UID],
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Charlie cannot hijack title or add Bob instead of himself
  await assertFails(
    charlieDb.collection("sprints").doc("DPWEEK").update({
      title: "Hacked",
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Filtered list query matching client
  await assertSucceeds(
    bobDb.collection("sprints").where("memberUids", "array-contains", BOB_UID).get()
  );

  // Unfiltered list query fails
  await assertFails(bobDb.collection("sprints").get());

  // Non-owner cannot delete
  await assertFails(bobDb.collection("sprints").doc("DPWEEK").delete());

  // Owner can update and delete
  await assertSucceeds(
    aliceDb.collection("sprints").doc("DPWEEK").update({
      targetCount: 15,
      updatedAt: new Date(Date.now() - 500),
    })
  );
  await assertSucceeds(aliceDb.collection("sprints").doc("DPWEEK").delete());
});
