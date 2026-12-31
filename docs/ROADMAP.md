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
