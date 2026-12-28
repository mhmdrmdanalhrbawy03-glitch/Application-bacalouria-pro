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

const pastDate = () => new Date(Date.now() - 5000);
const futureDate = () => new Date(Date.now() + 60000);

test("Unauthenticated users cannot read or write any academy collection", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const base = unauthDb.collection("users").doc(ALICE_UID);
  await assertFails(base.collection("settings").doc("academy").get());
  await assertFails(base.collection("teachers").get());
  await assertFails(base.collection("courses").get());
  await assertFails(base.collection("videos").get());
  await assertFails(base.collection("gallery").get());
  await assertFails(base.collection("exams").get());
  await assertFails(base.collection("examResults").get());
  await assertFails(
    base.collection("courses").doc("c1").set({
      userId: ALICE_UID,
      title: "Math",
      subject: "Mathematics",
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );
});

test("AcademyProfile: create, partial update, immutable guards, and cross-user denial", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = pastDate();

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("academy").set({
      userId: ALICE_UID,
      name: "منار أكاديمي",
      tagline: "نحو مستقبل مشرق",
      about: "مركز تعليمي متكامل",
      phone: "01000000000",
      address: "القاهرة",
      studentsCount: 1200,
      heroImageKey: "hero",
      heroImageUrl: "",
      heroImageData: "",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update preserves createdAt and userId
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("academy").update({
      name: "أكاديمية النخبة",
      studentsCount: 1500,
      updatedAt: pastDate(),
    })
  );

  // Reject immutable createdAt change
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("academy").update({
      createdAt: pastDate(),
      updatedAt: pastDate(),
    })
  );

  // Reject shadow/ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("academy").update({
      isAdmin: true,
      updatedAt: pastDate(),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("settings").doc("academy").update({
      name: "Future",
      updatedAt: futureDate(),
    })
  );

  // Cross-user read & write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("settings").doc("academy").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("settings").doc("academy").update({
      name: "Hacked",
      updatedAt: pastDate(),
    })
  );
});

