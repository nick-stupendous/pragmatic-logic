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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
    "q056" to Expected2(
        xRegions = setOf(VennRegion2.S_AND_P),
        correctStatus = "Existential",
        note = "I claim (Some S are P): place X in S_AND_P.",
    ),
    "q057" to Expected2(
        shaded = setOf(VennRegion2.S_ONLY),
        correctStatus = "Valid",
        note = "A claim (All S are P): shade S_ONLY empty.",
    ),
    "q058" to Expected2(
        shaded = setOf(VennRegion2.S_AND_P),
        correctStatus = "Valid",
        note = "E claim (No S are P): shade S_AND_P empty.",
    ),
    "q059" to Expected2(
        shaded = setOf(VennRegion2.S_ONLY),
        correctStatus = "Valid",
        note = "A claim (All S are P): shade S_ONLY empty.",
    ),
    "q060" to Expected2(
        xRegions = setOf(VennRegion2.S_ONLY),
        correctStatus = "Existential",
        note = "O claim (Some S are not P): place X in S_ONLY.",
    ),
    "q061" to Expected2(
        xRegions = setOf(VennRegion2.S_AND_P),
        correctStatus = "Existential",
        note = "Place X in S_AND_P to assert at least one shared member.",
    ),
    "q062" to Expected2(
        shaded = setOf(VennRegion2.S_ONLY),
        correctStatus = "Valid",
        note = "Shade S_ONLY empty for universal affirmative (All S are P).",
    ),
    "q063" to Expected2(
        shaded = setOf(VennRegion2.S_ONLY),
        correctStatus = "Valid",
        note = "Translate 'Only P are S' to 'All S are P', then shade S_ONLY.",
    ),
    "q064" to Expected2(
        xRegions = setOf(VennRegion2.S_ONLY),
        correctStatus = "Existential",
        note = "Place X in S_ONLY for particular negative (Some S are not P).",
    ),
    "q065" to Expected2(
        shaded = setOf(VennRegion2.S_AND_P),
        correctStatus = "Valid",
        note = "Translate 'All S are not P' to 'No S are P', then shade S_AND_P.",
    ),
    "q066" to Expected2(
        shaded = setOf(VennRegion2.S_AND_P),
        correctStatus = "Valid",
        note = "E conversion swaps terms on shaded S_AND_P.",
    ),
    "q067" to Expected2(
        xRegions = setOf(VennRegion2.S_AND_P),
        correctStatus = "Existential",
        note = "I conversion keeps X inside symmetric S_AND_P.",
    ),
    "q068" to Expected2(
        shaded = setOf(VennRegion2.S_AND_P),
        correctStatus = "Valid",
        note = "E conversion preserves shaded S_AND_P.",
    ),
    "q069" to Expected2(
        shaded = setOf(VennRegion2.S_AND_P),
        correctStatus = "Valid",
        note = "Obverting E shades S_AND_P (All S are non-P).",
    ),
    "q070" to Expected2(
        shaded = setOf(VennRegion2.S_ONLY),
        correctStatus = "Valid",
        note = "Obverting A shades S_ONLY (No S are non-P).",
    ),
    "q071" to Expected2(
        xRegions = setOf(VennRegion2.S_AND_P),
        correctStatus = "Existential",
        note = "Obverting I places X in S_AND_P.",
    ),
    "q072" to Expected2(
        xRegions = setOf(VennRegion2.S_ONLY),
        correctStatus = "Existential",
        note = "Obverting O places X in S_ONLY.",
    ),
    "q073" to Expected2(
        xRegions = setOf(VennRegion2.S_ONLY),
        correctStatus = "Existential",
        note = "Contraposing O keeps X in S_ONLY.",
    ),
    "q074" to Expected2(
        shaded = setOf(VennRegion2.S_ONLY),
        correctStatus = "Valid",
        note = "Contraposing A keeps S_ONLY shaded.",
    ),
    "q075" to Expected2(
        xRegions = setOf(VennRegion2.S_ONLY),
        correctStatus = "Existential",
        note = "Contraposing O keeps X in S_ONLY.",
    ),
    "q076" to Expected2(
        shaded = setOf(VennRegion2.S_ONLY),
        correctStatus = "Existential",
        note = "Shading S_ONLY does not place an X in S_AND_P (invalid existential step on Boolean diagrams).",
    ),
    "q077" to Expected2(
        shaded = setOf(VennRegion2.S_ONLY),
        correctStatus = "Invalid",
        note = "Shading S_ONLY leaves P_ONLY unshaded, so 'All P are S' fails.",
    ),
    "q078" to Expected2(
        xRegions = setOf(VennRegion2.S_ONLY),
        correctStatus = "Invalid",
        note = "An X in S_ONLY does not shade S_AND_P empty.",
    ),
    "q079" to Expected2(
        xRegions = setOf(VennRegion2.S_ONLY),
        correctStatus = "Invalid",
        note = "An X in S_ONLY does not place an X in P_ONLY.",
    ),
    "q080" to Expected2(
        shaded = setOf(VennRegion2.S_AND_P),
        correctStatus = "Valid",
        note = "Shading S_AND_P is symmetric, so E conversion is valid.",
    ),
)

