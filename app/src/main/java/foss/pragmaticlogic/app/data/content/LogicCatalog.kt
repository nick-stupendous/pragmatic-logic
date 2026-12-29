package foss.pragmaticlogic.app.data.content

import foss.pragmaticlogic.app.core.model.LogicPart
import foss.pragmaticlogic.app.core.model.ReferenceCard
import foss.pragmaticlogic.app.core.model.StationSpec

object LogicCatalog {
    val stations: List<StationSpec> = listOf(
        StationSpec(1, LogicPart.PT_1, "Claims & Framing", "Premise vs. conclusion roles"),
        StationSpec(2, LogicPart.PT_1, "Validity & Strength", "Deductive necessity vs. inductive support"),
        StationSpec(3, LogicPart.PT_2, "Four Categorical Forms", "A, E, I, O truth conditions"),
        StationSpec(4, LogicPart.PT_2, "Two-Circle Shading", "Empty crescents and lenses"),
        StationSpec(5, LogicPart.PT_2, "Immediate Inferences", "Conversion, obversion, contraposition"),
        StationSpec(6, LogicPart.PT_3, "Three-Circle Setup", "M top, S bottom-left, P bottom-right", true),
        StationSpec(7, LogicPart.PT_3, "Universal-First Rule", "Shading both halves before marks", true),
        StationSpec(8, LogicPart.PT_3, "Boundary X Drills", "Ambiguous arcs and push rules", true),
        StationSpec(9, LogicPart.PT_3, "Middle & Term Traps", "Undistributed middle, illicit major/minor", true),
        StationSpec(10, LogicPart.PT_3, "Existential Checks", "Universal premises with particular claims", true)
    )

