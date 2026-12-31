# GlobalPath

**Discover opportunities. Prepare with confidence. Build your future.**

GlobalPath is an early-stage, Android-first product designed to make education, scholarship, training and career pathways easier to discover and navigate. Its long-term ambition is to serve learners and early-career talent across countries, including people who have limited financial resources or professional connections.

> **Project status:** Early Android MVP / prototype. The repository contains working application code and backend integrations, but GlobalPath is not yet a fully launched, independently validated global platform. Features, opportunity coverage, security, accessibility and release readiness still require testing and partner-supported validation.

## The problem

Potential students and early-career talent often have to search across disconnected websites, interpret different eligibility requirements, prepare repeated documents and manage deadlines without reliable guidance. People with limited access to advisers or established networks can face additional barriers.

GlobalPath aims to bring discovery, preparation and application organisation into one guided experience.

## The first product focus: GlobalPath Access

GlobalPath's long-term vision is broad: connect people to education, resources, networks and opportunities worldwide. Its first product must solve a much more specific problem.

**GlobalPath Access helps financially constrained students identify and navigate affordable routes into higher education.**

A student may discover a university or scholarship but still be unable to apply because of application fees, other upfront costs or unclear fee-waiver processes. GlobalPath Access is designed to help students understand the real cost of applying, find official fee-waiver and fee-free routes, prepare truthful requests and track application steps.

The first validation market is Rwanda. The product architecture can support expansion, but GlobalPath does not claim comprehensive global coverage today.

The initial workflow is:
1. Create a learner profile with education goals and affordability constraints.
2. Discover relevant study pathways with official provider links.
3. Understand known application costs and clearly label unknown costs.
4. Check official fee-waiver, fee-free and legitimate support routes.
5. Prepare a request using the provider's actual process.
6. Track documents, deadlines, requests and application progress.

GlobalPath does not guarantee waivers, scholarships or admissions, and does not promise to pay application fees. Any future application-access fund would require committed funding, transparent eligibility rules and proper financial governance.

Read the [GlobalPath Access strategy](docs/GLOBALPATH_ACCESS_STRATEGY.md) for the problem definition, MVP scope, validation plan, differentiation hypothesis, business model and success measures.

## What is in the current Android codebase

The current application is built with Kotlin, Jetpack Compose and Firebase. The codebase includes:

- Google sign-in and student profiles.
- An opportunity directory with search and detail views.
- A curated baseline catalogue of 11 opportunity records, alongside Firestore-backed records.
- AI-assisted eligibility and opportunity matching.
- Application tracking and saved match assessments.
- An AI-assisted essay and motivation-letter studio.
- CV/profile tools and a local document vault.
- A contextual AI advisor chat.
- ScholarQuest learning/game elements and a resources area.
- An administrator interface for publishing and maintaining opportunity records.
- Firestore security rules and a JavaScript rules-test suite.

The baseline catalogue includes examples such as Erasmus Mundus, Chevening, DAAD EPOS, Gates Cambridge, the Mastercard Foundation Scholars ecosystem and other programmes. Inclusion in the catalogue is not a guarantee that a particular application cycle is open or that a user is eligible. Users must confirm current details on the provider's official website.

## How it is intended to work

1. **Create a profile:** provide education, nationality, destination, language and funding preferences.
2. **Discover:** explore opportunities and open the provider's official source.
3. **Assess:** use AI assistance to understand possible fit and identify information still needed.
4. **Prepare:** organise documents, CV information and application drafts.
5. **Track:** record progress and important application milestones.
6. **Learn:** use resources and guided learning tools to build readiness.

AI output is decision support, not an admission, visa, employment or scholarship decision. Eligibility, deadlines, funding and application requirements must be checked with the official provider.

## Technology

- Android: Kotlin, Jetpack Compose, AndroidX Navigation.
- Identity: Firebase Authentication with Google sign-in.
- Data: Cloud Firestore and Firestore Security Rules.
- AI: Firebase AI Logic / Gemini integration.
- Document handling: app-private local storage with Firestore document metadata.
- Build: Gradle Kotlin DSL.

The current repository is an Android application. A production website, iOS application, comprehensive country database and live external partner integrations are not yet demonstrated in this codebase.

## Current limitations and priorities

