const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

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

test("Unauthenticated user: cannot read Alice's warrants", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("warrants").get());
});

test("Authenticated user: cannot read another user's warrants", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("warrants").get());
});

test("Authenticated user: can create valid warrant in own collection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("warrants").doc("warrant_1").set({
      userId: ALICE_UID,
      title: "10% Tax Empirical Shock",
      affectName: "Solidarity",
      empiricalAnchor: "Public revenues funded hospital networks, reducing emergency wait times.",
      philosophicalWarrant: "Felt civic security is earned through tangible reduction in systemic vulnerability.",
      isActive: true,
      createdAt: new Date(),
    })
  );
});

test("Authenticated user: cannot spoof userId in warrant", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("warrants").doc("warrant_bad").set({
      userId: BOB_UID,
      title: "Spoofed Warrant",
      affectName: "Tension",
      empiricalAnchor: "Some data",
      philosophicalWarrant: "Some warrant",
      isActive: true,
      createdAt: new Date(),
    })
  );
});

test("Authenticated user: cannot mutate immutable createdAt", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const originalDate = new Date();
  await testEnv.withSecurityRulesDisabled(async (context) => {
    await context.firestore().collection("users").doc(ALICE_UID).collection("warrants").doc("warrant_1").set({
      userId: ALICE_UID,
      title: "10% Tax Shock",
      affectName: "Solidarity",
      empiricalAnchor: "Revenues funded public goods.",
      philosophicalWarrant: "Warrant text.",
      isActive: true,
      createdAt: originalDate,
    });
  });

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("warrants").doc("warrant_1").update({
      createdAt: new Date(Date.now() + 5000),
      title: "Mutated Title"
    })
  );
});

test("Authenticated user: can create valid game run log", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("game_runs").doc("run_1").set({
      userId: ALICE_UID,
      taxRatePercent: 10,
      finalTreasury: 4500,
      civicTrust: 88,
      infrastructureHealth: 92,
      outcome: "Flourishing Consortium",
      ticksSurvived: 50,
      createdAt: new Date(),
    })
  );
});

test("Unauthenticated user: cannot read convention dispatches", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(
    unauthDb.collection("convention_dispatches").where("visibility", "==", "convention").get()
  );
});

test("Authenticated delegate: can post and query convention dispatches", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  await assertSucceeds(
    aliceDb.collection("convention_dispatches").doc("disp_1").set({
      authorUid: ALICE_UID,
      authorName: "Delegate Alice",
      sector: "10% Fiscal Pact",
      title: "Orbital Dividend Charter",
      body: "Proposing a 10% baseline contribution across all Earth-sent sectors.",
      visibility: "convention",
      createdAt: new Date(),
    })
  );

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertSucceeds(
    bobDb.collection("convention_dispatches").where("visibility", "==", "convention").get()
  );
  // Bob cannot delete Alice's dispatch
  await assertFails(
    bobDb.collection("convention_dispatches").doc("disp_1").delete()
  );
});

test("Authenticated delegate: fails unfiltered query on convention_dispatches", async () => {
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("convention_dispatches").get());
});
