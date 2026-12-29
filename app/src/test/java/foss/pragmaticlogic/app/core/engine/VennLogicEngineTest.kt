package foss.pragmaticlogic.app.core.engine

import foss.pragmaticlogic.app.core.model.PropositionKind
import foss.pragmaticlogic.app.core.model.SyllogismCheckResult
import foss.pragmaticlogic.app.core.model.VennRegion3
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VennLogicEngineTest {

    @Test
    fun barbara_is_valid_and_shades_s_regions() {
        val premises = listOf(
            CategoricalPremise3(PropositionKind.A, SyllogismTerm.M, SyllogismTerm.P),
            CategoricalPremise3(PropositionKind.A, SyllogismTerm.S, SyllogismTerm.M)
        )
        val conclusion = CategoricalPremise3(PropositionKind.A, SyllogismTerm.S, SyllogismTerm.P)

        val state = VennLogicEngine.diagramPremises3(premises)
        assertTrue(state.shaded.containsAll(setOf(VennRegion3.S_ONLY, VennRegion3.S_AND_M)))
        assertEquals(
            SyllogismCheckResult.VALID,
            VennLogicEngine.checkConclusion3(premises, conclusion)
        )
    }

    @Test
    fun undistributed_middle_is_invalid() {
        val premises = listOf(
            CategoricalPremise3(PropositionKind.A, SyllogismTerm.P, SyllogismTerm.M),
            CategoricalPremise3(PropositionKind.A, SyllogismTerm.S, SyllogismTerm.M)
        )
        val conclusion = CategoricalPremise3(PropositionKind.A, SyllogismTerm.S, SyllogismTerm.P)

        assertEquals(
            SyllogismCheckResult.INVALID,
            VennLogicEngine.checkConclusion3(premises, conclusion)
        )
    }

    @Test
    fun universal_premises_with_particular_conclusion_triggers_existential_fallacy() {
        val premises = listOf(
            CategoricalPremise3(PropositionKind.A, SyllogismTerm.M, SyllogismTerm.P),
            CategoricalPremise3(PropositionKind.A, SyllogismTerm.M, SyllogismTerm.S)
        )
        val conclusion = CategoricalPremise3(PropositionKind.I, SyllogismTerm.S, SyllogismTerm.P)

        assertEquals(
            SyllogismCheckResult.EXISTENTIAL_FALLACY,
            VennLogicEngine.checkConclusion3(premises, conclusion)
        )
    }
}
