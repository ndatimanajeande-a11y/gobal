package com.example.data

data class QuestChallenge(
    val id: String,
    val title: String,
    val scenario: String,
    val options: List<String>,
    val correctIndex: Int,
    val points: Int,
    val explanation: String
)

data class HiddenSecret(
    val id: String,
    val title: String,
    val hint: String,
    val locationTag: String,
    val rewardPoints: Int,
    val insiderTip: String
)

object ScholarQuestData {
    val challenges: List<QuestChallenge> = listOf(
        QuestChallenge(
            id = "sisgp_work_hours",
            title = "Swedish Institute (SISGP) Rule",
            scenario = "You are applying to the SISGP Master's scholarship. How much documented work experience is officially required?",
            options = listOf(
                "No work experience required",
                "Minimum 3,000 documented hours",
                "Minimum 10 years executive experience",
                "Only unpaid volunteer work counts"
            ),
            correctIndex = 1,
            points = 50,
            explanation = "SISGP requires a minimum of 3,000 hours of documented work experience alongside leadership experience and admission via University Admissions."
        ),
        QuestChallenge(
            id = "mcf_portal_strategy",
            title = "Mastercard Foundation Application",
            scenario = "Where do you submit your application for the Mastercard Foundation Scholars Program?",
            options = listOf(
                "A single global Foundation form",
                "Through a paid third-party agency",
                "Directly to an open partner university",
                "By emailing the Foundation CEO"
            ),
            correctIndex = 2,
            points = 50,
            explanation = "The program is administered directly by 60+ partner universities (such as CMU-Africa, Ashesi, UGHE, and Cambridge)—never through paid agencies."
        ),
        QuestChallenge(
            id = "scam_verification",
            title = "Spotting Scholarship Fraud",
            scenario = "A website guarantees a full scholarship if you pay a \$250 'visa confirmation fee' today. What is the correct choice?",
            options = listOf(
                "Pay quickly before the slot closes",
                "Cross-check the official .edu/.gov/.org source and decline",
                "Send your passport scan via social media",
                "Share your bank PIN for deposit verification"
            ),
            correctIndex = 1,
            points = 75,
            explanation = "Legitimate full scholarships never guarantee selection for a fee. Always verify deadlines, rules, and URLs directly on the official provider portal."
        ),
        QuestChallenge(
            id = "chevening_return",
            title = "Chevening Commitment",
            scenario = "What post-study commitment must every Chevening Scholar agree to after finishing a one-year UK Master's?",
            options = listOf(
                "Work in London for 5 years",
                "Return to their home country for at least 2 years",
                "Repay 50% of the tuition grant",
                "Complete a second Master's in the EU"
            ),
            correctIndex = 1,
            points = 50,
            explanation = "Chevening requires scholars to return to their home country for a minimum of two years after the award ends, plus 2,800 hours of prior work experience."
        ),
        QuestChallenge(
            id = "eth_esop_proposal",
            title = "ETH Zurich ESOP Dossier",
            scenario = "Beyond being in the top 10% of your Bachelor's cohort, which key document is required for ETH Zurich's ESOP scholarship?",
            options = listOf(
                "A signed lease in Zurich",
                "A Master's thesis pre-proposal",
                "A notarized family bank balance of CHF 50,000",
                "A GMAT score above 760"
            ),
            correctIndex = 1,
            points = 75,
            explanation = "ETH Zurich ESOP applicants must apply during the first Master's window (Nov 1–30) and submit an independent Master's thesis pre-proposal."
        )
    )

    val secrets: List<HiddenSecret> = listOf(
        HiddenSecret(
            id = "secret_golden_compass",
            title = "The Golden Compass Seal",
            hint = "Inspect the gleaming compass emblem on the Dashboard hero banner.",
            locationTag = "HOME",
            rewardPoints = 100,
            insiderTip = "Insider Secret: Many fully funded programs open 9–12 months before classes begin—drafting essays during closed cycles gives you a massive head start."
        ),
        HiddenSecret(
            id = "secret_verified_badge",
            title = "The Auditor's Stamp",
            hint = "Look closely at the Verification Standard card in Application Guidance.",
            locationTag = "RESOURCES",
            rewardPoints = 100,
            insiderTip = "Insider Secret: Always save a dated PDF snapshot of the official eligibility page the week you submit, in case consortium rules update mid-cycle."
        ),
        HiddenSecret(
            id = "secret_quest_vault",
            title = "The Hidden Meridian Star",
            hint = "Find the subtle star seal tucked in the Scholar Quest footer note.",
            locationTag = "QUEST",
            rewardPoints = 100,
            insiderTip = "Insider Secret: Strong motivation letters connect a specific measurable impact from your past to a named course module, lab, or policy goal at the host university."
        )
    )
}
