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
const ADMIN_UID = "admin_999";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

function nowPast(ms = 1000) {
  return new Date(Date.now() - ms);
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

test("Unauthenticated users cannot read or write any collection", async () => {
  const db = testEnv.unauthenticatedContext().firestore();
  await assertFails(db.collection("opportunities").get());
  await assertFails(db.collection("users").doc(ALICE_UID).get());
  await assertFails(db.collection("users").doc(ALICE_UID).collection("applications").get());
  await assertFails(
    db.collection("users").doc(ALICE_UID).collection("applications").doc("opp_1").set({
      userId: ALICE_UID,
      opportunityId: "opp_1",
      opportunityTitle: "Test",
      status: "RESEARCHING",
      createdAt: nowPast(),
      updatedAt: nowPast(),
    })
  );
});

test("User account isolation and shadow field rejection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set({
      userId: ALICE_UID,
      displayName: "Aline Mukamana",
      email: "aline@example.com",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Ghost field rejected (role escalation attempt)
  await assertFails(
    bobDb.collection("users").doc(BOB_UID).set({
      userId: BOB_UID,
      displayName: "Bob",
      role: "ADMIN",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Cross-user read/write blocked
  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).update({ displayName: "Hijacked", updatedAt: nowPast() })
  );
});

test("Student profile create, partial update, and immutable field protection", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = nowPast(10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").set({
      userId: ALICE_UID,
      nationality: "Rwanda",
      countryOfResidence: "Rwanda",
      age: 24,
      currentEducationLevel: "Bachelor's Completed",
      targetStudyLevel: "MASTERS",
      highestQualification: "BSc Computer Science",
      institutionName: "University of Rwanda",
      gpaOrGrade: "3.82/4.0",
      graduationYear: 2024,
      englishProficiency: "IELTS",
      englishScore: "7.5",
      workExperienceMonths: 26,
      intendedCourse: "Artificial Intelligence",
      preferredDestinations: ["United Kingdom", "Sweden"],
      financialNeedSummary: "Need full tuition and stipend",
      fundingPreference: "FULL_ONLY",
      leadershipSummary: "Campus tech mentor",
      careerGoals: "Build AI systems in East Africa",
      createdAt: created,
      updatedAt: created,
    })
  );

  // Partial update allowed
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").update({
      gpaOrGrade: "3.90/4.0",
      updatedAt: nowPast(1000),
    })
  );

  // Immutable createdAt cannot change
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").update({
      createdAt: nowPast(500),
      updatedAt: nowPast(500),
    })
  );

  // Cross-user read rejected
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").get()
  );

  // Future timestamp rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("profile").doc("main").update({
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Applications, AI matches, drafts, CV, and documents owner-scoped rules", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast(5000);

  // Empty subcollection list works
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("applications").get()
  );

  // Tracked application create + update
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("applications").doc("cmu-africa-mcf").set({
      userId: ALICE_UID,
      opportunityId: "cmu-africa-mcf",
      opportunityTitle: "CMU-Africa Mastercard Foundation Scholars",
      provider: "CMU Africa",
      country: "Rwanda",
      deadlineNote: "Jan 15, 2027",
      officialUrl: "https://www.africa.engineering.cmu.edu/",
      status: "DRAFTING",
      notes: "IELTS ready",
      createdAt: ts,
      updatedAt: ts,
    })
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("applications").doc("cmu-africa-mcf").update({
      status: "SUBMITTED",
      updatedAt: nowPast(500),
    })
  );
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("applications").doc("cmu-africa-mcf").update({
      status: "INVALID_STATUS",
      updatedAt: nowPast(500),
    })
  );
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("applications").get()
  );

  // AI Match Assessment
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("matches").doc("cmu-africa-mcf").set({
      userId: ALICE_UID,
      opportunityId: "cmu-africa-mcf",
      opportunityTitle: "CMU-Africa Mastercard Foundation Scholars",
      provider: "CMU Africa",
      country: "Rwanda",
      fundingCoverage: "Full tuition, health, travel, living expenses",
      deadlineNote: "Jan 15, 2027",
      officialUrl: "https://www.africa.engineering.cmu.edu/",
      verificationStatus: "VERIFIED",
      cycleOpen: true,
      matchScore: 92,
      eligibilityStatus: "ELIGIBLE",
      whyQualified: "Meets African nationality and strong CS degree.",
      eligibilitySummary: "Strong fit for Fall 2027.",
      missingRequirements: "Final recommendation letter.",
      confidenceLevel: "HIGH",
      aiDisclaimer: "Confirm on official portal.",
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Score out of bounds fails
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("matches").doc("cmu-africa-mcf").update({
      matchScore: 150,
      updatedAt: nowPast(500),
    })
  );

  // Motivation draft
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("drafts").doc("draft_1").set({
      userId: ALICE_UID,
      opportunityId: "cmu-africa-mcf",
      title: "CMU Africa MS EAI Draft",
      targetProgram: "MS Engineering AI",
      tone: "IMPACT_FOCUSED",
      promptNotes: "Focus on digital public goods",
      content: "Dear Admissions Committee, ...",
      wordCount: 450,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // CV profile
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("cv").doc("main").set({
      userId: ALICE_UID,
      headline: "Software Engineer",
      phone: "+250788000111",
      location: "Kigali, Rwanda",
      linkedinUrl: "https://linkedin.com/in/example",
      summary: "CS graduate with 2 years backend experience.",
      educationItems: [{ degree: "BSc CS", institution: "UR", period: "2020-2024", details: "First Class" }],
      experienceItems: [{ role: "Engineer", organization: "Lab", period: "2024-Present", details: "APIs" }],
      skills: ["Kotlin", "Python"],
      awards: ["Best Thesis"],
      languages: ["English C1"],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Document metadata
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("documents").doc("doc_1").set({
      userId: ALICE_UID,
      title: "Official Transcript",
      docType: "TRANSCRIPT",
      originalName: "transcript.pdf",
      storedFileName: "uuid-transcript.pdf",
      mimeType: "application/pdf",
      sizeBytes: 245000,
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Ghost field id rejected when @DocumentId is used
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("documents").doc("doc_2").set({
      id: "doc_2",
      userId: ALICE_UID,
      title: "Bad Doc",
      docType: "OTHER",
      originalName: "bad.pdf",
      storedFileName: "uuid-bad.pdf",
      mimeType: "application/pdf",
      sizeBytes: 100,
      createdAt: ts,
      updatedAt: ts,
    })
  );
});

test("Opportunities: readable by signed-in users, writable only by verified admin", async () => {
  const studentDb = testEnv.authenticatedContext(ALICE_UID, { email: "alice@example.com", email_verified: true }).firestore();
  const spoofAdminDb = testEnv.authenticatedContext(BOB_UID, { email: "ndatimanajeande@gmail.com", email_verified: false }).firestore();
  const verifiedAdminDb = testEnv.authenticatedContext(ADMIN_UID, { email: "ndatimanajeande@gmail.com", email_verified: true }).firestore();
  const ts = nowPast(5000);

  const oppPayload = {
    title: "Swedish Institute Scholarships for Global Professionals",
    provider: "Swedish Institute",
    category: "SCHOLARSHIP",
    studyLevel: "MASTERS",
    fundingType: "FULL",
    fundingCoverage: "100% tuition, SEK 12,000/month living allowance, travel grant",
    country: "Sweden",
    eligibleCountries: "Citizens of 34 eligible countries",
    fieldOfStudy: "Governance, Public Health, STEM",
    summary: "Swedish government fully funded Master's scholarship for global professionals.",
    eligibilityCriteria: "3,000 hours work experience and leadership experience.",
    requiredDocuments: "SI CV, reference letters, proof of citizenship",
    deadlineIso: "2027-01-15",
    deadlineNote: "University Admissions Jan 15, 2027; SI Portal Feb 8-24, 2027.",
    cycleOpen: true,
    officialUrl: "https://si.se/en/apply/scholarships/swedish-institute-scholarships-for-global-professionals/",
    verificationStatus: "VERIFIED",
    lastVerifiedDate: "2026-12-24",
    verificationNotes: "Verified directly on si.se",
    createdBy: ADMIN_UID,
    createdAt: ts,
    updatedAt: ts,
  };

  // Student cannot write
  await assertFails(studentDb.collection("opportunities").doc("si-sisgp").set({ ...oppPayload, createdBy: ALICE_UID }));

  // Unverified spoofed admin email cannot write
  await assertFails(spoofAdminDb.collection("opportunities").doc("si-sisgp").set({ ...oppPayload, createdBy: BOB_UID }));

  // Verified admin creates and updates
  await assertSucceeds(verifiedAdminDb.collection("opportunities").doc("si-sisgp").set(oppPayload));
  await assertSucceeds(
    verifiedAdminDb.collection("opportunities").doc("si-sisgp").update({
      cycleOpen: false,
      updatedAt: nowPast(500),
    })
  );

  // Student can read & list
  await assertSucceeds(studentDb.collection("opportunities").get());
  await assertSucceeds(studentDb.collection("opportunities").doc("si-sisgp").get());

  // Admin can delete; student cannot
  await assertFails(studentDb.collection("opportunities").doc("si-sisgp").delete());
  await assertSucceeds(verifiedAdminDb.collection("opportunities").doc("si-sisgp").delete());
});

test("Scholar Quest gameProgress: starts at 0, awards points, rejects negative score and cross-user writes", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const ts = nowPast(5000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("gameProgress").doc("main").set({
      userId: ALICE_UID,
      score: 0,
      streak: 0,
      answeredChoiceIds: [],
      correctChoiceIds: [],
      discoveredSecretIds: [],
      createdAt: ts,
      updatedAt: ts,
    })
  );

  // Correct choice + secret discovered
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("gameProgress").doc("main").update({
      score: 150,
      streak: 1,
      answeredChoiceIds: ["sisgp_work_hours"],
      correctChoiceIds: ["sisgp_work_hours"],
      discoveredSecretIds: ["secret_golden_compass"],
      updatedAt: nowPast(1000),
    })
  );

  // Negative score rejected
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("gameProgress").doc("main").update({
      score: -10,
      updatedAt: nowPast(500),
    })
  );

  // Cross-user access denied
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("gameProgress").doc("main").get()
  );
});
