package foss.pragmaticlogic.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import foss.pragmaticlogic.app.core.model.BoundaryArc3
import foss.pragmaticlogic.app.core.model.ExistentialMark2
import foss.pragmaticlogic.app.core.model.ExistentialMark3
import foss.pragmaticlogic.app.core.model.VennRegion2
import foss.pragmaticlogic.app.core.model.VennRegion3
import foss.pragmaticlogic.app.core.model.VennState2
import foss.pragmaticlogic.app.core.model.VennState3

private data class Expected2(
    val shaded: Set<VennRegion2> = emptySet(),
    val xRegions: Set<VennRegion2> = emptySet(),
    val statusOptions: List<String> = listOf("Valid", "Invalid", "Existential"),
    val correctStatus: String,
    val note: String,
)

private data class Expected3(
    val shaded: Set<VennRegion3> = emptySet(),
    val xBoundaries: Set<BoundaryArc3> = emptySet(),
    val statusOptions: List<String> = listOf("Valid", "Invalid", "Existential"),
    val correctStatus: String,
    val note: String,
)

private data class LockedVennAttempt(
    val diagramChecked: Boolean = false,
    val diagramMatched: Boolean = false,
    val diagramHasMarks: Boolean = false,
    val diagramWrongKind: Boolean = false,
    val diagramFeedback: String? = null,
    val verdictPicked: String? = null,
    val verdictCorrect: Boolean? = null,
    val statusFeedback: String? = null,
    val shaded2: Set<VennRegion2> = emptySet(),
    val xs2: Set<VennRegion2> = emptySet(),
    val shaded3: Set<VennRegion3> = emptySet(),
    val bounds3: Set<BoundaryArc3> = emptySet(),
)

private object VennProgressLedger {
    var activeRunId: Int = -1
    val attempts = mutableStateMapOf<String, LockedVennAttempt>()
    var mcOnlyIds: Set<String> = emptySet()

    fun ensureRun(runId: Int, allVennIds: Collection<String>) {
        if (activeRunId != runId) {
            activeRunId = runId
            attempts.clear()
            mcOnlyIds = allVennIds.shuffled().take(7).toSet()
        }
    }
}

private fun scoreVenn(
    diagramMatched: Boolean,
    hasMarks: Boolean,
    verdictCorrect: Boolean?,
    wrongMarkKind: Boolean,
): Double {
    val base = when {
        verdictCorrect == true && diagramMatched -> 1.0
        verdictCorrect == true -> 0.5
        verdictCorrect == null && diagramMatched -> 1.0
        hasMarks -> 0.25
        else -> 0.0
    }
    val penalty = if (wrongMarkKind) 0.25 else 0.0
    return (base - penalty).coerceAtLeast(0.0)
}

