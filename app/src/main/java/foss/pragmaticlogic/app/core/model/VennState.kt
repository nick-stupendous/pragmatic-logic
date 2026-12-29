package foss.pragmaticlogic.app.core.model

enum class PropositionKind { A, E, I, O }

enum class VennRegion2 { S_ONLY, S_AND_P, P_ONLY, OUTSIDE }

enum class VennRegion3 {
    S_ONLY, P_ONLY, M_ONLY,
    S_AND_P, S_AND_M, P_AND_M,
    S_P_M, OUTSIDE
}

enum class BoundaryArc3 {
    S_P_ACROSS_M,
    S_M_ACROSS_P,
    P_M_ACROSS_S,
    S_ONLY_ACROSS_M,
    P_ONLY_ACROSS_M
}

sealed interface ExistentialMark2 {
    data class InRegion(val region: VennRegion2) : ExistentialMark2
}

sealed interface ExistentialMark3 {
    data class InRegion(val region: VennRegion3) : ExistentialMark3
    data class OnBoundary(val arc: BoundaryArc3) : ExistentialMark3
}

data class VennState2(
    val shaded: Set<VennRegion2> = emptySet(),
    val marks: Set<ExistentialMark2> = emptySet()
)

data class VennState3(
    val shaded: Set<VennRegion3> = emptySet(),
    val marks: Set<ExistentialMark3> = emptySet()
)

enum class SyllogismCheckResult {
    VALID,
    INVALID,
    EXISTENTIAL_FALLACY
}