private val threeCircleSpecs = mapOf(
    "q103" to Expected3(
        shaded = setOf(
            VennRegion3.S_ONLY,
            VennRegion3.S_AND_P,
            VennRegion3.M_ONLY,
            VennRegion3.S_AND_M,
        ),
        correctStatus = "Valid",
        note = "Shading leaves S only inside P (AAA-1 / Barbara).",
    ),
    "q104" to Expected3(
        xBoundaries = setOf(
            BoundaryArc3.S_ONLY_ACROSS_M,
            BoundaryArc3.P_M_ACROSS_S,
        ),
        correctStatus = "Invalid",
        note = "Neither boundary X forces an X inside S outside P.",
    ),
    "q105" to Expected3(
        shaded = setOf(
            VennRegion3.S_ONLY,
            VennRegion3.S_AND_P,
            VennRegion3.M_ONLY,
            VennRegion3.S_AND_M,
        ),
        correctStatus = "Valid",
        note = "Translating P1 to 'All S are M' yields valid AAA-1 shading.",
    ),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DrillVennAttachment(
    questionId: String,
    modifier: Modifier = Modifier,
    onScore: (Double) -> Unit = {},
) {
    val spec2 = twoCircleSpecs[questionId]
    if (spec2 != null) {
        var userShaded by remember(questionId) { mutableStateOf(emptySet<VennRegion2>()) }
        var userXs by remember(questionId) { mutableStateOf(emptySet<VennRegion2>()) }
        var diagramFeedback by remember(questionId) { mutableStateOf<String?>(null) }
        var statusFeedback by remember(questionId) { mutableStateOf<String?>(null) }
        var diagramMatched by remember(questionId) { mutableStateOf(false) }

        val state2 = VennState2(
            shaded = userShaded,
            marks = userXs.map { ExistentialMark2.InRegion(it) }.toSet(),
        )

        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Step 1 — Shade or place X first (tap region: Empty → Shade → X). Scoring: 1.0 exact, 0.5 verdict only, 0.25 mark penalty/wrong.",
                style = MaterialTheme.typography.labelMedium,
            )
            Venn2DiagramCanvas(
                state = state2,
                onRegionTap = { region ->
                    if (region != VennRegion2.OUTSIDE) {
                        when {
                            region !in userShaded && region !in userXs -> {
                                userShaded = userShaded + region
                            }
                            region in userShaded -> {
                                userShaded = userShaded - region
                                userXs = userXs + region
                            }
                            else -> {
                                userXs = userXs - region
                            }
                        }
                        diagramFeedback = null
                    }
                },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val hasMarks = userShaded.isNotEmpty() || userXs.isNotEmpty()
                    val wrongKind = (userShaded - spec2.shaded).isNotEmpty() || (userXs - spec2.xRegions).isNotEmpty()
                    val ok = hasMarks && userShaded == spec2.shaded && userXs == spec2.xRegions
                    diagramMatched = ok
                    val previewPts = scoreVenn(
                        diagramMatched = ok,
                        hasMarks = hasMarks,
                        verdictCorrect = null,
                        wrongMarkKind = wrongKind,
                    )
                    onScore(previewPts)
                    diagramFeedback = when {
                        ok -> "Diagram matched (1.0 pt). Now pick Valid / Invalid / Existential."
                        wrongKind -> "Extra/wrong shade or X (-0.25 penalty; current diagram score: $previewPts pt, 0.25/0.5 with verdict). ${spec2.note}"
                        !hasMarks -> "No shade or X entered (0.5 pt if verdict right, 0.0 pt if wrong). ${spec2.note}"
                        else -> "Incomplete diagram (current score: $previewPts pt; 0.5 pt if verdict right). ${spec2.note}"
                    }
                }) {
                    Text("Check")
                }
                OutlinedButton(onClick = {
                    userShaded = emptySet()
                    userXs = emptySet()
                    diagramMatched = false
                    diagramFeedback = "Cleared (0.0 pt)."
                    statusFeedback = null
                }) {
                    Text("Clear")
                }
            }
            diagramFeedback?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                spec2.statusOptions.forEach { label ->
                    OutlinedButton(onClick = {
                        val ok = label == spec2.correctStatus
                        val wrongKind = (userShaded - spec2.shaded).isNotEmpty() || (userXs - spec2.xRegions).isNotEmpty()
                        val pts = scoreVenn(
                            diagramMatched = diagramMatched,
                            hasMarks = userShaded.isNotEmpty() || userXs.isNotEmpty(),
                            verdictCorrect = ok,
                            wrongMarkKind = wrongKind,
                        )
                        onScore(pts)
                        statusFeedback = if (ok) {
                            "$label — Correct (Score: $pts pt). ${spec2.note}"
                        } else {
                            "Expected ${spec2.correctStatus} (Score: $pts pt). ${spec2.note}"
                        }
                    }) {
                        Text(label)
                    }
                }
            }
            statusFeedback?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
        return
    }

    val spec3 = threeCircleSpecs[questionId]
    if (spec3 != null) {
        var userShaded by remember(questionId) { mutableStateOf(emptySet<VennRegion3>()) }
        var userBounds by remember(questionId) { mutableStateOf(emptySet<BoundaryArc3>()) }
        var diagramFeedback by remember(questionId) { mutableStateOf<String?>(null) }
        var statusFeedback by remember(questionId) { mutableStateOf<String?>(null) }
        var diagramMatched by remember(questionId) { mutableStateOf(false) }

        val state3 = VennState3(
            shaded = userShaded,
            marks = userBounds.map { ExistentialMark3.OnBoundary(it) }.toSet(),
        )
        val regions = VennRegion3.entries.filter { it.name != "OUTSIDE" }

        Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Step 1 — Toggle premise shading or boundary X first. Scoring: 1.0 exact, 0.5 verdict only, 0.25 mark penalty/wrong.",
                style = MaterialTheme.typography.labelMedium,
            )
            Venn3DiagramCanvas(state = state3)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                regions.forEach { r ->
                    val active = r in userShaded
                    OutlinedButton(onClick = {
                        userShaded = if (active) userShaded - r else userShaded + r
                        diagramFeedback = null
                    }) {
                        Text((if (active) "Shade: " else "") + r.name)
                    }
                }
                BoundaryArc3.entries.forEach { b ->
                    val active = b in userBounds
                    OutlinedButton(onClick = {
                        userBounds = if (active) userBounds - b else userBounds + b
                        diagramFeedback = null
                    }) {
                        Text((if (active) "X: " else "+X ") + b.name)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = {
                    val hasMarks = userShaded.isNotEmpty() || userBounds.isNotEmpty()
                    val wrongKind = (userShaded - spec3.shaded).isNotEmpty() || (userBounds - spec3.xBoundaries).isNotEmpty()
                    val ok = hasMarks && userShaded == spec3.shaded && userBounds == spec3.xBoundaries
                    diagramMatched = ok
                    val previewPts = scoreVenn(
                        diagramMatched = ok,
                        hasMarks = hasMarks,
                        verdictCorrect = null,
                        wrongMarkKind = wrongKind,
                    )
                    onScore(previewPts)
                    diagramFeedback = when {
                        ok -> "Diagram matched (1.0 pt). Now pick Valid / Invalid / Existential."
                        wrongKind -> "Extra/wrong shade or X (-0.25 penalty; current diagram score: $previewPts pt, 0.25/0.5 with verdict). ${spec3.note}"
                        !hasMarks -> "No shade or X entered (0.5 pt if verdict right, 0.0 pt if wrong). ${spec3.note}"
                        else -> "Incomplete diagram (current score: $previewPts pt; 0.5 pt if verdict right). ${spec3.note}"
                    }
                }) {
                    Text("Check")
                }
                OutlinedButton(onClick = {
                    userShaded = emptySet()
                    userBounds = emptySet()
                    diagramMatched = false
                    diagramFeedback = "Cleared (0.0 pt)."
                    statusFeedback = null
                }) {
                    Text("Clear")
                }
            }
            diagramFeedback?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                spec3.statusOptions.forEach { label ->
                    OutlinedButton(onClick = {
                        val ok = label == spec3.correctStatus
                        val wrongKind = (userShaded - spec3.shaded).isNotEmpty() || (userBounds - spec3.xBoundaries).isNotEmpty()
                        val pts = scoreVenn(
                            diagramMatched = diagramMatched,
                            hasMarks = userShaded.isNotEmpty() || userBounds.isNotEmpty(),
                            verdictCorrect = ok,
                            wrongMarkKind = wrongKind,
                        )
                        onScore(pts)
                        statusFeedback = if (ok) {
                            "$label — Correct (Score: $pts pt). ${spec3.note}"
                        } else {
                            "Expected ${spec3.correctStatus} (Score: $pts pt). ${spec3.note}"
                        }
                    }) {
                        Text(label)
                    }
                }
            }
            statusFeedback?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}