private val twoCircleSpecs = mapOf(
    "q056" to Expected2(xRegions = setOf(VennRegion2.S_AND_P), correctStatus = "Existential", note = "I claim (Some S are P): place X in S_AND_P."),
    "q057" to Expected2(shaded = setOf(VennRegion2.S_ONLY), correctStatus = "Valid", note = "A claim (All S are P): shade S_ONLY empty."),
    "q058" to Expected2(shaded = setOf(VennRegion2.S_AND_P), correctStatus = "Valid", note = "E claim (No S are P): shade S_AND_P empty."),
    "q059" to Expected2(shaded = setOf(VennRegion2.S_ONLY), correctStatus = "Valid", note = "A claim (All S are P): shade S_ONLY empty."),
    "q060" to Expected2(xRegions = setOf(VennRegion2.S_ONLY), correctStatus = "Existential", note = "O claim (Some S are not P): place X in S_ONLY."),
    "q061" to Expected2(xRegions = setOf(VennRegion2.S_AND_P), correctStatus = "Existential", note = "Place X in S_AND_P to assert at least one shared member."),
    "q062" to Expected2(shaded = setOf(VennRegion2.S_ONLY), correctStatus = "Valid", note = "Shade S_ONLY empty for universal affirmative (All S are P)."),
    "q063" to Expected2(shaded = setOf(VennRegion2.S_ONLY), correctStatus = "Valid", note = "Translate 'Only P are S' to 'All S are P', then shade S_ONLY."),
    "q064" to Expected2(xRegions = setOf(VennRegion2.S_ONLY), correctStatus = "Existential", note = "Place X in S_ONLY for particular negative (Some S are not P)."),
    "q065" to Expected2(shaded = setOf(VennRegion2.S_AND_P), correctStatus = "Valid", note = "Translate 'All S are not P' to 'No S are P', then shade S_AND_P."),
    "q066" to Expected2(shaded = setOf(VennRegion2.S_AND_P), correctStatus = "Valid", note = "E conversion swaps terms on shaded S_AND_P."),
    "q067" to Expected2(xRegions = setOf(VennRegion2.S_AND_P), correctStatus = "Existential", note = "I conversion keeps X inside symmetric S_AND_P."),
    "q068" to Expected2(shaded = setOf(VennRegion2.S_AND_P), correctStatus = "Valid", note = "E conversion preserves shaded S_AND_P."),
    "q069" to Expected2(shaded = setOf(VennRegion2.S_AND_P), correctStatus = "Valid", note = "Obverting E shades S_AND_P (All S are non-P)."),
    "q070" to Expected2(shaded = setOf(VennRegion2.S_ONLY), correctStatus = "Valid", note = "Obverting A shades S_ONLY (No S are non-P)."),
    "q071" to Expected2(xRegions = setOf(VennRegion2.S_AND_P), correctStatus = "Existential", note = "Obverting I places X in S_AND_P."),
    "q072" to Expected2(xRegions = setOf(VennRegion2.S_ONLY), correctStatus = "Existential", note = "Obverting O places X in S_ONLY."),
    "q073" to Expected2(xRegions = setOf(VennRegion2.S_ONLY), correctStatus = "Existential", note = "Contraposing O keeps X in S_ONLY."),
    "q074" to Expected2(shaded = setOf(VennRegion2.S_ONLY), correctStatus = "Valid", note = "Contraposing A keeps S_ONLY shaded."),
    "q075" to Expected2(xRegions = setOf(VennRegion2.S_ONLY), correctStatus = "Existential", note = "Contraposing O keeps X in S_ONLY."),
    "q076" to Expected2(shaded = setOf(VennRegion2.S_ONLY), correctStatus = "Existential", note = "Shading S_ONLY does not place an X in S_AND_P (invalid existential step on Boolean diagrams)."),
    "q077" to Expected2(shaded = setOf(VennRegion2.S_ONLY), correctStatus = "Invalid", note = "Shading S_ONLY leaves P_ONLY unshaded, so 'All P are S' fails."),
    "q078" to Expected2(xRegions = setOf(VennRegion2.S_ONLY), correctStatus = "Invalid", note = "An X in S_ONLY does not shade S_AND_P empty."),
    "q079" to Expected2(xRegions = setOf(VennRegion2.S_ONLY), correctStatus = "Invalid", note = "An X in S_ONLY does not place an X in P_ONLY."),
    "q080" to Expected2(shaded = setOf(VennRegion2.S_AND_P), correctStatus = "Valid", note = "Shading S_AND_P is symmetric, so E conversion is valid."),
)

