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
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function pastDate(offsetMs = 5000) {
  return new Date(Date.now() - offsetMs);
}

test("Unauthenticated user: denied all reads and writes", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("temperature_logs")
      .get()
  );
  await assertFails(
    unauthDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("temperature_logs")
      .doc("temp_1")
      .set({
        userId: ALICE_UID,
        logType: "REFRIGERATOR",
        itemOrUnitName: "Walk-in Cooler #1",
        temperatureF: 38.0,
        outOfRange: false,
        loggedByStaffName: "Marcus Vance",
        loggedByStaffId: "cook_marcus",
        mealOrShiftPeriod: "AM Inspection",
        createdAt: pastDate(),
        updatedAt: pastDate(),
      })
  );
});

test("User profile: owner CRUD succeeds, listing /users denied, cross-user PII denied", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Sarah Jenkins, CDM",
      email: "sarah@cresthealth.org",
      facilityName: "Iowa Crest Healthcare",
      activeRole: "MANAGER",
      createdAt: pastDate(10000),
      updatedAt: pastDate(10000),
    })
  );

  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      activeRole: "EMPLOYEE",
      updatedAt: pastDate(1000),
    })
  );

  // Blanket list on /users and cross-user profile read/write must fail
  await assertFails(aliceDb.collection("users").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({
      displayName: "Hijacked",
      updatedAt: pastDate(1000),
    })
  );
});

test("Temperature logs: valid create/update/list succeed; ghost field, @DocumentId id, future ts, and cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("temperature_logs")
      .doc("temp_1")
      .set({
        userId: ALICE_UID,
        logType: "REFRIGERATOR",
        itemOrUnitName: "Walk-in Cooler #1",
        temperatureF: 38.0,
        safeMinF: 32.0,
        safeMaxF: 40.0,
        outOfRange: false,
        loggedByStaffName: "Marcus Vance",
        loggedByStaffId: "cook_marcus",
        mealOrShiftPeriod: "AM Inspection",
        createdAt: created,
        updatedAt: created,
      })
  );

  // List own subcollection
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("temperature_logs")
      .get()
  );

  // Partial update
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("temperature_logs")
      .doc("temp_1")
      .update({
        temperatureF: 43.5,
        outOfRange: true,
        correctiveAction: "Relocated food to Cooler #2",
        updatedAt: pastDate(1000),
      })
  );

  // Reject ghost field / @DocumentId `id` key on create
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("temperature_logs")
      .doc("temp_ghost")
      .set({
        id: "temp_ghost",
        userId: ALICE_UID,
        logType: "REFRIGERATOR",
        itemOrUnitName: "Cooler #2",
        temperatureF: 37.0,
        outOfRange: false,
        loggedByStaffName: "Marcus Vance",
        loggedByStaffId: "cook_marcus",
        mealOrShiftPeriod: "AM Inspection",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("temperature_logs")
      .doc("temp_future")
      .set({
        userId: ALICE_UID,
        logType: "REFRIGERATOR",
        itemOrUnitName: "Cooler #2",
        temperatureF: 37.0,
        outOfRange: false,
        loggedByStaffName: "Marcus Vance",
        loggedByStaffId: "cook_marcus",
        mealOrShiftPeriod: "AM Inspection",
        createdAt: new Date(Date.now() + 60000),
        updatedAt: new Date(Date.now() + 60000),
      })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("temperature_logs")
      .doc("temp_1")
      .update({
        createdAt: pastDate(500),
        updatedAt: pastDate(500),
      })
  );

  // Reject cross-user read and write
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("temperature_logs")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("temperature_logs")
      .doc("temp_1")
      .delete()
  );
});

