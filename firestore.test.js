const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_user_01";
const BOB_UID = "bob_user_02";

const [emulatorHost, emulatorPortStr] = (
  process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085"
).split(":");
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

test("Unauthenticated user cannot read or write profiles or vault records", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 1000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Intruder",
      homeDistrict: "Pathanamthitta, Kerala",
      accountRole: "CITIZEN",
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("vault").get()
  );
});

test("Authenticated owner can create and partially update UserProfile; rejects ghost fields & future timestamps", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Arjit Anil",
      email: "arjit@example.com",
      homeDistrict: "Pathanamthitta, Kerala",
      accountRole: "CITIZEN",
      academicTrack: "B.Tech CSE",
      abhaId: "91-4523-8812-3401",
      monthlyBudgetInr: 15000,
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      monthlyBudgetInr: 18500,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject ghost field injection
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject immutable createdAt modification
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 200),
      updatedAt: new Date(Date.now() - 200),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      fullName: "Future User",
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Authenticated owner can create, list, update, and delete isolated VaultRecords", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("vault")
      .doc("exp_001")
      .set({
        userId: ALICE_UID,
        recordType: "expense",
        title: "OP Consultation - MGM Muthoot Hospital",
        subtitle: "Cardiology OPD · UPI 7012692128@fam",
        status: "PAID",
        category: "Healthcare",
        district: "Pathanamthitta",
        amountInr: 500,
        metadata: { hospital: "MGM Muthoot Hospitals", abhaLinked: "true" },
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("vault").get()
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("vault")
      .doc("exp_001")
      .update({
        status: "VERIFIED",
        updatedAt: new Date(Date.now() - 1000),
      })
  );

  // Reject forbidden @DocumentId `id` field in payload
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("vault")
      .doc("exp_002")
      .set({
        id: "exp_002",
        userId: ALICE_UID,
        recordType: "expense",
        title: "Invalid with id key",
        status: "PAID",
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("vault")
      .doc("exp_001")
      .delete()
  );
});

test("Cross-user isolation blocks Bob from reading or modifying Alice's profile or vault", async () => {
  const created = new Date(Date.now() - 5000);
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const adminDb = ctx.firestore();
    await adminDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      fullName: "Alice Citizen",
      homeDistrict: "Pathanamthitta, Kerala",
      accountRole: "CITIZEN",
      createdAt: created,
      updatedAt: created,
    });
    await adminDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("vault")
      .doc("hosp_101")
      .set({
        userId: ALICE_UID,
        recordType: "hospital_appointment",
        title: "General Hospital Pathanamthitta OP",
        status: "CONFIRMED",
        createdAt: created,
        updatedAt: created,
      });
  });

  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("vault").get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("vault")
      .doc("hosp_101")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("vault")
      .doc("hosp_101")
      .update({ status: "CANCELLED", updatedAt: new Date(Date.now() - 500) })
  );
});