- Expand and maintain the opportunity catalogue across countries and opportunity types.
- Add a transparent source-verification workflow, freshness indicators and correction/reporting process.
- Validate AI matching against real eligibility cases and clearly communicate uncertainty.
- Build a responsive web experience and plan an iOS implementation.
- Develop structured courses, learning pathways and progress assessment.
- Publish privacy, terms, safeguarding, accessibility and data-retention documentation.
- Complete security, accessibility, performance and device testing.
- Establish a measured pilot with real users before making impact claims.
- Establish partner agreements and integrations only after scope, responsibilities and data-sharing terms are agreed.
- Validate the application-cost and fee-waiver workflow with students and institutions before claiming that it is a differentiated or proven solution.

## Partnership opportunity

GlobalPath is seeking collaborators to help validate and strengthen the product, particularly:

- Universities and education institutions: pathway information, admissions guidance and pilot feedback.
- Scholarship providers and foundations: accurate programme information and fair access.
- Training providers and employers: skills pathways, apprenticeships, internships and entry-level opportunities.
- Technology and implementation partners: web/mobile development, security, accessibility, AI evaluation and infrastructure.
- Community organisations: outreach, learner support and pilot evaluation.

A proposed first pilot is a small, supported cohort in Rwanda, with a target of up to 26 learners. This is a proposed pilot size, not a claim that 26 learners are already enrolled or that outcomes have been achieved.

## What a pilot should measure

- Learners onboarded and profile completion.
- Opportunities discovered and official links opened.
- Eligibility checks completed and corrections identified.
- Applications started and submitted (self-reported or verified with consent).
- Course completion and skills evidence.
- Learner satisfaction, accessibility barriers and support needs.
- Opportunity data accuracy and time since last verification.
- Fee-waiver requests prepared and submitted.
- Verified application costs avoided or support secured.

## Project links

- Source code: [GitHub repository](https://github.com/ndatimanajeande-a11y/gobal)
- [GlobalPath Access strategy](docs/GLOBALPATH_ACCESS_STRATEGY.md)
- Product partner brief: [docs/PARTNER_BRIEF.md](docs/PARTNER_BRIEF.md)
- Development roadmap: [docs/ROADMAP.md](docs/ROADMAP.md)

## Founder

GlobalPath is founded by **Ndatimana Jean de Dieu**, a Rwanda-based aspiring social entrepreneur focused on widening access to education, skills development and employment pathways.

## Invitation

If your organisation works in education, scholarships, workforce development, youth opportunity or technology, we welcome a conversation about a practical pilot or collaboration.

**GlobalPath: talent is everywhere. Opportunity should be easier to reach.**

## GlobalPath Academy — new AI masterclass

A proposed ten-week leadership and AI learning programme has been added: **[Masterclass: AI in Education, Future of Work & Research](docs/courses/master-ai-education-future-of-work-research.md)**. It combines self-leadership, human-centred problem solving, AI literacy, education and learning design, responsible AI, changing work and skills, AI-enabled professional practice, research methods, evidence analysis and a leadership capstone project. It is inspired in part by the founder's Aspire Leaders programme learning experience; GlobalPath is independent and does not claim Aspire affiliation or endorsement. It includes suggested assessments, a learner portfolio and open resource links.

This is a proposed GlobalPath learning programme, not an accredited master's degree or university qualification. Course delivery, assessment operations and any certificate process require review and validation before being represented as live or accredited.

### GlobalPath Academy — self-paced, AI-supported learning

The Academy programme is designed as a self-paced ten-unit pathway with a proposed lesson-aware AI learning companion, practical assignments, a written capstone, human assessment and a GlobalPath certificate of completion for learners who meet published criteria. Three optional live Zoom masterclasses are proposed: onboarding and orientation; an AI, leadership and research workshop; and a capstone showcase. The learner workspace blueprint describes the planned dashboard, portfolio, community, live events, privacy safeguards and staged implementation. These are product proposals, not claims that the features are already live.

- [Full course curriculum](docs/courses/master-ai-education-future-of-work-research.md)
- [Academy learner experience blueprint](docs/ACADEMY_LEARNER_EXPERIENCE.md)
- [Partner brief](docs/PARTNER_BRIEF.md)

### GlobalPath's proposed signature method: RISE

GlobalPath Academy is developing the **RISE Framework**: Recognise a meaningful challenge, Investigate with evidence, Strengthen capability, Experiment with a solution, and Explain and evaluate impact. It connects leadership, AI literacy, research and practical problem-solving in a learner portfolio and capstone.

- [GlobalPath RISE Framework](docs/RISE_FRAMEWORK.md)

RISE is a proposed working framework. Its distinctiveness, name clearance and learning outcomes still need independent comparison, review and pilot evidence.
