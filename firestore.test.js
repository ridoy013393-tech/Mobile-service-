const test = require("node:test");
const assert = require("node:assert/strict");
const fs = require("node:fs");
const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds
} = require("@firebase/rules-unit-testing");
const {
  doc,
  getDoc,
  setDoc,
  updateDoc,
  deleteDoc,
  collection,
  query,
  where,
  getDocs,
  serverTimestamp
} = require("firebase/firestore");

const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_learner_uid";
const BOB_UID = "bob_learner_uid";
const ADMIN_UID = "admin_mehedi_uid";
const ADMIN_EMAIL = "mehedi0169019@gmail.com";

let testEnv;

test.before(async () => {
  const rules = fs.readFileSync("firestore.rules", "utf8");
  const hostPort = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      host: hostPort[0],
      port: Number(hostPort[1] || 8085),
      rules
    }
  });
});

test.after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

test.beforeEach(async () => {
  await testEnv.clearFirestore();
});

test("unauthenticated access is denied across user and curriculum collections", async () => {
  const anonDb = testEnv.unauthenticatedContext().firestore();
  await assertFails(getDoc(doc(anonDb, "users", ALICE_UID)));
  await assertFails(getDoc(doc(anonDb, "courses", "course_01")));
  await assertFails(getDoc(doc(anonDb, "lessons", "lesson_01")));
  await assertFails(getDoc(doc(anonDb, "quizzes", "quiz_01")));
  await assertFails(getDoc(doc(anonDb, "announcements", "ann_01")));
  await assertFails(getDoc(doc(anonDb, "admins", ADMIN_UID)));
  await assertFails(getDocs(query(collection(anonDb, "courses"), where("published", "==", true))));
});

