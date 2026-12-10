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

test("Unauthenticated user cannot read or write DabaaGo data", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("orders").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Unauth",
      language: "AR",
      defaultZoneId: "dabaa_center",
      preferredRole: "CUSTOMER",
      createdAt: new Date(Date.now() - 1000),
      updatedAt: new Date(Date.now() - 1000),
    })
  );
});

test("Owner can create and update user profile; cross-user access denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Ismail",
      language: "AR",
      defaultZoneId: "dabaa_center",
      preferredRole: "CUSTOMER",
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      language: "RU",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject cross-user read and shadow field injection
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Merchant, MenuItem, Order, and Terminal State Locking work as designed", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 10000);

  // Create merchant
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("merchants").doc("m_alsham").set({
      userId: ALICE_UID,
      nameAr: "مشويات الشام",
      nameEn: "Al Sham Grill",
      nameRu: "Гриль Аль-Шам",
      category: "RESTAURANT",
      ownershipType: "INDEPENDENT",
      zoneId: "dabaa_center",
      prepMinutes: 25,
      commissionRate: 0.1,
      openForOrders: true,
      multilingualMenu: true,
      rating: 4.7,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Create order referencing existing merchant
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").set({
      userId: ALICE_UID,
      merchantId: "m_alsham",
      merchantName: "Al Sham Grill",
      zoneId: "dabaa_center",
      zoneName: "El Dabaa Center",
      handoffMode: "DOORSTEP",
      paymentMethod: "CASH",
      status: "PENDING",
      itemsSummary: "1x Chicken Grill",
      itemCount: 1,
      subtotalEgp: 220,
      deliveryFeeEgp: 25,
      serviceFeeEgp: 5,
      commissionEgp: 22,
      driverPayoutEgp: 25,
      totalCustomerEgp: 250,
      customerNotes: "Call on arrival",
      batchRunId: "",
      ratingStars: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Reject future timestamp & orphaned merchant
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_bad").set({
      userId: ALICE_UID,
      merchantId: "missing_merchant",
      merchantName: "Missing",
      zoneId: "dabaa_center",
      zoneName: "El Dabaa Center",
      handoffMode: "DOORSTEP",
      paymentMethod: "CASH",
      status: "PENDING",
      itemsSummary: "1x Item",
      itemCount: 1,
      subtotalEgp: 100,
      deliveryFeeEgp: 25,
      serviceFeeEgp: 5,
      commissionEgp: 10,
      driverPayoutEgp: 25,
      totalCustomerEgp: 130,
      customerNotes: "",
      batchRunId: "",
      ratingStars: 0,
      createdAt: new Date(Date.now() + 60000),
      updatedAt: new Date(Date.now() + 60000),
    })
  );

  // Advance order to DELIVERED then lock status changes while allowing ratingStars
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").update({
      status: "DELIVERED",
      updatedAt: new Date(Date.now() - 2000),
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").update({
      status: "PENDING",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("orders").doc("ord_1").update({
      ratingStars: 5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Cross-user list denied
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("orders").get());
});

test("Store & Product Reviews enforce validation, merchant/item existence, and ownership", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const now = new Date(Date.now() - 10000);

  // Seed merchant & menu item
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("merchants").doc("m_fathalla").set({
      userId: ALICE_UID,
      nameAr: "فتح الله ماركت",
      nameEn: "Fathalla Market",
      nameRu: "Fathalla Маркет",
      category: "FATHALLA_BATCH",
      ownershipType: "INDEPENDENT",
      zoneId: "sidi_abdel_rahman",
      prepMinutes: 90,
      commissionRate: 0.05,
      openForOrders: true,
      multilingualMenu: true,
      rating: 4.9,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("menuItems").doc("i_water").set({
      userId: ALICE_UID,
      merchantId: "m_fathalla",
      nameAr: "كرتونة مياه",
      nameEn: "Water Case",
      nameRu: "Упаковка воды",
      priceEgp: 115,
      unitLabel: "case",
      available: true,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid STORE review succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reviews").doc("rev_store_1").set({
      userId: ALICE_UID,
      merchantId: "m_fathalla",
      menuItemId: "",
      targetType: "STORE",
      targetName: "Fathalla Market",
      authorName: "Ismail",
      ratingStars: 5,
      comment: "رحلة سيدي عبد الرحمن ممتازة والتسليم في الميعاد.",
      helpfulCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Valid PRODUCT review succeeds
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reviews").doc("rev_prod_1").set({
      userId: ALICE_UID,
      merchantId: "m_fathalla",
      menuItemId: "i_water",
      targetType: "PRODUCT",
      targetName: "Water Case",
      authorName: "Ismail",
      ratingStars: 4,
      comment: "سعر ممتاز وتغليف محكم.",
      helpfulCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  // Helpful increment & merchant rating update succeed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reviews").doc("rev_prod_1").update({
      helpfulCount: 1,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("merchants").doc("m_fathalla").update({
      rating: 4.5,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject invalid stars (6), empty comment, missing product, and cross-user read
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("reviews").doc("rev_bad_stars").set({
      userId: ALICE_UID,
      merchantId: "m_fathalla",
      menuItemId: "",
      targetType: "STORE",
      targetName: "Fathalla Market",
      authorName: "Ismail",
      ratingStars: 6,
      comment: "Too high",
      helpfulCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("reviews").doc("rev_missing_item").set({
      userId: ALICE_UID,
      merchantId: "m_fathalla",
      menuItemId: "nonexistent_item",
      targetType: "PRODUCT",
      targetName: "Ghost Product",
      authorName: "Ismail",
      ratingStars: 5,
      comment: "Missing item",
      helpfulCount: 0,
      createdAt: now,
      updatedAt: now,
    })
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("reviews").get());

  // Owner can delete own review
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("reviews").doc("rev_prod_1").delete()
  );
});
