package foss.pragmaticlogic.app.core.engine

import foss.pragmaticlogic.app.core.model.BoundaryArc3
import foss.pragmaticlogic.app.core.model.ExistentialMark2
import foss.pragmaticlogic.app.core.model.ExistentialMark3
import foss.pragmaticlogic.app.core.model.PropositionKind
import foss.pragmaticlogic.app.core.model.SyllogismCheckResult
import foss.pragmaticlogic.app.core.model.VennRegion2
import foss.pragmaticlogic.app.core.model.VennRegion3
import foss.pragmaticlogic.app.core.model.VennState2
import foss.pragmaticlogic.app.core.model.VennState3

enum class SyllogismTerm { S, P, M }

data class CategoricalPremise3(
    val kind: PropositionKind,
    val subject: SyllogismTerm,
    val predicate: SyllogismTerm
)

object VennLogicEngine {

    fun apply2(state: VennState2, kind: PropositionKind): VennState2 = when (kind) {
        PropositionKind.A -> state.copy(shaded = state.shaded + VennRegion2.S_ONLY)
        PropositionKind.E -> state.copy(shaded = state.shaded + VennRegion2.S_AND_P)
        PropositionKind.I ->
            if (VennRegion2.S_AND_P in state.shaded) state
            else state.copy(marks = state.marks + ExistentialMark2.InRegion(VennRegion2.S_AND_P))
        PropositionKind.O ->
            if (VennRegion2.S_ONLY in state.shaded) state
            else state.copy(marks = state.marks + ExistentialMark2.InRegion(VennRegion2.S_ONLY))
    }

    fun diagramPremises3(premises: List<CategoricalPremise3>): VennState3 {
        var shaded = emptySet<VennRegion3>()
        val marks = mutableSetOf<ExistentialMark3>()

        val universals = premises.filter { it.kind == PropositionKind.A || it.kind == PropositionKind.E }
        val particulars = premises.filter { it.kind == PropositionKind.I || it.kind == PropositionKind.O }

        for (p in universals) {
            shaded = shaded + shadeTargets(p)
        }

        marks.removeAll { it is ExistentialMark3.InRegion && it.region in shaded }

        for (p in particulars) {
            val (r1, r2, arc) = particularTargets(p)
            val open1 = r1 !in shaded
            val open2 = r2 !in shaded
            when {
                open1 && open2 -> marks += ExistentialMark3.OnBoundary(arc)
                open1 -> marks += ExistentialMark3.InRegion(r1)
                open2 -> marks += ExistentialMark3.InRegion(r2)
            }
        }

        return VennState3(shaded = shaded, marks = marks)
    }

    fun checkConclusion3(
        premises: List<CategoricalPremise3>,
        conclusion: CategoricalPremise3
    ): SyllogismCheckResult {
        val state = diagramPremises3(premises)
        val allUniversal = premises.all { it.kind == PropositionKind.A || it.kind == PropositionKind.E }
        val particularConclusion = conclusion.kind == PropositionKind.I || conclusion.kind == PropositionKind.O

        if (allUniversal && particularConclusion) {
            return SyllogismCheckResult.EXISTENTIAL_FALLACY
        }

        return when (conclusion.kind) {
            PropositionKind.A, PropositionKind.E ->
                if (state.shaded.containsAll(shadeTargets(conclusion))) {
                    SyllogismCheckResult.VALID
                } else {
                    SyllogismCheckResult.INVALID
                }

            PropositionKind.I, PropositionKind.O -> {
                val (r1, r2, _) = particularTargets(conclusion)
                val forced = state.marks.any {
                    it is ExistentialMark3.InRegion && (it.region == r1 || it.region == r2)
                }
                if (forced) SyllogismCheckResult.VALID else SyllogismCheckResult.INVALID
            }
        }
    }

    private fun shadeTargets(p: CategoricalPremise3): Set<VennRegion3> {
        val pair = p.subject to p.predicate
        return when (p.kind) {
            PropositionKind.A -> when (pair) {
                SyllogismTerm.S to SyllogismTerm.P -> setOf(VennRegion3.S_ONLY, VennRegion3.S_AND_M)
                SyllogismTerm.P to SyllogismTerm.S -> setOf(VennRegion3.P_ONLY, VennRegion3.P_AND_M)
                SyllogismTerm.S to SyllogismTerm.M -> setOf(VennRegion3.S_ONLY, VennRegion3.S_AND_P)
                SyllogismTerm.M to SyllogismTerm.S -> setOf(VennRegion3.M_ONLY, VennRegion3.P_AND_M)
                SyllogismTerm.M to SyllogismTerm.P -> setOf(VennRegion3.M_ONLY, VennRegion3.S_AND_M)
                SyllogismTerm.P to SyllogismTerm.M -> setOf(VennRegion3.P_ONLY, VennRegion3.S_AND_P)
                else -> emptySet()
            }

            PropositionKind.E -> when (pair) {
                SyllogismTerm.S to SyllogismTerm.P,
                SyllogismTerm.P to SyllogismTerm.S -> setOf(VennRegion3.S_AND_P, VennRegion3.S_P_M)

                SyllogismTerm.S to SyllogismTerm.M,
                SyllogismTerm.M to SyllogismTerm.S -> setOf(VennRegion3.S_AND_M, VennRegion3.S_P_M)

                SyllogismTerm.P to SyllogismTerm.M,
                SyllogismTerm.M to SyllogismTerm.P -> setOf(VennRegion3.P_AND_M, VennRegion3.S_P_M)

                else -> emptySet()
            }

            else -> emptySet()
        }
    }

    private data class PairArc(val first: VennRegion3, val second: VennRegion3, val arc: BoundaryArc3)

    private fun particularTargets(p: CategoricalPremise3): PairArc {
        val pair = p.subject to p.predicate
        return when (p.kind) {
            PropositionKind.I -> when (pair) {
                SyllogismTerm.S to SyllogismTerm.M,
                SyllogismTerm.M to SyllogismTerm.S ->
                    PairArc(VennRegion3.S_AND_M, VennRegion3.S_P_M, BoundaryArc3.S_M_ACROSS_P)

                SyllogismTerm.P to SyllogismTerm.M,
                SyllogismTerm.M to SyllogismTerm.P ->
                    PairArc(VennRegion3.P_AND_M, VennRegion3.S_P_M, BoundaryArc3.P_M_ACROSS_S)

                else ->
                    PairArc(VennRegion3.S_AND_P, VennRegion3.S_P_M, BoundaryArc3.S_P_ACROSS_M)
            }

            PropositionKind.O -> when (pair) {
                SyllogismTerm.P to SyllogismTerm.S ->
                    PairArc(VennRegion3.P_ONLY, VennRegion3.P_AND_M, BoundaryArc3.P_ONLY_ACROSS_M)

                else ->
                    PairArc(VennRegion3.S_ONLY, VennRegion3.S_AND_M, BoundaryArc3.S_ONLY_ACROSS_M)
            }

            else -> PairArc(VennRegion3.S_P_M, VennRegion3.S_P_M, BoundaryArc3.S_P_ACROSS_M)
        }
    }
}