private val threeCircleSpecs = mapOf(
    "q103" to Expected3(
        shaded = setOf(VennRegion3.S_ONLY, VennRegion3.S_AND_P, VennRegion3.M_ONLY, VennRegion3.S_AND_M),
        correctStatus = "Valid",
        note = "Shading leaves S only inside P (AAA-1 / Barbara).",
    ),
    "q104" to Expected3(
        xBoundaries = setOf(BoundaryArc3.S_ONLY_ACROSS_M, BoundaryArc3.P_M_ACROSS_S),
        correctStatus = "Invalid",
        note = "Neither boundary X forces an X inside S outside P.",
    ),
    "q105" to Expected3(
        shaded = setOf(VennRegion3.S_ONLY, VennRegion3.S_AND_P, VennRegion3.M_ONLY, VennRegion3.S_AND_M),
        correctStatus = "Valid",
        note = "Translating P1 to 'All S are M' yields valid AAA-1 shading.",
    ),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DrillVennAttachment(
    questionId: String,
    modifier: Modifier = Modifier,
    runId: Int = 0,
    onScore: (Double) -> Unit = {},
) {
    VennProgressLedger.ensureRun(runId, twoCircleSpecs.keys)
    if (questionId in VennProgressLedger.mcOnlyIds) return
    val saved = VennProgressLedger.attempts[questionId] ?: LockedVennAttempt()

    val spec2 = twoCircleSpecs[questionId]
    if (spec2 != null) {
        val state2 = VennState2(
            shaded = saved.shaded2,
            marks = saved.xs2.map { ExistentialMark2.InRegion(it) }.toSet(),
        )

        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Step 1 — Shade or place X first (locks on first Check). Scoring: 1.0 exact, 0.5 verdict only, 0.25 mark penalty/wrong.",
                style = MaterialTheme.typography.labelMedium,
            )
            if (!saved.diagramChecked) {
                Venn2DiagramCanvas(
                    state = state2,
                    onRegionTap = { region ->
                        if (region != VennRegion2.OUTSIDE) {
                            val nextShaded: Set<VennRegion2>
                            val nextXs: Set<VennRegion2>
                            when {
                                region !in saved.shaded2 && region !in saved.xs2 -> {
                                    nextShaded = saved.shaded2 + region
                                    nextXs = saved.xs2
                                }
                                region in saved.shaded2 -> {
                                    nextShaded = saved.shaded2 - region
                                    nextXs = saved.xs2 + region
                                }
                                else -> {
                                    nextShaded = saved.shaded2
                                    nextXs = saved.xs2 - region
                                }
                            }
                            VennProgressLedger.attempts[questionId] = saved.copy(
                                shaded2 = nextShaded,
                                xs2 = nextXs,
                            )
                        }
                    },
                )
            } else {
                Text(
                    text = "Locked marks — Shade: ${saved.shaded2.joinToString().ifEmpty { "none" }} · X: ${saved.xs2.joinToString().ifEmpty { "none" }}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = !saved.diagramChecked,
                    onClick = {
                        if (!saved.diagramChecked) {
                            val hasMarks = saved.shaded2.isNotEmpty() || saved.xs2.isNotEmpty()
                            val wrongKind = (saved.shaded2 - spec2.shaded).isNotEmpty() || (saved.xs2 - spec2.xRegions).isNotEmpty()
                            val ok = hasMarks && saved.shaded2 == spec2.shaded && saved.xs2 == spec2.xRegions
                            val pts = scoreVenn(
                                diagramMatched = ok,
                                hasMarks = hasMarks,
                                verdictCorrect = saved.verdictCorrect,
                                wrongMarkKind = wrongKind,
                            )
                            val msg = when {
                                ok -> "Diagram locked: matched (1.0 pt). Now pick Valid / Invalid / Existential."
                                wrongKind -> "Diagram locked: extra/wrong shade or X (-0.25 penalty; score: $pts pt). ${spec2.note}"
                                !hasMarks -> "Diagram locked: no shade or X entered (score: $pts pt). ${spec2.note}"
                                else -> "Diagram locked: incomplete diagram (score: $pts pt). ${spec2.note}"
                            }
                            VennProgressLedger.attempts[questionId] = saved.copy(
                                diagramChecked = true,
                                diagramMatched = ok,
                                diagramHasMarks = hasMarks,
                                diagramWrongKind = wrongKind,
                                diagramFeedback = msg,
                            )
                            onScore(pts)
                        }
                    },
                ) {
                    Text(if (saved.diagramChecked) "Locked" else "Check")
                }
                OutlinedButton(
                    enabled = !saved.diagramChecked,
                    onClick = {
                        if (!saved.diagramChecked) {
                            VennProgressLedger.attempts[questionId] = saved.copy(
                                shaded2 = emptySet(),
                                xs2 = emptySet(),
                            )
                        }
                    },
                ) {
                    Text("Clear")
                }
            }
            saved.diagramFeedback?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                spec2.statusOptions.forEach { label ->
                    val picked = saved.verdictPicked == label
                    OutlinedButton(
                        enabled = saved.verdictPicked == null || picked,
                        onClick = {
                            if (saved.verdictPicked == null) {
                                val ok = label == spec2.correctStatus
                                val hasMarks = if (saved.diagramChecked) {
                                    saved.diagramHasMarks
                                } else {
                                    saved.shaded2.isNotEmpty() || saved.xs2.isNotEmpty()
                                }
                                val wrongKind = if (saved.diagramChecked) {
                                    saved.diagramWrongKind
                                } else {
                                    (saved.shaded2 - spec2.shaded).isNotEmpty() || (saved.xs2 - spec2.xRegions).isNotEmpty()
                                }
                                val pts = scoreVenn(
                                    diagramMatched = saved.diagramMatched,
                                    hasMarks = hasMarks,
                                    verdictCorrect = ok,
                                    wrongMarkKind = wrongKind,
                                )
                                val msg = if (ok) {
                                    "$label — Locked (Score: $pts pt). ${spec2.note}"
                                } else {
                                    "Picked $label; expected ${spec2.correctStatus} — Locked (Score: $pts pt). ${spec2.note}"
                                }
                                VennProgressLedger.attempts[questionId] = saved.copy(
                                    verdictPicked = label,
                                    verdictCorrect = ok,
                                    statusFeedback = msg,
                                )
                                onScore(pts)
                            }
                        },
                    ) {
                        Text(if (picked) "$label (Locked)" else label)
                    }
                }
            }
            saved.statusFeedback?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
        return
    }

    val spec3 = threeCircleSpecs[questionId]
    if (spec3 != null) {
        val state3 = VennState3(
            shaded = saved.shaded3,
            marks = saved.bounds3.map { ExistentialMark3.OnBoundary(it) }.toSet(),
        )
        val regions = VennRegion3.entries.filter { it.name != "OUTSIDE" }

        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Step 1 — Toggle premise shading or boundary X first (locks on first Check). Scoring: 1.0 exact, 0.5 verdict only, 0.25 mark penalty/wrong.",
                style = MaterialTheme.typography.labelMedium,
            )
            if (!saved.diagramChecked) {
                Venn3DiagramCanvas(state = state3)
            } else {
                Text(
                    text = "Locked marks — Shade: ${saved.shaded3.joinToString().ifEmpty { "none" }} · X: ${saved.bounds3.joinToString().ifEmpty { "none" }}",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                regions.forEach { r ->
                    val active = r in saved.shaded3
                    OutlinedButton(
                        enabled = !saved.diagramChecked,
                        onClick = {
                            if (!saved.diagramChecked) {
                                val next = if (active) saved.shaded3 - r else saved.shaded3 + r
                                VennProgressLedger.attempts[questionId] = saved.copy(shaded3 = next)
                            }
                        },
                    ) {
                        Text((if (active) "Shade: " else "") + r.name)
                    }
                }
                BoundaryArc3.entries.forEach { b ->
                    val active = b in saved.bounds3
                    OutlinedButton(
                        enabled = !saved.diagramChecked,
                        onClick = {
                            if (!saved.diagramChecked) {
                                val next = if (active) saved.bounds3 - b else saved.bounds3 + b
                                VennProgressLedger.attempts[questionId] = saved.copy(bounds3 = next)
                            }
                        },
                    ) {
                        Text((if (active) "X: " else "+X ") + b.name)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    enabled = !saved.diagramChecked,
                    onClick = {
                        if (!saved.diagramChecked) {
                            val hasMarks = saved.shaded3.isNotEmpty() || saved.bounds3.isNotEmpty()
                            val wrongKind = (saved.shaded3 - spec3.shaded).isNotEmpty() || (saved.bounds3 - spec3.xBoundaries).isNotEmpty()
                            val ok = hasMarks && saved.shaded3 == spec3.shaded && saved.bounds3 == spec3.xBoundaries
                            val pts = scoreVenn(
                                diagramMatched = ok,
                                hasMarks = hasMarks,
                                verdictCorrect = saved.verdictCorrect,
                                wrongMarkKind = wrongKind,
                            )
                            val msg = when {
                                ok -> "Diagram locked: matched (1.0 pt). Now pick Valid / Invalid / Existential."
                                wrongKind -> "Diagram locked: extra/wrong shade or X (-0.25 penalty; score: $pts pt). ${spec3.note}"
                                !hasMarks -> "Diagram locked: no shade or X entered (score: $pts pt). ${spec3.note}"
                                else -> "Diagram locked: incomplete diagram (score: $pts pt). ${spec3.note}"
                            }
                            VennProgressLedger.attempts[questionId] = saved.copy(
                                diagramChecked = true,
                                diagramMatched = ok,
                                diagramHasMarks = hasMarks,
                                diagramWrongKind = wrongKind,
                                diagramFeedback = msg,
                            )
                            onScore(pts)
                        }
                    },
                ) {
                    Text(if (saved.diagramChecked) "Locked" else "Check")
                }
                OutlinedButton(
                    enabled = !saved.diagramChecked,
                    onClick = {
                        if (!saved.diagramChecked) {
                            VennProgressLedger.attempts[questionId] = saved.copy(
                                shaded3 = emptySet(),
                                bounds3 = emptySet(),
                            )
                        }
                    },
                ) {
                    Text("Clear")
                }
            }
            saved.diagramFeedback?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                spec3.statusOptions.forEach { label ->
                    val picked = saved.verdictPicked == label
                    OutlinedButton(
                        enabled = saved.verdictPicked == null || picked,
                        onClick = {
                            if (saved.verdictPicked == null) {
                                val ok = label == spec3.correctStatus
                                val hasMarks = if (saved.diagramChecked) {
                                    saved.diagramHasMarks
                                } else {
                                    saved.shaded3.isNotEmpty() || saved.bounds3.isNotEmpty()
                                }
                                val wrongKind = if (saved.diagramChecked) {
                                    saved.diagramWrongKind
                                } else {
                                    (saved.shaded3 - spec3.shaded).isNotEmpty() || (saved.bounds3 - spec3.xBoundaries).isNotEmpty()
                                }
                                val pts = scoreVenn(
                                    diagramMatched = saved.diagramMatched,
                                    hasMarks = hasMarks,
                                    verdictCorrect = ok,
                                    wrongMarkKind = wrongKind,
                                )
                                val msg = if (ok) {
                                    "$label — Locked (Score: $pts pt). ${spec3.note}"
                                } else {
                                    "Picked $label; expected ${spec3.correctStatus} — Locked (Score: $pts pt). ${spec3.note}"
                                }
                                VennProgressLedger.attempts[questionId] = saved.copy(
                                    verdictPicked = label,
                                    verdictCorrect = ok,
                                    statusFeedback = msg,
                                )
                                onScore(pts)
                            }
                        },
                    ) {
                        Text(if (picked) "$label (Locked)" else label)
                    }
                }
            }
            saved.statusFeedback?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}
