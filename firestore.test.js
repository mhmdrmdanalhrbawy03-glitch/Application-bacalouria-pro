const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const OWNER_UID = "owner_001";
const OWNER_EMAIL = "mhmdrmdanalhrbawy03@gmail.com";
const ADMIN_UID = "admin_002";
const ADMIN_EMAIL = "moderator@example.com";
const STUDENT_UID = "student_003";
const STUDENT_EMAIL = "student@example.com";
const OTHER_UID = "student_004";
const OTHER_EMAIL = "other@example.com";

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

const pastDate = () => new Date(Date.now() - 5000);

function ownerCtx() {
  return testEnv.authenticatedContext(OWNER_UID, {
    email: OWNER_EMAIL,
    email_verified: true,
  });
}

function unverifiedOwnerCtx() {
  return testEnv.authenticatedContext("spoof_owner", {
    email: OWNER_EMAIL,
    email_verified: false,
  });
}

function userCtx(uid, email) {
  return testEnv.authenticatedContext(uid, {
    email,
    email_verified: true,
  });
}

async function seedUsers(roleForAdmin = "admin", adminDisabled = false) {
  const ts = pastDate();
  await testEnv.withSecurityRulesDisabled(async (ctx) => {
    const db = ctx.firestore();
    await db.collection("users").doc(OWNER_UID).set({
      uid: OWNER_UID,
      email: OWNER_EMAIL,
      displayName: "محمد رمضان",
      photoUrl: "",
      role: "owner",
      disabled: false,
      lastSeenAt: ts,
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("users").doc(ADMIN_UID).set({
      uid: ADMIN_UID,
      email: ADMIN_EMAIL,
      displayName: "مشرف الأكاديمية",
      photoUrl: "",
      role: roleForAdmin,
      disabled: adminDisabled,
      lastSeenAt: ts,
      createdAt: ts,
      updatedAt: ts,
    });
    await db.collection("users").doc(STUDENT_UID).set({
      uid: STUDENT_UID,
      email: STUDENT_EMAIL,
      displayName: "طالب مجتهد",
      photoUrl: "",
      role: "student",
      disabled: false,
      lastSeenAt: ts,
      createdAt: ts,
      updatedAt: ts,
    });
  });
}

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("academy").doc("main").get());
  await assertFails(db.collection("academy").doc("main").collection("courses").get());
  await assertFails(db.collection("academy").doc("main").collection("accessCodes").doc("VIP-2026-PASS").get());
  await assertFails(db.collection("users").get());
  await assertFails(db.collection("users").doc(STUDENT_UID).get());
});

