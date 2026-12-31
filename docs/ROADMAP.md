# GlobalPath Development Roadmap

This roadmap separates existing code from proposed work. Dates and milestones should be agreed after partner review and technical testing.

## Current foundation

- [x] Android app structure using Kotlin and Jetpack Compose.
- [x] Google sign-in integration.
- [x] Firestore-backed student profiles and user-specific records.
- [x] Opportunity directory and 11-record baseline catalogue.
- [x] AI-assisted matching and advisor chat integration.
- [x] Application tracking.
- [x] Essay and motivation-letter studio.
- [x] CV/profile tools and local document vault.
- [x] Admin opportunity management.
- [x] Firestore security rules and rules-test source file.

These checkboxes describe code present in the repository. They do not certify that every feature has passed end-to-end testing or is production-ready.

## Priority 1 — Make the MVP trustworthy

- [ ] Run and document Android build and device tests.
- [ ] Run Firestore emulator security tests and publish results.
- [ ] Review admin provisioning and least-privilege access.
- [ ] Confirm Firebase App Check configuration for release builds.
- [ ] Review AI model availability, quotas, fallback behaviour and output quality.
- [ ] Add a source-verification policy, owner and review cadence for every opportunity.
- [ ] Add expired, closing-soon and needs-review states based on verified data.
- [ ] Add privacy policy, terms, consent, retention and account/data deletion processes.
- [ ] Test document recovery, cross-device expectations and user-facing explanations.
- [ ] Conduct accessibility and low-bandwidth usability testing.

## Priority 2 — Validate with learners

- [ ] Co-design a Rwanda pilot with community and education partners.
- [ ] Recruit a proposed initial cohort of up to 26 learners, subject to partner capacity and safeguarding.
- [ ] Define baseline and endline measures.
- [ ] Track discovery, readiness, applications, learning and user feedback.
- [ ] Document issues and publish an honest pilot learning report.

## Priority 3 — Expand the opportunity ecosystem

- [ ] Add country coverage using official government, university, foundation and employer sources.
- [ ] Expand beyond scholarships into internships, jobs, fellowships, apprenticeships and training.
- [ ] Add language and skills pathways with clear provider attribution.
- [ ] Build a structured content and verification workflow for trusted contributors.
- [ ] Add reporting and correction channels for users and providers.

## Priority 4 — Multi-platform and partnerships

- [ ] Build a responsive web application.
- [ ] Plan and implement iOS support.
- [ ] Define partner onboarding and data-sharing standards.
- [ ] Pilot institution and training-provider integrations.
- [ ] Evaluate sustainable funding while protecting access for low-income learners.

## Release gates

GlobalPath should not describe itself as a fully launched global platform until it has evidence for:

1. Reliable and current opportunity information.
2. Security and privacy review.
3. Successful user testing across supported devices.
4. Accessible and understandable user journeys.
5. Documented pilot outcomes.
6. Clear partner agreements and support responsibilities.


## Academy course development

- [x] Draft a ten-week leadership and AI masterclass covering education, future of work and research.
- [ ] Review the curriculum with educators, researchers and workforce practitioners.
- [ ] Pilot the course with a small learner group and revise from feedback.
- [ ] Build course pages, lesson access, learner progress, assignment submission and facilitator feedback into the product.
- [ ] Define assessment moderation, privacy, safeguarding and certificate-verification rules before issuing certificates.


## Academy experience — implementation priorities

The Academy is intended to be self-paced, with optional live Zoom support and an assessed project. Ten units are a recommended pathway, not a fixed ten-week calendar. These items are proposed until implemented and tested.

### Stage A — Core self-paced learning
- [ ] Create learner enrolment and orientation flow with clear outcomes, workload and certificate rules.
- [ ] Build ten mobile-friendly lesson pages with objectives, video or narrated content, transcripts, examples and downloadable low-bandwidth resources.
- [ ] Add learner progress, save-and-resume, notes and unit completion.
- [ ] Add formative quizzes with explanations and retry support.
- [ ] Build assignment submission, portfolio storage and human feedback/revision workflow.

### Stage B — Lesson-aware AI tutor
- [ ] Add a text-based AI companion that receives only the current lesson's approved content and learning objectives.
- [ ] Support simpler explanations, examples, Socratic questions, practice quizzes and lesson summaries.
- [ ] Show references to course sections and reliable video timestamps when available.
- [ ] Add answer reporting, clear AI limitations and non-AI alternatives.
- [ ] Test accuracy, safety, privacy, accessibility, cost and fallback behaviour before public launch.

### Stage C — Three live Zoom masterclasses
- [ ] Plan Masterclass 1: welcome, orientation and pathway planning.
- [ ] Plan Masterclass 2: AI, leadership and research in practice.
- [ ] Plan Masterclass 3: capstone showcase and graduation.
- [ ] Confirm Zoom account/licence, host capacity, dates, registration and calendar workflow before advertising.
- [ ] Provide recordings with captions, summaries, slides and asynchronous alternatives; live attendance is not mandatory.
- [ ] Publish consent, access and retention rules for attendee data and recordings.

### Stage D — Learner workspace and community
- [ ] Build dashboard with progress, next action, live events and feedback.
- [ ] Add portfolio, research studio and capstone status.
- [ ] Add moderated cohort discussion, peer feedback and learner-controlled project sharing.
- [ ] Add help, accessibility and safeguarding/reporting routes.

### Stage E — Capstone and certificate
- [ ] Publish a written capstone template and transparent assessment rubric.
- [ ] Establish trained human reviewers, moderation, revision and appeals process.
- [ ] Define completion threshold and presentation or approved alternative.
- [ ] Implement certificate register, unique verification ID/QR, verification page, correction and revocation process.
- [ ] Do not issue certificates until assessment and verification operations are tested.

### Stage F — Advanced interactive media
- [ ] Add optional voice interaction after the text tutor is validated.
- [ ] Add animated AI avatar and timestamp-aware video Q&A after transcript alignment and consent/privacy review.
- [ ] Keep transcript, captions and text-only experience available to all learners.

**Implementation principle:** deliver the dependable learning and assessment foundation first. Do not present the AI avatar, Zoom integration, complete workspace or certificate verification as live until each is actually implemented, tested and supported.