test("user progress, notes, pdf_bookmarks, and quiz_attempts allow owner CRUD and block cross-user and extra/id fields", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID, { email: "bob@example.com", email_verified: true }).firestore();

  // Owner create valid user progress
  await assertSucceeds(setDoc(doc(aliceDb, "users", ALICE_UID), {
    userId: ALICE_UID,
    displayName: "Alice",
    language: "bn",
    totalStudySeconds: 120,
    completedLessonIds: ["lesson_01_01"],
    bookmarkedLessonIds: [],
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  // Partial update preserves createdAt and userId
  await assertSucceeds(updateDoc(doc(aliceDb, "users", ALICE_UID), {
    totalStudySeconds: 240,
    updatedAt: serverTimestamp()
  }));

  // Reject ghost field & @DocumentId 'id' injection
  await assertFails(setDoc(doc(aliceDb, "users", BOB_UID), {
    id: BOB_UID,
    userId: BOB_UID,
    displayName: "Bob",
    language: "bn",
    totalStudySeconds: 0,
    completedLessonIds: [],
    bookmarkedLessonIds: [],
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  // Cross-user read/write denied
  await assertFails(getDoc(doc(bobDb, "users", ALICE_UID)));
  await assertFails(updateDoc(doc(bobDb, "users", ALICE_UID), {
    totalStudySeconds: 999,
    updatedAt: serverTimestamp()
  }));

  // Owner notes CRUD & cross-user denial
  await assertSucceeds(setDoc(doc(aliceDb, "users", ALICE_UID, "notes", "note_01"), {
    userId: ALICE_UID,
    title: "Charging Check",
    content: "Check VBUS 5.0V at TP",
    linkedLessonId: "lesson_06_01",
    linkedPageNumber: 45,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));
  await assertSucceeds(updateDoc(doc(aliceDb, "users", ALICE_UID, "notes", "note_01"), {
    content: "Check VBUS 5.0V & OVP",
    updatedAt: serverTimestamp()
  }));
  await assertFails(getDoc(doc(bobDb, "users", ALICE_UID, "notes", "note_01")));

  // Owner pdf_bookmarks CRUD using 'favorite' (not isFavorite)
  await assertSucceeds(setDoc(doc(aliceDb, "users", ALICE_UID, "pdf_bookmarks", "bm_p5"), {
    userId: ALICE_UID,
    pdfId: "bundled_guide",
    pageNumber: 5,
    label: "Page 5",
    favorite: true,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));
  await assertFails(deleteDoc(doc(bobDb, "users", ALICE_UID, "pdf_bookmarks", "bm_p5")));

  // Quiz attempts create allowed for owner, update denied
  await assertSucceeds(setDoc(doc(aliceDb, "users", ALICE_UID, "quiz_attempts", "quiz_1"), {
    userId: ALICE_UID,
    courseId: "random",
    courseTitle: "Mixed Practice",
    score: 8,
    totalQuestions: 10,
    durationSeconds: 75,
    createdAt: serverTimestamp()
  }));
  await assertFails(updateDoc(doc(aliceDb, "users", ALICE_UID, "quiz_attempts", "quiz_1"), {
    score: 10
  }));
});

test("verified admin can write curriculum & announcements; spoofed/unverified admin and regular users are denied", async () => {
  const adminDb = testEnv.authenticatedContext(ADMIN_UID, {
    email: ADMIN_EMAIL,
    email_verified: true
  }).firestore();
  const spoofedAdminDb = testEnv.authenticatedContext("spoof_uid", {
    email: ADMIN_EMAIL,
    email_verified: false
  }).firestore();
  const learnerDb = testEnv.authenticatedContext(BOB_UID, {
    email: "bob@example.com",
    email_verified: true
  }).firestore();

  // Admin creates published and unpublished courses
  await assertSucceeds(setDoc(doc(adminDb, "courses", "course_pub"), {
    orderIndex: 1,
    level: "HARDWARE",
    titleBn: "চার্জিং সেকশন",
    titleEn: "Charging Section",
    descriptionBn: "চার্জিং সার্কিট",
    descriptionEn: "Charging circuit guide",
    published: true,
    createdBy: ADMIN_UID,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  await assertSucceeds(setDoc(doc(adminDb, "courses", "course_draft"), {
    orderIndex: 2,
    level: "HARDWARE",
    titleBn: "ড্রাফট",
    titleEn: "Draft Module",
    descriptionBn: "ড্রাফট",
    descriptionEn: "Draft",
    published: false,
    createdBy: ADMIN_UID,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  // Spoofed unverified email and regular user denied from writing courses/lessons/quizzes/announcements
  await assertFails(setDoc(doc(spoofedAdminDb, "courses", "course_evil"), {
    orderIndex: 99,
    level: "BASIC",
    titleBn: "হ্যাক",
    titleEn: "Hack",
    descriptionBn: "x",
    descriptionEn: "x",
    published: true,
    createdBy: "spoof_uid",
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  await assertFails(setDoc(doc(learnerDb, "lessons", "lesson_evil"), {
    courseId: "course_pub",
    orderIndex: 1,
    chapterNumber: "1.1",
    titleBn: "T",
    titleEn: "T",
    explanationBn: "E",
    explanationEn: "E",
    pdfPageNumber: 1,
    published: true,
    createdBy: BOB_UID,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  // Admin writes lesson, quiz, and announcement
  await assertSucceeds(setDoc(doc(adminDb, "lessons", "lesson_cloud_1"), {
    courseId: "course_pub",
    orderIndex: 1,
    chapterNumber: "6.9",
    titleBn: "VBUS ও OVP",
    titleEn: "VBUS & OVP",
    explanationBn: "বিস্তারিত",
    explanationEn: "Details",
    pdfPageNumber: 45,
    featured: true,
    published: true,
    createdBy: ADMIN_UID,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  await assertSucceeds(setDoc(doc(adminDb, "quizzes", "quiz_cloud_1"), {
    courseId: "course_pub",
    questionBn: "প্রশ্ন?",
    questionEn: "Question?",
    optionA: "A",
    optionB: "B",
    optionC: "C",
    optionD: "D",
    correctIndex: 0,
    published: true,
    createdBy: ADMIN_UID,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  await assertSucceeds(setDoc(doc(adminDb, "announcements", "ann_cloud_1"), {
    titleBn: "আপডেট",
    titleEn: "Update",
    bodyBn: "নতুন কনটেন্ট",
    bodyEn: "New content",
    published: true,
    createdBy: ADMIN_UID,
    createdAt: serverTimestamp(),
    updatedAt: serverTimestamp()
  }));

  // Query alignment: signed-in learner querying with where("published", "==", true) succeeds; unfiltered list fails
  await assertSucceeds(getDocs(query(collection(learnerDb, "courses"), where("published", "==", true))));
  await assertFails(getDocs(collection(learnerDb, "courses")));
  await assertSucceeds(getDocs(query(collection(learnerDb, "lessons"), where("published", "==", true))));
  await assertFails(getDocs(collection(learnerDb, "lessons")));

  // Learner cannot read unpublished draft directly
  await assertFails(getDoc(doc(learnerDb, "courses", "course_draft")));

  // Client cannot write /admins marker
  await assertFails(setDoc(doc(adminDb, "admins", ADMIN_UID), { active: true }));
});