test("User self-registration and anti-privilege-escalation checks", async () => {
  const ts = pastDate();
  const ownerDb = ownerCtx().firestore();
  const studentDb = userCtx(STUDENT_UID, STUDENT_EMAIL).firestore();
  const spoofDb = unverifiedOwnerCtx().firestore();

  // Verified owner can register as owner
  await assertSucceeds(
    ownerDb.collection("users").doc(OWNER_UID).set({
      uid: OWNER_UID,
      email: OWNER_EMAIL,
      displayName: "المالك",
      photoUrl: "",
      role: "owner",
      disabled: false,
      lastSeenAt: ts,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Unverified owner email CANNOT claim owner role
  await assertFails(
    spoofDb.collection("users").doc("spoof_owner").set({
      uid: "spoof_owner",
      email: OWNER_EMAIL,
      displayName: "Spoof",
      photoUrl: "",
      role: "owner",
      disabled: false,
      lastSeenAt: ts,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Regular student can ONLY register as student
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).set({
      uid: STUDENT_UID,
      email: STUDENT_EMAIL,
      displayName: "Hacker",
      photoUrl: "",
      role: "admin",
      disabled: false,
      lastSeenAt: ts,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).set({
      uid: STUDENT_UID,
      email: STUDENT_EMAIL,
      displayName: "طالب",
      photoUrl: "",
      role: "student",
      disabled: false,
      lastSeenAt: ts,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student CANNOT self-promote to admin
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).update({
      role: "admin",
      updatedAt: pastDate(),
    })
  );

  // Student CAN refresh own displayName / lastSeenAt
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).update({
      displayName: "طالب جديد",
      lastSeenAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Student CANNOT list users or read another user
  await assertFails(studentDb.collection("users").get());
  await assertFails(studentDb.collection("users").doc(OWNER_UID).get());

  // Owner CAN list users and promote/demote student
  await assertSucceeds(ownerDb.collection("users").get());
  await assertSucceeds(
    ownerDb.collection("users").doc(STUDENT_UID).update({
      role: "admin",
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(
    ownerDb.collection("users").doc(STUDENT_UID).update({
      role: "student",
      updatedAt: pastDate(),
    })
  );

  // Owner CANNOT be demoted
  await assertFails(
    ownerDb.collection("users").doc(OWNER_UID).update({
      role: "student",
      updatedAt: pastDate(),
    })
  );
});

test("RBAC on shared academy content: owner & active admin write, student & disabled admin read-only", async () => {
  await seedUsers("admin", false);
  const ts = pastDate();
  const ownerDb = ownerCtx().firestore();
  const adminDb = userCtx(ADMIN_UID, ADMIN_EMAIL).firestore();
  const studentDb = userCtx(STUDENT_UID, STUDENT_EMAIL).firestore();
  const root = (db) => db.collection("academy").doc("main");

  // Owner creates academy profile & app update config
  await assertSucceeds(
    root(ownerDb).set({
      userId: OWNER_UID,
      name: "منار أكاديمي",
      tagline: "نور المعرفة",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    root(ownerDb).collection("appUpdates").doc("config").set({
      userId: OWNER_UID,
      latestVersionCode: 2,
      minRequiredVersionCode: 2,
      latestVersionName: "2.0",
      githubRepo: "manar/academy",
      autoCheckGitHub: true,
      mandatory: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Admin can manage courses/teachers/videos/materials/exams
  await assertSucceeds(
    root(adminDb).collection("courses").doc("c1").set({
      userId: ADMIN_UID,
      title: "الرياضيات الحديثة",
      subject: "الرياضيات",
      paid: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    root(adminDb).collection("courses").doc("c1").update({
      title: "الرياضيات المتقدمة",
      updatedAt: pastDate(),
    })
  );

  // Admin CANNOT modify mandatory app updates or list users
  await assertFails(
    root(adminDb).collection("appUpdates").doc("config").update({
      mandatory: false,
      updatedAt: pastDate(),
    })
  );
  await assertFails(adminDb.collection("users").get());

  // Student CAN read academy content, CANNOT write/delete
  await assertSucceeds(root(studentDb).get());
  await assertSucceeds(root(studentDb).collection("courses").get());
  await assertSucceeds(root(studentDb).collection("appUpdates").doc("config").get());
  await assertFails(
    root(studentDb).collection("courses").doc("c2").set({
      userId: STUDENT_UID,
      title: "Fake",
      subject: "Fake",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(root(studentDb).collection("courses").doc("c1").delete());

  // Owner disables admin -> admin loses write access immediately
  await assertSucceeds(
    ownerDb.collection("users").doc(ADMIN_UID).update({
      disabled: true,
      updatedAt: pastDate(),
    })
  );
  await assertFails(
    root(adminDb).collection("courses").doc("c1").update({
      title: "Should Fail",
      updatedAt: pastDate(),
    })
  );
});

test("Access codes: exact-ID student redemption without list leakage, immutable enrollments", async () => {
  await seedUsers("admin", false);
  const ts = pastDate();
  const ownerDb = ownerCtx().firestore();
  const studentDb = userCtx(STUDENT_UID, STUDENT_EMAIL).firestore();
  const otherDb = userCtx(OTHER_UID, OTHER_EMAIL).firestore();
  const codesRef = (db) => db.collection("academy").doc("main").collection("accessCodes");

  // Owner creates code keyed by exact normalized code string
  await assertSucceeds(
    codesRef(ownerDb).doc("VIP-2026-PASS").set({
      userId: OWNER_UID,
      code: "VIP-2026-PASS",
      courseId: "",
      courseTitle: "جميع الكورسات",
      maxUses: 2,
      usedCount: 0,
      active: true,
      note: "تجريبي",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student CANNOT list all codes
  await assertFails(codesRef(studentDb).get());

  // Student CAN get exact code doc
  await assertSucceeds(codesRef(studentDb).doc("VIP-2026-PASS").get());

  // Student CANNOT deactivate code or jump usedCount by +2
  await assertFails(
    codesRef(studentDb).doc("VIP-2026-PASS").update({
      active: false,
      updatedAt: pastDate(),
    })
  );
  await assertFails(
    codesRef(studentDb).doc("VIP-2026-PASS").update({
      usedCount: 2,
      updatedAt: pastDate(),
    })
  );

  // Student CAN atomically increment usedCount by exactly +1 and create own enrollment
  await assertSucceeds(
    codesRef(studentDb).doc("VIP-2026-PASS").update({
      usedCount: 1,
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).collection("enrollments").doc("course_calc").set({
      userId: STUDENT_UID,
      courseId: "course_calc",
      courseTitle: "التفاضل",
      codeUsed: "VIP-2026-PASS",
      studentName: "طالب مجتهد",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Other student cannot read student's private enrollment
  await assertFails(otherDb.collection("users").doc(STUDENT_UID).collection("enrollments").get());
  // Enrollment is immutable
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).collection("enrollments").doc("course_calc").update({
      studentName: "Changed",
    })
  );
});

test("ExamResults stay private per student and visible to owner/admin staff", async () => {
  await seedUsers("admin", false);
  const ts = pastDate();
  const studentDb = userCtx(STUDENT_UID, STUDENT_EMAIL).firestore();
  const adminDb = userCtx(ADMIN_UID, ADMIN_EMAIL).firestore();
  const otherDb = userCtx(OTHER_UID, OTHER_EMAIL).firestore();

  await assertSucceeds(
    studentDb.collection("users").doc(STUDENT_UID).collection("examResults").doc("r1").set({
      userId: STUDENT_UID,
      examId: "exam_1",
      examTitle: "اختبار الجبر",
      studentName: "طالب",
      score: 90,
      correctCount: 9,
      totalQuestions: 10,
      passed: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Immutable update denied
  await assertFails(
    studentDb.collection("users").doc(STUDENT_UID).collection("examResults").doc("r1").update({
      score: 100,
    })
  );

  // Staff can read; other student cannot
  await assertSucceeds(adminDb.collection("users").doc(STUDENT_UID).collection("examResults").get());
  await assertFails(otherDb.collection("users").doc(STUDENT_UID).collection("examResults").get());
});

test("Religious Forum: auth required, anti-spoofing, helpful votes, verified Sheikh answers, and moderation", async () => {
  await seedUsers("admin", false);
  const ts = pastDate();
  const anonDb = testEnv.unauthenticatedContext().firestore();
  const ownerDb = ownerCtx().firestore();
  const adminDb = userCtx(ADMIN_UID, ADMIN_EMAIL).firestore();
  const studentDb = userCtx(STUDENT_UID, STUDENT_EMAIL).firestore();
  const otherDb = userCtx(OTHER_UID, OTHER_EMAIL).firestore();
  const questionsRef = (db) => db.collection("academy").doc("main").collection("forumQuestions");

  // Unauthenticated read/write denied
  await assertFails(questionsRef(anonDb).get());
  await assertFails(questionsRef(anonDb).doc("q1").collection("replies").get());

  // Student spoofing pinned / sheikhAnswered / status='answered' is denied
  await assertFails(
    questionsRef(studentDb).doc("q_spoof").set({
      userId: STUDENT_UID,
      authorName: "طالب",
      anonymousAsk: false,
      category: "الصلاة",
      title: "سؤال مزور",
      body: "هذا نص سؤال تجريبي طويل بما يكفي للاختبار",
      status: "answered",
      answersCount: 0,
      sheikhAnswered: true,
      helpfulCount: 0,
      pinned: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Student posts valid question
  await assertSucceeds(
    questionsRef(studentDb).doc("q1").set({
      userId: STUDENT_UID,
      authorName: "سائل مجهول",
      anonymousAsk: true,
      category: "الصيام",
      title: "حكم السفر في رمضان",
      body: "ما هو حكم الفطر للمسافر في رمضان وكم المسافة المعتبرة شرعاً؟",
      status: "pending",
      answersCount: 0,
      sheikhAnswered: false,
      helpfulCount: 0,
      pinned: false,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Other student CAN read question & increment helpfulCount by +1 only
  await assertSucceeds(questionsRef(otherDb).doc("q1").get());
  await assertSucceeds(
    questionsRef(otherDb).doc("q1").update({
      helpfulCount: 1,
      updatedAt: pastDate(),
    })
  );

  // Other student CANNOT tamper title/body/status/pinned or delete question
  await assertFails(
    questionsRef(otherDb).doc("q1").update({
      title: "تم التلاعب",
      updatedAt: pastDate(),
    })
  );
  await assertFails(
    questionsRef(otherDb).doc("q1").update({
      pinned: true,
      updatedAt: pastDate(),
    })
  );
  await assertFails(questionsRef(otherDb).doc("q1").delete());

  // Non-staff CANNOT spoof verified Sheikh reply or authorRole='sheikh'
  await assertFails(
    questionsRef(otherDb).doc("q1").collection("replies").doc("r_spoof").set({
      userId: OTHER_UID,
      questionId: "q1",
      authorName: "شيخ مزيف",
      authorRole: "sheikh",
      body: "جواب مزيف غير موثق من عضو عادي",
      citation: "",
      verifiedSheikh: true,
      helpfulCount: 0,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Regular member CAN post a community reply and increment answersCount by +1
  const memberBatch = otherDb.batch();
  memberBatch.set(questionsRef(otherDb).doc("q1").collection("replies").doc("r_mem"), {
    userId: OTHER_UID,
    questionId: "q1",
    authorName: "عضو مجتمع",
    authorRole: "member",
    body: "جزاكم الله خيراً سؤال مهم ننتظر فيه رد الشيخ.",
    citation: "",
    verifiedSheikh: false,
    helpfulCount: 0,
    createdAt: ts,
    updatedAt: ts,
  });
  memberBatch.update(questionsRef(otherDb).doc("q1"), {
    answersCount: 1,
    updatedAt: pastDate(),
  });
  await assertSucceeds(memberBatch.commit());

  // Staff (Admin/Sheikh) posts verified Sheikh reply + marks question answered
  const sheikhBatch = adminDb.batch();
  sheikhBatch.set(questionsRef(adminDb).doc("q1").collection("replies").doc("r_sheikh"), {
    userId: ADMIN_UID,
    questionId: "q1",
    authorName: "فضيلة الشيخ",
    authorRole: "sheikh",
    body: "يجوز الفطر للمسافر سفراً طويلاً مع وجوب قضاء الأيام بعد رمضان.",
    citation: "سورة البقرة: 185",
    verifiedSheikh: true,
    helpfulCount: 0,
    createdAt: ts,
    updatedAt: ts,
  });
  sheikhBatch.update(questionsRef(adminDb).doc("q1"), {
    answersCount: 2,
    status: "answered",
    sheikhAnswered: true,
    updatedAt: pastDate(),
  });
  await assertSucceeds(sheikhBatch.commit());

  // Student CAN upvote Sheikh reply by +1 only
  await assertSucceeds(
    questionsRef(studentDb).doc("q1").collection("replies").doc("r_sheikh").update({
      helpfulCount: 1,
      updatedAt: pastDate(),
    })
  );

  // Owner CAN pin/unpin and moderate (delete inappropriate replies/questions)
  await assertSucceeds(
    questionsRef(ownerDb).doc("q1").update({
      pinned: true,
      updatedAt: pastDate(),
    })
  );
  await assertSucceeds(questionsRef(ownerDb).doc("q1").collection("replies").doc("r_mem").delete());
  await assertSucceeds(questionsRef(ownerDb).doc("q1").delete());
});

