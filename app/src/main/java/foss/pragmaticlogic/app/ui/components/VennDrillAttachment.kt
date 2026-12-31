package foss.pragmaticlogic.app.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import foss.pragmaticlogic.app.core.model.BoundaryArc3
import foss.pragmaticlogic.app.core.model.ExistentialMark2
import foss.pragmaticlogic.app.core.model.ExistentialMark3
import foss.pragmaticlogic.app.core.model.VennState2
import foss.pragmaticlogic.app.core.model.VennState3
import foss.pragmaticlogic.app.core.model.VennRegion2
import foss.pragmaticlogic.app.core.model.VennRegion3

@Composable
fun DrillVennAttachment(
    questionId: String,
    modifier: Modifier = Modifier,
) {
    val twoCircle = when (questionId) {
        "q061" -> VennState2(marks = setOf(ExistentialMark2.InRegion(VennRegion2.S_AND_P)))
        "q062", "q063", "q076", "q077" -> VennState2(shaded = setOf(VennRegion2.S_ONLY))
        "q064", "q078", "q079" -> VennState2(marks = setOf(ExistentialMark2.InRegion(VennRegion2.S_ONLY)))
        "q065", "q080" -> VennState2(shaded = setOf(VennRegion2.S_AND_P))
        else -> null
    }
    if (twoCircle != null) {
        Venn2DiagramCanvas(state = twoCircle, modifier = modifier)
        return
    }

    val threeCircle = when (questionId) {
        // S = track meets, P = high-rated shows, M = lively broadcasts (AAA-1)
        "q103" -> VennState3(
            shaded = setOf(
                VennRegion3.S_ONLY,
                VennRegion3.S_AND_P,
                VennRegion3.M_ONLY,
                VennRegion3.S_AND_M,
            )
        )
        // S = lanes, P = old trails, M = highways (Some S not M; Some M are P)
        "q104" -> VennState3(
            marks = setOf(
                ExistentialMark3.OnBoundary(BoundaryArc3.S_ONLY_ACROSS_M),
                ExistentialMark3.OnBoundary(BoundaryArc3.P_M_ACROSS_S),
            )
        )
        // S = egg-laying vertebrates, P = scaly creatures, M = reptiles (AAA-1 after translating Only M are S -> All S are M)
        "q105" -> VennState3(
            shaded = setOf(
                VennRegion3.S_ONLY,
                VennRegion3.S_AND_P,
                VennRegion3.M_ONLY,
                VennRegion3.S_AND_M,
            )
        )
        else -> null
    }
    if (threeCircle != null) {
        Venn3DiagramCanvas(state = threeCircle, modifier = modifier)
    }
}