test("Sanitation & Dish Machine logs: valid create/update succeed and invalid bounds fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sanitation_logs")
      .doc("san_1")
      .set({
        userId: ALICE_UID,
        sanitizerType: "Quaternary Ammonium (Quat)",
        stationLocation: "3-Compartment Sink",
        ppmLevel: 300,
        targetMinPpm: 200,
        targetMaxPpm: 400,
        waterTempF: 75.0,
        compliant: true,
        loggedByStaffName: "Tyler Briggs",
        loggedByStaffId: "aide_tyler",
        shiftPeriod: "Morning Shift",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Invalid negative PPM rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("sanitation_logs")
      .doc("san_bad")
      .set({
        userId: ALICE_UID,
        sanitizerType: "Quat",
        stationLocation: "Sink",
        ppmLevel: -10,
        targetMinPpm: 200,
        targetMaxPpm: 400,
        waterTempF: 75.0,
        compliant: false,
        loggedByStaffName: "Tyler Briggs",
        loggedByStaffId: "aide_tyler",
        shiftPeriod: "Morning Shift",
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("dish_machine_logs")
      .doc("dish_1")
      .set({
        userId: ALICE_UID,
        machineType: "High-Temperature Sanitizing Machine",
        washTempF: 155.0,
        rinseTempF: 184.0,
        pressurePsi: 20,
        thermoLabelPassed: true,
        compliant: true,
        loggedByStaffName: "Tyler Briggs",
        loggedByStaffId: "aide_tyler",
        mealService: "Lunch Run",
        createdAt: created,
        updatedAt: created,
      })
  );
});

test("Cleaning tasks & Shift requests: action updates and terminal state lock enforced", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("cleaning_tasks")
      .doc("task_1")
      .set({
        userId: ALICE_UID,
        taskName: "Sanitize 3-Compartment Sink",
        area: "Dish Room",
        frequency: "DAILY",
        procedureSummary: "Wash, rinse, sanitize with 300 PPM Quat",
        chemicalUsed: "EPA Quat",
        completed: false,
        managerSignOff: false,
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("cleaning_tasks")
      .doc("task_1")
      .update({
        completed: true,
        completedByStaffName: "Tyler Briggs",
        managerSignOff: true,
        managerSignOffBy: "Sarah Jenkins",
        updatedAt: pastDate(1000),
      })
  );

  // Admin assigns cleaning task and updates frequency/details
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("cleaning_tasks")
      .doc("task_1")
      .update({
        assignedEmployeeId: "cook_marcus",
        frequency: "WEEKLY",
        taskName: "Deep Clean & Sanitize 3-Compartment Sink",
        updatedAt: pastDate(800),
      })
  );

  // Admin can delete a facility task
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("cleaning_tasks")
      .doc("task_1")
      .delete()
  );

  // Shift request terminal state lock
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("shift_requests")
      .doc("req_1")
      .set({
        userId: ALICE_UID,
        requestType: "TIME_OFF",
        staffId: "cook_marcus",
        staffName: "Marcus Vance",
        staffRoleTitle: "Lead Cook",
        targetDate: "Nov 28, 2026",
        shiftDetails: "Full Day PTO",
        reasonOrNotes: "Family event",
        status: "PENDING",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Transition PENDING -> APPROVED succeeds
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("shift_requests")
      .doc("req_1")
      .update({
        status: "APPROVED",
        managerNotes: "Approved",
        reviewedByManagerName: "Sarah Jenkins",
        updatedAt: pastDate(500),
      })
  );

  // Transition APPROVED -> DENIED must fail (terminal state lock)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("shift_requests")
      .doc("req_1")
      .update({
        status: "DENIED",
        managerNotes: "Changed mind",
        reviewedByManagerName: "Sarah Jenkins",
        updatedAt: pastDate(100),
      })
  );
});

