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
    val statusOptions: List<String>,
    val correctStatus: String,
    val note: String,
)

private data class Expected3(
    val shaded: Set<VennRegion3> = emptySet(),
    val xBoundaries: Set<BoundaryArc3> = emptySet(),
    val statusOptions: List<String>,
    val correctStatus: String,
    val note: String,
)

private fun scoreVenn(
    diagramMatched: Boolean,
    hasMarks: Boolean,
    verdictCorrect: Boolean,
    wrongMarkKind: Boolean,
): Double {
    val base = when {
        verdictCorrect && diagramMatched -> 1.0
        verdictCorrect -> 0.5
        hasMarks -> 0.25
        else -> 0.0
    }
    val penalty = if (wrongMarkKind) 0.25 else 0.0
    return (base - penalty).coerceAtLeast(0.0)
}

private val twoCircleSpecs = mapOf(
    "q061" to Expected2(
        xRegions = setOf(VennRegion2.S_AND_P),
        statusOptions = listOf("Valid", "Invalid", "Existential"),
        correctStatus = "Existential",
        note = "Place X in S_AND_P to assert at least one shared member.",
    ),
    "q062" to Expected2(
        shaded = setOf(VennRegion2.S_ONLY),
        statusOptions = listOf("Valid", "Invalid", "Existential"),
        correctStatus = "Valid",
        note = "Shade S_ONLY empty for universal affirmative (All S are P).",
    ),
    "q063" to Expected2(
        shaded = setOf(VennRegion2.S_ONLY),
        statusOptions = listOf("Valid", "Invalid", "Existential"),
        correctStatus = "Valid",
        note = "Translate 'Only P are S' to 'All S are P', then shade S_ONLY.",
    ),
    "q064" to Expected2(
        xRegions = setOf(VennRegion2.S_ONLY),
        statusOptions = listOf("Valid", "Invalid", "Existential"),
        correctStatus = "Existential",
        note = "Place X in S_ONLY for particular negative (Some S are not P).",
    ),
    "q065" to Expected2(
        shaded = setOf(VennRegion2.S_AND_P),
        statusOptions = listOf("Valid", "Invalid", "Existential"),
        correctStatus = "Valid",
        note = "Translate 'All S are not P' to 'No S are P', then shade S_AND_P.",
    ),
    "q076" to Expected2(
        shaded = setOf(VennRegion2.S_ONLY),
        statusOptions = listOf("Valid", "Invalid", "Existential"),
        correctStatus = "Existential",
        note = "Shading S_ONLY does not place an X in S_AND_P (invalid existential step on Boolean diagrams).",
    ),
    "q077" to Expected2(
        shaded = setOf(VennRegion2.S_ONLY),
        statusOptions = listOf("Valid", "Invalid", "Existential"),
        correctStatus = "Invalid",
        note = "Shading S_ONLY leaves P_ONLY unshaded, so 'All P are S' fails.",
    ),
    "q078" to Expected2(
        xRegions = setOf(VennRegion2.S_ONLY),
        statusOptions = listOf("Valid", "Invalid", "Existential"),
        correctStatus = "Invalid",
        note = "An X in S_ONLY does not shade S_AND_P empty.",
    ),
    "q079" to Expected2(
        xRegions = setOf(VennRegion2.S_ONLY),
        statusOptions = listOf("Valid", "Invalid", "Existential"),
        correctStatus = "Invalid",
        note = "An X in S_ONLY does not place an X in P_ONLY.",
    ),
    "q080" to Expected2(
        shaded = setOf(VennRegion2.S_AND_P),
        statusOptions = listOf("Valid", "Invalid", "Existential"),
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
        statusOptions = listOf("Valid", "Invalid", "Existential"),
        correctStatus = "Valid",
        note = "Shading leaves S only inside P (AAA-1 / Barbara).",
    ),
    "q104" to Expected3(
        xBoundaries = setOf(
            BoundaryArc3.S_ONLY_ACROSS_M,
            BoundaryArc3.P_M_ACROSS_S,
        ),
        statusOptions = listOf("Valid", "Invalid", "Existential"),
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
        statusOptions = listOf("Valid", "Invalid", "Existential"),
        correctStatus = "Valid",
        note = "Translating P1 to 'All S are M' yields valid AAA-1 shading.",
    ),
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DrillVennAttachment(
    questionId: String,
    modifier: Modifier = Modifier,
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
                text = "Tap a region to cycle: Empty → Shade → X",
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
                    val ok = hasMarks && userShaded == spec2.shaded && userXs == spec2.xRegions
                    diagramMatched = ok
                    diagramFeedback = when {
                        ok -> "Diagram matches (1.0 pt). Now pick Valid / Invalid / Existential below."
                        !hasMarks -> "No shading or X entered (0.5 pt if verdict right, 0.25 pt if wrong). ${spec2.note}"
                        else -> "Adjust shading/X marks (0.5 pt if verdict right, 0.25 pt if wrong): ${spec2.note}"
                    }
                }) {
                    Text("Check Diagram")
                }
                OutlinedButton(onClick = {
                    userShaded = emptySet()
                    userXs = emptySet()
                    diagramMatched = false
                    diagramFeedback = null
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
                text = "Toggle premise shading or boundary X marks, then check diagram and verdict:",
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
                    val ok = hasMarks && userShaded == spec3.shaded && userBounds == spec3.xBoundaries
                    diagramMatched = ok
                    diagramFeedback = when {
                        ok -> "Diagram matches (1.0 pt). Now pick Valid / Invalid / Existential below."
                        !hasMarks -> "No shading or X entered (0.5 pt if verdict right, 0.25 pt if wrong). ${spec3.note}"
                        else -> "Adjust shading/X marks (0.5 pt if verdict right, 0.25 pt if wrong): ${spec3.note}"
                    }
                }) {
                    Text("Check Diagram")
                }
                OutlinedButton(onClick = {
                    userShaded = emptySet()
                    userBounds = emptySet()
                    diagramMatched = false
                    diagramFeedback = null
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
