package foss.pragmaticlogic.app.data.content

import foss.pragmaticlogic.app.core.engine.CategoricalPremise3
import foss.pragmaticlogic.app.core.engine.SyllogismTerm
import foss.pragmaticlogic.app.core.model.DrillKind
import foss.pragmaticlogic.app.core.model.LogicPart
import foss.pragmaticlogic.app.core.model.PropositionKind
import foss.pragmaticlogic.app.core.model.SyllogismCheckResult
import foss.pragmaticlogic.app.core.model.VennRegion2
import foss.pragmaticlogic.app.core.model.VennRegion3

sealed interface LogicQuestion {
    val id: String
    val part: LogicPart
    val stationNumber: Int
    val kind: DrillKind
    val prompt: String
    val hint: String

    data class Shade2Question(
        override val id: String,
        override val part: LogicPart,
        override val stationNumber: Int,
        override val prompt: String,
        val propositionKind: PropositionKind,
        val expectedShaded: Set<VennRegion2>,
        override val hint: String
    ) : LogicQuestion {
        override val kind = DrillKind.CATEGORICAL_SHADE_2
    }

    data class Syllogism3Question(
        override val id: String,
        override val part: LogicPart,
        override val stationNumber: Int,
        override val prompt: String,
        val premises: List<CategoricalPremise3>,
        val conclusion: CategoricalPremise3,
        val expectedResult: SyllogismCheckResult,
        override val hint: String
    ) : LogicQuestion {
        override val kind = DrillKind.SYLLOGISM_PREMISES_3
    }

    data class MultipleChoiceQuestion(
        override val id: String,
        override val part: LogicPart,
        override val stationNumber: Int,
        override val kind: DrillKind,
        override val prompt: String,
        val choices: List<String>,
        val correctIndex: Int,
        override val hint: String
    ) : LogicQuestion
}

object LogicQuestionBank {

    val questions: List<LogicQuestion> = listOf(
        // Pt. I — Roles, framing, and diversion checks
        LogicQuestion.MultipleChoiceQuestion(
            id = "q-pt1-red-herring",
            part = LogicPart.PT_1,
            stationNumber = 1,
            kind = DrillKind.FALLACY_SPOT_CHECK,
            prompt = "A city council is debating transit fares, and a speaker asks: 'Why even talk about bus routes when our rival mayor's cousin owns a bike shop?' Which flaw is this?",
            choices = listOf(
                "Red herring (off-topic diversion)",
                "Affirming the consequent",
                "Composition",
                "Gambler's fallacy"
            ),
            correctIndex = 0,
            hint = "Look for whether the claim shifts away from the issue rather than attacking the person directly."
        ),
        LogicQuestion.MultipleChoiceQuestion(
            id = "q-pt1-indicator",
            part = LogicPart.PT_1,
            stationNumber = 2,
            kind = DrillKind.FALLACY_SPOT_CHECK,
            prompt = "Which word group normally signals the conclusion of an argument?",
            choices = listOf(
                "Therefore, thus, consequently",
                "Since, because, given that",
                "Either, or, unless",
                "If, provided that, on condition"
            ),
            correctIndex = 0,
            hint = "Premise indicators introduce support; conclusion indicators introduce what follows."
        ),

        // Pt. II — Categorical forms, 2-circle shading, and immediate inferences
        LogicQuestion.Shade2Question(
            id = "q-pt2-a-shade",
            part = LogicPart.PT_2,
            stationNumber = 4,
            prompt = "Shade the empty region for an A proposition ('All S are P') on the 2-circle Venn diagram.",
            propositionKind = PropositionKind.A,
            expectedShaded = setOf(VennRegion2.S_ONLY),
            hint = "In 1880 Venn diagrams, shading means empty—no S outside P."
        ),
        LogicQuestion.Shade2Question(
            id = "q-pt2-e-shade",
            part = LogicPart.PT_2,
            stationNumber = 4,
            prompt = "Shade the empty region for an E proposition ('No S are P') on the 2-circle Venn diagram.",
            propositionKind = PropositionKind.E,
            expectedShaded = setOf(VennRegion2.S_AND_P),
            hint = "If no S are P, their overlap must be empty."
        ),
        LogicQuestion.MultipleChoiceQuestion(
            id = "q-pt2-conversion",
            part = LogicPart.PT_2,
            stationNumber = 5,
            kind = DrillKind.FALLACY_SPOT_CHECK,
            prompt = "Which categorical form is validly preserved by simple conversion (swapping S and P without changing quantity/quality)?",
            choices = listOf(
                "E ('No S are P') and I ('Some S are P')",
                "A ('All S are P') and O ('Some S are not P')",
                "A ('All S are P') only",
                "O ('Some S are not P') only"
            ),
            correctIndex = 0,
            hint = "Check A and O with 2-circle shading—swapping terms flips which side is shaded or marked."
        ),

        // Pt. III — 3-circle Venn syllogisms & formal/informal traps
        LogicQuestion.Syllogism3Question(
            id = "q-pt3-barbara",
            part = LogicPart.PT_3,
            stationNumber = 6,
            prompt = "Premises: All M are P; All S are M. Conclusion: All S are P.",
            premises = listOf(
                CategoricalPremise3(PropositionKind.A, SyllogismTerm.M, SyllogismTerm.P),
                CategoricalPremise3(PropositionKind.A, SyllogismTerm.S, SyllogismTerm.M)
            ),
            conclusion = CategoricalPremise3(PropositionKind.A, SyllogismTerm.S, SyllogismTerm.P),
            expectedResult = SyllogismCheckResult.VALID,
            hint = "Shade both universal premises first, then check whether S_ONLY and S_AND_M are shaded."
        ),
        LogicQuestion.Syllogism3Question(
            id = "q-pt3-undistributed-middle",
            part = LogicPart.PT_3,
            stationNumber = 9,
            prompt = "Premises: All P are M; All S are M. Conclusion: All S are P.",
            premises = listOf(
                CategoricalPremise3(PropositionKind.A, SyllogismTerm.P, SyllogismTerm.M),
                CategoricalPremise3(PropositionKind.A, SyllogismTerm.S, SyllogismTerm.M)
            ),
            conclusion = CategoricalPremise3(PropositionKind.A, SyllogismTerm.S, SyllogismTerm.P),
            expectedResult = SyllogismCheckResult.INVALID,
            hint = "Both premises shade into M's outer halves, leaving S_AND_M open."
        ),
        LogicQuestion.MultipleChoiceQuestion(
            id = "q-pt3-equiv-vs-amph",
            part = LogicPart.PT_3,
            stationNumber = 9,
            kind = DrillKind.FALLACY_SPOT_CHECK,
            prompt = "What is the cleanest distinction between equivocation and amphiboly?",
            choices = listOf(
                "Equivocation shifts a word's meaning; amphiboly stems from ambiguous grammar",
                "Equivocation is formal; amphiboly is deductive",
                "Equivocation requires a poll; amphiboly requires a causal chain",
                "There is no difference"
            ),
            correctIndex = 0,
            hint = "Lexical ambiguity vs. syntactic ambiguity."
        )
    )
}