test("Teachers, Courses, Videos, Gallery: valid CRUD payloads & extra id rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const base = aliceDb.collection("users").doc(ALICE_UID);
  const ts = pastDate();

  // Teacher
  await assertSucceeds(
    base.collection("teachers").doc("t1").set({
      userId: ALICE_UID,
      name: "د. أحمد حسن",
      specialty: "الرياضيات",
      bio: "خبرة 12 عاماً",
      experienceYears: 12,
      rating: 4.9,
      avatarColorHex: "#0D9488",
      imageKey: "math",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertFails(
    base.collection("teachers").doc("t2").set({
      id: "t2", // Forbidden @DocumentId key
      userId: ALICE_UID,
      name: "Bad",
      specialty: "Test",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Course
  await assertSucceeds(
    base.collection("courses").doc("c1").set({
      userId: ALICE_UID,
      title: "التفاضل والتكامل المتقدم",
      description: "شرح مبسط وتطبيقات",
      subject: "الرياضيات",
      gradeLevel: "الثانوية العامة",
      teacherId: "t1",
      teacherName: "د. أحمد حسن",
      lessonsCount: 24,
      durationHours: 18,
      priceText: "450 ج.م",
      featured: true,
      imageKey: "math",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    base.collection("courses").doc("c1").update({
      featured: false,
      lessonsCount: 26,
      updatedAt: pastDate(),
    })
  );

  // Video
  await assertSucceeds(
    base.collection("videos").doc("v1").set({
      userId: ALICE_UID,
      title: "مقدمة في النهايات",
      description: "الدرس الأول",
      videoUrl: "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
      courseId: "c1",
      courseTitle: "التفاضل والتكامل المتقدم",
      teacherName: "د. أحمد حسن",
      durationText: "18:40",
      imageKey: "math",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Gallery
  await assertSucceeds(
    base.collection("gallery").doc("g1").set({
      userId: ALICE_UID,
      title: "القاعة الرئيسية",
      category: "قاعات",
      caption: "تجهيزات حديثة",
      imageKey: "hall",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // List queries match rules without extra filters
  await assertSucceeds(base.collection("teachers").get());
  await assertSucceeds(base.collection("courses").get());
  await assertSucceeds(base.collection("videos").get());
  await assertSucceeds(base.collection("gallery").get());
});

test("Interactive Exams and Immutable ExamResults validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const base = aliceDb.collection("users").doc(ALICE_UID);
  const ts = pastDate();

  await assertSucceeds(
    base.collection("exams").doc("e1").set({
      userId: ALICE_UID,
      title: "اختبار الجبر السريع",
      subject: "الرياضيات",
      durationMinutes: 15,
      passingScore: 60,
      questions: [
        {
          prompt: "ما ناتج 5 × 6؟",
          options: ["25", "30", "35", "40"],
          correctIndex: 1,
          explanation: "5 × 6 = 30",
        },
      ],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Invalid correctIndex out of range fails
  await assertFails(
    base.collection("exams").doc("e_bad").set({
      userId: ALICE_UID,
      title: "Bad Exam",
      subject: "Math",
      questions: [
        {
          prompt: "Q?",
          options: ["A", "B"],
          correctIndex: 5,
        },
      ],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Exam result create succeeds
  await assertSucceeds(
    base.collection("examResults").doc("r1").set({
      userId: ALICE_UID,
      examId: "e1",
      examTitle: "اختبار الجبر السريع",
      studentName: "سارة محمد",
      score: 100,
      correctCount: 1,
      totalQuestions: 1,
      passed: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Exam results are immutable on update
  await assertFails(
    base.collection("examResults").doc("r1").update({
      score: 50,
    })
  );

  // Out-of-range score rejected
  await assertFails(
    base.collection("examResults").doc("r2").set({
      userId: ALICE_UID,
      examId: "e1",
      examTitle: "اختبار الجبر السريع",
      studentName: "Test",
      score: 150,
      correctCount: 1,
      totalQuestions: 1,
      passed: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  await assertSucceeds(base.collection("exams").get());
  await assertSucceeds(base.collection("examResults").get());
});

test("AccessCodes and immutable CourseEnrollments validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const base = aliceDb.collection("users").doc(ALICE_UID);
  const ts = pastDate();

  // Valid access code
  await assertSucceeds(
    base.collection("accessCodes").doc("code1").set({
      userId: ALICE_UID,
      code: "MNR-8K4P-29X2",
      courseId: "course_calc",
      courseTitle: "إتقان التفاضل والتكامل",
      maxUses: 5,
      usedCount: 0,
      active: true,
      note: "دفعة يناير",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject lowercase/invalid code format
  await assertFails(
    base.collection("accessCodes").doc("bad_code").set({
      userId: ALICE_UID,
      code: "bad code!",
      maxUses: 5,
      usedCount: 0,
      active: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid increment of usedCount
  await assertSucceeds(
    base.collection("accessCodes").doc("code1").update({
      usedCount: 1,
      updatedAt: pastDate(),
    })
  );

  // Reject usedCount exceeding maxUses
  await assertFails(
    base.collection("accessCodes").doc("code1").update({
      usedCount: 10,
      updatedAt: pastDate(),
    })
  );

  // Reject immutable code rename
  await assertFails(
    base.collection("accessCodes").doc("code1").update({
      code: "NEW-CODE-9999",
      updatedAt: pastDate(),
    })
  );

  // Enrollment create succeeds
  await assertSucceeds(
    base.collection("enrollments").doc("course_calc").set({
      userId: ALICE_UID,
      courseId: "course_calc",
      courseTitle: "إتقان التفاضل والتكامل",
      codeUsed: "MNR-8K4P-29X2",
      studentName: "يوسف أحمد",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Enrollment update is forbidden (immutable unlock)
  await assertFails(
    base.collection("enrollments").doc("course_calc").update({
      studentName: "Changed",
    })
  );

  // Cross-user isolation enforced
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("accessCodes").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("enrollments").get());

  await assertSucceeds(base.collection("accessCodes").get());
  await assertSucceeds(base.collection("enrollments").get());
});

test("StudyMaterials and AppUpdateConfig validation", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const base = aliceDb.collection("users").doc(ALICE_UID);
  const ts = pastDate();

  // Valid StudyMaterial
  await assertSucceeds(
    base.collection("materials").doc("m1").set({
      userId: ALICE_UID,
      title: "ملخص قوانين التفاضل PDF",
      description: "أهم القوانين والمراجعة النهائية",
      subject: "الرياضيات",
      courseId: "course_calc",
      courseTitle: "إتقان التفاضل والتكامل",
      teacherName: "أ. كريم عبد الرحمن",
      fileUrl: "https://example.com/calculus.pdf",
      fileType: "PDF",
      sizeLabel: "2.4 MB",
      pagesCount: 18,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject extra id field
  await assertFails(
    base.collection("materials").doc("m_bad").set({
      id: "m_bad",
      userId: ALICE_UID,
      title: "Bad",
      fileUrl: "https://example.com/a.pdf",
      fileType: "PDF",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Valid AppUpdateConfig
  await assertSucceeds(
    base.collection("appUpdates").doc("config").set({
      userId: ALICE_UID,
      latestVersionCode: 2,
      minRequiredVersionCode: 2,
      latestVersionName: "2.0.0",
      title: "تحديث إجباري جديد",
      releaseNotes: "تشغيل الفيديو داخل التطبيق ومكتبة الملفات",
      apkUrl: "https://github.com/example/app/releases/download/v2.0/app-debug.apk",
      fileSizeLabel: "18 MB",
      mandatory: true,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Reject minRequiredVersionCode > latestVersionCode
  await assertFails(
    base.collection("appUpdates").doc("config").update({
      minRequiredVersionCode: 99,
      updatedAt: pastDate(),
    })
  );

  // Cross-user isolation enforced
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("materials").get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("appUpdates").doc("config").get());

  await assertSucceeds(base.collection("materials").get());
  await assertSucceeds(base.collection("appUpdates").doc("config").get());
});

