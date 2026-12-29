package foss.pragmaticlogic.app.core.model

enum class LogicPart(val label: String) {
    PT_1("Pragmatic Logic Pt. I"),
    PT_2("Pragmatic Logic Pt. II"),
    PT_3("Pragmatic Logic Pt. III")
}

enum class DrillKind {
    CATEGORICAL_SHADE_2,
    EXISTENTIAL_MARK_2,
    SYLLOGISM_PREMISES_3,
    FALLACY_SPOT_CHECK
}

data class ReferenceCard(
    val id: String,
    val part: LogicPart,
    val title: String,
    val summary: String,
    val mnemonic: String,
    val lookAlikeWarning: String
)

data class StationSpec(
    val number: Int,
    val part: LogicPart,
    val title: String,
    val focus: String,
    val usesThreeCircleVenn: Boolean = false
)

data class MemoryProgress(
    val stationNumber: Int,
    val attempts: Int = 0,
    val correct: Int = 0,
    val stampUnlocked: Boolean = false,
    val lastReviewedEpochDay: Long = 0L
)