    val referenceCards: List<ReferenceCard> = listOf(
        ReferenceCard(
            id = "venn-shade-empty",
            part = LogicPart.PT_2,
            title = "Shading = Empty Set",
            summary = "Hatched space means zero members exist in that region.",
            mnemonic = "Hatch = Nothing here",
            lookAlikeWarning = "Do not confuse with elementary-school inclusion shading."
        ),
        ReferenceCard(
            id = "venn-boundary-x",
            part = LogicPart.PT_3,
            title = "X on a Shared Arc",
            summary = "Marks existence across two unshaded halves when neither is ruled out.",
            mnemonic = "Straddle = Unresolved split",
            lookAlikeWarning = "A conclusion needing a strict interior X is not yet forced."
        ),
        ReferenceCard(
            id = "red-herring",
            part = LogicPart.PT_1,
            title = "Red Herring",
            summary = "Introduces an attention-grabbing, off-topic issue to divert from the actual claim.",
            mnemonic = "Bait on the trail",
            lookAlikeWarning = "Check whether the speaker attacks the person (ad hominem) or shifts the subject."
        ),
        ReferenceCard(
            id = "affirming-consequent",
            part = LogicPart.PT_3,
            title = "Affirming the Consequent (Formal)",
            summary = "From 'If P then Q' and 'Q', concludes 'P'.",
            mnemonic = "Backward bridge",
            lookAlikeWarning = "Other causes can still make Q true without P."
        ),
        ReferenceCard(
            id = "denying-antecedent",
            part = LogicPart.PT_3,
            title = "Denying the Antecedent (Formal)",
            summary = "From 'If P then Q' and 'not P', concludes 'not Q'.",
            mnemonic = "Flipping the guard",
            lookAlikeWarning = "Not the same as contraposition ('not Q' -> 'not P')."
        ),
        ReferenceCard(
            id = "equivocation",
            part = LogicPart.PT_3,
            title = "Equivocation",
            summary = "Shifts the meaning of a single word or phrase mid-argument.",
            mnemonic = "One word, two masks",
            lookAlikeWarning = "Compare with amphiboly, where grammar/syntax is what creates two readings."
        ),
        ReferenceCard(
            id = "amphiboly",
            part = LogicPart.PT_3,
            title = "Amphiboly",
            summary = "Relying on ambiguous sentence structure or phrasing to draw a conclusion.",
            mnemonic = "Loose syntax trap",
            lookAlikeWarning = "Compare with equivocation, which hinges on lexical shifts."
        ),
        ReferenceCard(
            id = "composition",
            part = LogicPart.PT_3,
            title = "Composition",
            summary = "Transfers a trait of parts or members to the whole or collection.",
            mnemonic = "Brick -> wall",
            lookAlikeWarning = "Distributive traits (like total weight) can legitimately apply to the whole."
        ),
        ReferenceCard(
            id = "division",
            part = LogicPart.PT_3,
            title = "Division",
            summary = "Transfers a trait of a whole or collection to its individual parts.",
            mnemonic = "Wall -> brick",
            lookAlikeWarning = "Check whether the whole's property is collective or actually shared by each part."
        ),
        ReferenceCard(
            id = "hasty-generalization",
            part = LogicPart.PT_3,
            title = "Hasty Generalization",
            summary = "Draws a broad rule from a tiny, biased, or unrepresentative sample.",
            mnemonic = "Sample too thin",
            lookAlikeWarning = "Opposite direction from sweeping generalization (rule -> edge case)."
        ),
        ReferenceCard(
            id = "sweeping-generalization",
            part = LogicPart.PT_3,
            title = "Sweeping Generalization (Accident)",
            summary = "Forces a general rule onto an atypical case where exceptions matter.",
            mnemonic = "Rule ignores edge case",
            lookAlikeWarning = "Opposite direction from hasty generalization (few cases -> broad rule)."
        ),
        ReferenceCard(
            id = "false-cause",
            part = LogicPart.PT_3,
            title = "False Cause",
            summary = "Assumes causation from correlation, sequence, or coincidence without support.",
            mnemonic = "Next-door != cause",
            lookAlikeWarning = "Separate genuine confounders from pure post-hoc assumptions."
        ),
        ReferenceCard(
            id = "false-dilemma",
            part = LogicPart.PT_3,
            title = "False Dilemma",
            summary = "Presents two options as exhaustive when viable middle grounds exist.",
            mnemonic = "Forced binary",
            lookAlikeWarning = "Genuine contradictions really are mutually exclusive; check the alternatives."
        ),
        ReferenceCard(
            id = "slippery-slope",
            part = LogicPart.PT_3,
            title = "Slippery Slope",
            summary = "Claims a modest step will inevitably trigger extreme outcomes with no mechanism.",
            mnemonic = "Unproven domino chain",
            lookAlikeWarning = "Causal chains with real constraints or incentives are not automatically fallacious."
        ),
        ReferenceCard(
            id = "false-analogy",
            part = LogicPart.PT_3,
            title = "False Analogy",
            summary = "Treats two things as alike in a key respect based on a weak or irrelevant similarity.",
            mnemonic = "Wrong comparison axis",
            lookAlikeWarning = "Test whether the shared trait actually governs the conclusion."
        ),
        ReferenceCard(
            id = "appeal-to-tradition",
            part = LogicPart.PT_3,
            title = "Appeal to Tradition",
            summary = "Argues a claim is right solely because it has been done that way for a long time.",
            mnemonic = "Old != proven",
            lookAlikeWarning = "Longstanding conventions can still have practical reasons—evaluate those separately."
        ),
        ReferenceCard(
            id = "appeal-to-popularity",
            part = LogicPart.PT_3,
            title = "Appeal to Popularity",
            summary = "Treats crowd belief or polls as proof that a claim is true.",
            mnemonic = "Crowd != proof",
            lookAlikeWarning = "Public opinion can be evidence of sentiment, not truth conditions."
        ),
        ReferenceCard(
            id = "appeal-to-authority",
            part = LogicPart.PT_3,
            title = "Appeal to Unqualified Authority",
            summary = "Relies on testimony from someone outside the relevant field or lacking credibility.",
            mnemonic = "Wrong credentials",
            lookAlikeWarning = "Domain experts can still be cited properly when supporting evidence exists."
        ),
        ReferenceCard(
            id = "gamblers-fallacy",
            part = LogicPart.PT_3,
            title = "Gambler's Fallacy",
            summary = "Assumes independent random trials self-correct based on past streaks.",
            mnemonic = "Coins have no memory",
            lookAlikeWarning = "Only applies to independent trials, not biased decks or coupled systems."
        )
    )
}
