const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_student_1";
const BOB_UID = "bob_student_2";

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

test("Unauthenticated users cannot read or write profiles, misconceptions, or lab sessions", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const now = new Date(Date.now() - 2000);

  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      kvkkConsent: true,
      completedQuestionIds: [],
      duelBestScore: 0,
      duelCount: 0,
      bookmarkedTopicIds: [],
      createdAt: now,
      updatedAt: now,
    })
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("misconceptions").get()
  );
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("labSessions").get()
  );
});

test("Owner can create, read, and partially update their own UserProfile; cross-user & ghost fields fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      kvkkConsent: true,
      completedQuestionIds: ["turev_1"],
      duelBestScore: 300,
      duelCount: 1,
      bookmarkedTopicIds: ["lib_turev_1"],
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(aliceDb.collection("users").get());

  // Partial update allowed fields
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      kvkkConsent: false,
      duelBestScore: 450,
      duelCount: 2,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Immutable createdAt mutation fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Shadow/ghost field injection fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      duelBestScore: 500,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Owner can create, list, update, and delete MisconceptionGaps matching Kotlin payloads", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Valid create without optional aiRepairSummary and without @DocumentId 'id'
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("misconceptions").doc("gap_1").set({
      userId: ALICE_UID,
      questionId: "turev_1",
      topic: "Türev ve Mutlak Maksimum/Minimum",
      misconceptionName: "Uç Nokta Körlüğü",
      rootHint: "Kapalı aralıkta mutlak ekstremum yalnızca f'(x)=0 noktalarında değil, sınır noktalarında da aranmalıdır.",
      learningOutcome: "Kapalı aralıkta kritik noktalar ile uç noktaları karşılaştırarak mutlak ekstremum belirler.",
      status: "active",
      source: "akis",
      createdAt: created,
      updatedAt: created,
    })
  );

  // List subcollection succeeds for owner, fails for Bob
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("misconceptions").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("misconceptions").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("misconceptions").doc("gap_1").get()
  );

  // Partial update status + aiRepairSummary succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("misconceptions").doc("gap_1").update({
      status: "repaired",
      aiRepairSummary: "Sınır değerleri olan f(-2) ve f(4) değerlerini her zaman tabloya ekle.",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Invalid status enum fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("misconceptions").doc("gap_1").update({
      status: "unknown_status",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Including @DocumentId 'id' field fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("misconceptions").doc("gap_2").set({
      id: "gap_2",
      userId: ALICE_UID,
      questionId: "newton_1",
      topic: "Newton'un Hareket Yasaları",
      misconceptionName: "Hareket İçin Kuvvet Gerekir Yanılgısı",
      rootHint: "Sabit hızla hareket eden cisimde ivme sıfırdır, dolayısıyla net kuvvet sıfırdır.",
      learningOutcome: "Eylemsizlik yasasını sabit hızlı hareket durumlarına uygular.",
      status: "active",
      source: "akis",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Delete succeeds for owner, fails for Bob
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("misconceptions").doc("gap_1").delete()
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("misconceptions").doc("gap_1").delete()
  );
});

test("Owner can create and list LabSessions; updates are immutable; cross-user blocked", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("labSessions").doc("lab_1").set({
      userId: ALICE_UID,
      mode: "otopsi",
      topic: "Newton'un Hareket Yasaları",
      misconceptionName: "Etki-Tepki Çifti Karışıklığı",
      summary: "Aynı cisme etki eden denge kuvvetleri etki-tepki çifti değildir.",
      createdAt: created,
      updatedAt: created,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("labSessions").get()
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("labSessions").get()
  );

  // Updates forbidden on immutable lab session log
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("labSessions").doc("lab_1").update({
      summary: "Tampered",
      updatedAt: new Date(Date.now() - 500),
    })
  );
});