test("Chat messages & Team kudos: create, immutable chat, reaction increments, and oversized payload rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("chat_messages")
      .doc("msg_1")
      .set({
        userId: ALICE_UID,
        channel: "General Kitchen",
        senderId: "mgr_sarah",
        senderName: "Sarah Jenkins",
        senderRole: "Dietary Manager",
        messageText: "Cooler #1 verified at 38F!",
        urgentAlert: false,
        createdAt: created,
        updatedAt: created,
      })
  );

  // Chat messages are immutable (update denied)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("chat_messages")
      .doc("msg_1")
      .update({
        messageText: "Edited",
        updatedAt: pastDate(1000),
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("team_kudos")
      .doc("kudo_1")
      .set({
        userId: ALICE_UID,
        senderId: "mgr_sarah",
        senderName: "Sarah Jenkins",
        senderRole: "Dietary Manager",
        recipientName: "Marcus Vance",
        badgeType: "CULINARY_MASTER",
        messageText: "Awesome dinner tray line execution!",
        reactionHearts: 1,
        reactionClaps: 0,
        reactionFires: 0,
        reactionStars: 0,
        pinnedByManager: true,
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("team_kudos")
      .doc("kudo_1")
      .update({
        reactionHearts: 2,
        updatedAt: pastDate(500),
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("team_kudos")
      .doc("kudo_1")
      .delete()
  );

  // Oversized message rejected (> 600 chars)
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("team_kudos")
      .doc("kudo_big")
      .set({
        userId: ALICE_UID,
        senderId: "mgr_sarah",
        senderName: "Dietary Manager",
        senderRole: "Dietary Manager",
        recipientName: "Employee 1",
        badgeType: "CULINARY_MASTER",
        messageText: "A".repeat(605),
        reactionHearts: 0,
        reactionClaps: 0,
        reactionFires: 0,
        reactionStars: 0,
        pinnedByManager: false,
        createdAt: created,
        updatedAt: created,
      })
  );
});

test("Staff roster & Work schedules: owner create/edit name/schedule succeed; invalid PIN and cross-user fail", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate(10000);

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("staff_roster")
      .doc("cook_marcus")
      .set({
        userId: ALICE_UID,
        staffId: "cook_marcus",
        name: "Employee 1",
        role: "EMPLOYEE",
        title: "Lead Production Cook",
        pin: "2233",
        avatarId: "avatar_cook",
        facilityName: "[enter facility name here]",
        phone: "515-555-4309",
        email: "employee1@facilityhealth.org",
        address: "100 Main St, Suite 2",
        credentials: "CFPP",
        education: "Culinary Arts A.S.",
        hireDate: "2022-08-10",
        certifications: "ServSafe Food Handler",
        shiftPreference: "5:30 AM - 2:00 PM",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Manager or user updates personal settings and facility name
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("staff_roster")
      .doc("cook_marcus")
      .update({
        name: "Employee 1 (Alex M.)",
        address: "200 Oak Ave",
        credentials: "CDM, CFPP",
        education: "B.S. Nutrition",
        certifications: "ServSafe Manager",
        updatedAt: pastDate(500),
      })
  );

  // Too short PIN rejected
  await assertFails(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("staff_roster")
      .doc("cook_bad")
      .set({
        userId: ALICE_UID,
        staffId: "cook_bad",
        name: "Employee 4",
        role: "EMPLOYEE",
        title: "Aide",
        pin: "12",
        avatarId: "avatar_aide",
        facilityName: "Prairie Meadows Care Center",
        createdAt: created,
        updatedAt: created,
      })
  );

  // Work schedule create and edit
  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("work_schedules")
      .doc("cook_marcus")
      .set({
        userId: ALICE_UID,
        employeeId: "cook_marcus",
        shiftsJson: '[{"day":"Monday","date":"Nov 10","time":"5:30 AM - 2:00 PM","area":"Cook Line","off":false}]',
        createdAt: created,
        updatedAt: created,
      })
  );

  await assertSucceeds(
    aliceDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("work_schedules")
      .doc("cook_marcus")
      .update({
        shiftsJson: '[{"day":"Monday","date":"Nov 10","time":"6:00 AM - 2:30 PM","area":"Batch Prep","off":false}]',
        updatedAt: pastDate(500),
      })
  );

  // Cross-user read/write denied
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("staff_roster")
      .get()
  );
  await assertFails(
    bobDb
      .collection("users")
      .doc(ALICE_UID)
      .collection("work_schedules")
      .doc("cook_marcus")
      .update({
        shiftsJson: "[]",
        updatedAt: pastDate(100),
      })
  );
});
