package foss.pragmaticlogic.app.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import foss.pragmaticlogic.app.core.engine.SessionEngine
import foss.pragmaticlogic.app.core.engine.VennLogicEngine
import foss.pragmaticlogic.app.core.model.SyllogismCheckResult
import foss.pragmaticlogic.app.core.model.VennRegion2
import foss.pragmaticlogic.app.core.model.VennState2
import foss.pragmaticlogic.app.data.content.LogicCatalog
import foss.pragmaticlogic.app.data.content.LogicQuestion
import foss.pragmaticlogic.app.data.content.LogicQuestionBank
import foss.pragmaticlogic.app.data.local.LocalPrefsStore
import foss.pragmaticlogic.app.data.local.ThemeMode
import foss.pragmaticlogic.app.data.font.FontImportResult
import foss.pragmaticlogic.app.data.font.FontStorageManager
import foss.pragmaticlogic.app.data.prefs.AppearancePreferences
import foss.pragmaticlogic.app.ui.components.AppearanceControlsSection
import foss.pragmaticlogic.app.ui.state.FontSelection
import foss.pragmaticlogic.app.ui.theme.PragmaticLogicTheme
import foss.pragmaticlogic.app.ui.components.ChoiceShineButton
import foss.pragmaticlogic.app.ui.components.OriginalDrillPanel
import foss.pragmaticlogic.app.ui.components.Venn2DiagramCanvas
import foss.pragmaticlogic.app.ui.components.Venn3DiagramCanvas

private enum class Route(val label: String) {
    HOME("Home"),
    DRILL("Drill"),
    SETTINGS("Settings"),
    ABOUT("About")
}

@Composable
fun PragmaticLogicApp(store: LocalPrefsStore) {
    var route by remember { mutableStateOf(Route.HOME) }
    var themeMode by remember { mutableStateOf(store.loadThemeMode()) }
    var fontPreset by remember { mutableStateOf(store.loadFontPreset()) }

    val dark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

        val appCtx = androidx.compose.ui.platform.LocalContext.current
    val appearancePrefs = remember(appCtx) { AppearancePreferences(appCtx) }
    val fontStorage = remember(appCtx) { FontStorageManager(appCtx) }
    val appearance by remember(appearancePrefs) {
        if (LiveAppearanceHolder.state == null) {
            LiveAppearanceHolder.state = appearancePrefs.load()
        }
        androidx.compose.runtime.derivedStateOf { LiveAppearanceHolder.state!! }
    }

    PragmaticLogicTheme(appearance = appearance, fontStorage = fontStorage) {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    Route.entries.forEach { dest ->
                        NavigationBarItem(
                            selected = route == dest,
                            onClick = { route = dest },
                            label = { Text(dest.label) },
                            icon = {}
                        )
                    }
                }
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (route) {
                    Route.HOME -> HomeScreen(store) { route = Route.DRILL }
                    Route.DRILL -> DrillScreen(store)
                    Route.SETTINGS -> SettingsScreen(
                        themeMode = themeMode,
                        fontPreset = fontPreset,
                        onThemeChange = {
                            themeMode = it
                            store.saveThemeMode(it)
                        },
                        onFontChange = {
                            fontPreset = it
                            store.saveFontPreset(it)
                        }
                    )
                    Route.ABOUT -> AboutScreen()
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(store: LocalPrefsStore, onStartDrill: () -> Unit) {
    val progressMap = remember {
        LogicCatalog.stations.associate { it.number to store.loadProgress(it.number) }
    }
    val plan = remember(progressMap) {
        SessionEngine.buildDailySession(LogicCatalog.stations, progressMap, dayEpoch = 0L)
    }
    Text("Pragmatic Logic", style = MaterialTheme.typography.headlineMedium)
    Text("Daily queue: ${plan.stations.size} stations")
    Button(onClick = onStartDrill) { Text("Start Drill") }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DrillScreen(store: LocalPrefsStore) {
    androidx.compose.foundation.layout.Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).horizontalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
    val bank = remember { LogicQuestionBank.questions }
    val extras = remember { foss.pragmaticlogic.app.data.content.OriginalLogicDrillBank.items }
    val totalCount = extras.size

    var runId by remember { mutableStateOf(0) }
    val history = remember(runId, totalCount) {
        androidx.compose.runtime.mutableStateListOf(kotlin.random.Random.nextInt(totalCount))
    }
    var pos by remember(runId, totalCount) { mutableStateOf(0) }

    // Strictly disjoint maps so rightCount + wrongCount == doneCount <= totalCount always
    val rightSlots = remember(runId, totalCount) {
        androidx.compose.runtime.mutableStateMapOf<Int, Boolean>()
    }
    val wrongSlots = remember(runId, totalCount) {
        androidx.compose.runtime.mutableStateMapOf<Int, Boolean>()
    }
    val scoreBySlot = remember(runId, totalCount) {
        androidx.compose.runtime.mutableStateMapOf<Int, Double>()
    }

    val savedOrderByPos = remember(runId, totalCount) {
        androidx.compose.runtime.mutableStateMapOf<Int, List<Int>>()
    }
    val savedChoiceByPos = remember(runId, totalCount) {
        androidx.compose.runtime.mutableStateMapOf<Int, Int>()
    }
    val savedFeedbackByPos = remember(runId, totalCount) {
        androidx.compose.runtime.mutableStateMapOf<Int, String>()
    }
    val savedAnsweredByPos = remember(runId, totalCount) {
        androidx.compose.runtime.mutableStateMapOf<Int, Boolean>()
    }
    val savedVenn2ByPos = remember(runId, totalCount) {
        androidx.compose.runtime.mutableStateMapOf<Int, foss.pragmaticlogic.app.core.model.VennState2>()
    }

    val doneSlots = (rightSlots.keys + wrongSlots.keys + scoreBySlot.keys).toSet()
    val doneCount = doneSlots.size
    val rightScore = doneSlots.sumOf { s ->
        scoreBySlot[s] ?: if (rightSlots[s] == true) 1.0 else 0.0
    }
    val wrongScore = (doneCount - rightScore).coerceAtLeast(0.0)
    fun fmtPts(v: Double): String = java.math.BigDecimal.valueOf(v)
        .setScale(2, java.math.RoundingMode.HALF_UP)
        .stripTrailingZeros()
        .toPlainString()
    val rightCount = rightSlots.size
    val wrongCount = if (wrongScore > 0.0) maxOf(wrongSlots.size, 1) else 0
    val finished = totalCount > 0 && doneCount == totalCount

    val slot = history[pos]
    val lockedCorrect = rightSlots[slot] == true

    fun markOutcome(slotIdx: Int, passed: Boolean) {
        if (passed) {
            wrongSlots.remove(slotIdx)
            rightSlots[slotIdx] = true
            scoreBySlot[slotIdx] = 1.0
        } else {
            rightSlots.remove(slotIdx)
            wrongSlots[slotIdx] = true
            scoreBySlot.putIfAbsent(slotIdx, 0.0)
        }
    }

    fun goRandomNext() {
        if (pos + 1 < history.size) {
            pos += 1
            return
        }
        val unseen = (0 until totalCount).filter {
            rightSlots[it] != true && wrongSlots[it] != true && it != slot
        }
        val retryMissed = wrongSlots.keys.filter { it != slot }
        val pool = when {
            unseen.isNotEmpty() -> unseen
            retryMissed.isNotEmpty() -> retryMissed
            wrongSlots.containsKey(slot) -> listOf(slot)
            else -> emptyList()
        }
        if (pool.isNotEmpty()) {
            history.add(pool.random())
            pos = history.lastIndex
        }
    }

    Text(
        text = "Right: ${fmtPts(rightScore)}/$totalCount · Wrong: ${fmtPts(wrongScore)}/$totalCount",
        style = MaterialTheme.typography.labelLarge,
    )

    androidx.compose.foundation.layout.Box(
        modifier = Modifier.fillMaxWidth(),
    ) {
        androidx.compose.material3.OutlinedButton(
            onClick = { if (pos > 0) pos -= 1 },
            enabled = pos > 0,
            modifier = Modifier.align(androidx.compose.ui.Alignment.CenterStart),
        ) {
            Text("Previous")
        }
        Card(
            modifier = Modifier.align(androidx.compose.ui.Alignment.Center),
        ) {
            Text(
                text = "$doneCount/$totalCount",
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                style = MaterialTheme.typography.labelLarge,
            )
        }
        if (!finished) {
            Button(
                onClick = { goRandomNext() },
                modifier = Modifier.align(androidx.compose.ui.Alignment.CenterEnd),
            ) {
                Text("Next")
            }
        }
    }

    if (finished) {
        Card(modifier = Modifier.fillMaxWidth()) {
            androidx.compose.foundation.layout.Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Congrats, Now You Can Analyze Human and Linguistical Errors Like Freud, and Can Think Like Aristotle",
                    style = MaterialTheme.typography.titleMedium,
                )
                if (wrongCount > 0) {
                    Text(
                        text = "even the most brilliant and analytical minds made mistakes, to get to where they are at today.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Text(
                    text = "Done: $doneCount/$totalCount · Right: ${fmtPts(rightScore)}/$totalCount · Wrong: ${fmtPts(wrongScore)}/$totalCount",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Button(onClick = { runId += 1 }) {
                    Text("Restart Quiz")
                }
            }
        }
        return
    }

    if (false) {
        val q = bank[slot]
        val venn2 = savedVenn2ByPos[pos] ?: foss.pragmaticlogic.app.core.model.VennState2()
        val selectedOption = savedChoiceByPos[pos]
        val feedback = savedFeedbackByPos[pos]
        val answered = savedAnsweredByPos[pos] == true

        fun record(passed: Boolean, msg: String) {
            if (!answered) {
                savedAnsweredByPos[pos] = true
                markOutcome(slot, passed)
                val cur = store.loadProgress(q.stationNumber)
                store.saveProgress(SessionEngine.recordAttempt(cur, passed, dayEpoch = 0L))
            }
            savedFeedbackByPos[pos] = msg
        }

        Text("${q.part.label} · Station ${q.stationNumber}", style = MaterialTheme.typography.labelLarge)
        Text(q.prompt, style = MaterialTheme.typography.bodyLarge)

        when (q) {
            is LogicQuestion.Shade2Question -> {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        enabled = !lockedCorrect,
                        onClick = {
                            if (!lockedCorrect) {
                                val ok = venn2.shaded == q.expectedShaded
                                record(ok, if (ok) "Correct." else "Check the shaded region inside the circles.")
                            }
                        }
                    ) {
                        Text("Check")
                    }
                    androidx.compose.material3.OutlinedButton(
                        enabled = !lockedCorrect,
                        onClick = {
                            if (!lockedCorrect) {
                                savedVenn2ByPos[pos] = foss.pragmaticlogic.app.core.model.VennState2()
                                savedFeedbackByPos.remove(pos)
                            }
                        }
                    ) {
                        Text("Clear")
                    }
                }
                feedback?.let { Text(it) }
                Venn2DiagramCanvas(
                    state = venn2,
                    onRegionTap = { region: VennRegion2 ->
                        if (!lockedCorrect && region != VennRegion2.OUTSIDE) {
                            val next = if (region in venn2.shaded) venn2.shaded - region else venn2.shaded + region
                            savedVenn2ByPos[pos] = venn2.copy(shaded = next)
                            savedFeedbackByPos.remove(pos)
                        }
                    },
                )
            }

            is LogicQuestion.Syllogism3Question -> {
                val premiseState = remember(q.id) { VennLogicEngine.diagramPremises3(q.premises) }
                val allVerdicts = SyllogismCheckResult.entries
                val order = savedOrderByPos.getOrPut(pos) { allVerdicts.indices.shuffled() }
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    order.forEachIndexed { i, origIdx ->
                        val verdict = allVerdicts[origIdx]
                        ChoiceShineButton(
                            label = verdict.name.replace('_', ' '),
                            selected = selectedOption == i,
                            onClick = {
                                if (!lockedCorrect) {
                                    savedChoiceByPos[pos] = i
                                    val ok = verdict == q.expectedResult
                                    record(ok, if (ok) "Correct." else "Expected: ${q.expectedResult.name.replace('_', ' ')}")
                                }
                            },
                        )
                    }
                }
                feedback?.let { Text(it) }
                Venn3DiagramCanvas(state = premiseState)
            }

            is LogicQuestion.MultipleChoiceQuestion -> {
                val order = savedOrderByPos.getOrPut(pos) { q.choices.indices.shuffled() }
                val opts = order.map { q.choices[it] }
                val rightIdx = order.indexOf(q.correctIndex)
                opts.forEachIndexed { i, label ->
                    ChoiceShineButton(
                        label = label,
                        selected = selectedOption == i,
                        onClick = {
                            if (!lockedCorrect) {
                                savedChoiceByPos[pos] = i
                                val ok = i == rightIdx
                                record(ok, if (ok) "Correct." else "Answer: ${opts[rightIdx]}")
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                feedback?.let { Text(it) }
            }
        }
    } else {
        val item = extras[slot]
        val order = savedOrderByPos.getOrPut(pos) { item.options.indices.shuffled() }
        val opts = order.map { item.options[it] }
        val rightIdx = order.indexOf(item.answerIndex)
        val selected = savedChoiceByPos[pos]
        val feedback = savedFeedbackByPos[pos]
        val answered = savedAnsweredByPos[pos] == true

        Text(item.unit, style = MaterialTheme.typography.labelLarge)
        Text(item.prompt, style = MaterialTheme.typography.bodyLarge)
        foss.pragmaticlogic.app.ui.components.DrillVennAttachment(
            questionId = item.id,
            runId = runId,
            onScore = { pts ->
                val clamped = pts.coerceIn(0.0, 1.0)
                scoreBySlot[slot] = clamped
                if (clamped >= 1.0) {
                    wrongSlots.remove(slot)
                    rightSlots[slot] = true
                } else {
                    rightSlots.remove(slot)
                    wrongSlots[slot] = true
                }
            },
        )
        opts.forEachIndexed { i, label ->
            ChoiceShineButton(
                label = label,
                selected = selected == i,
                onClick = {
                    if (!lockedCorrect) {
                        savedChoiceByPos[pos] = i
                        val ok = i == rightIdx
                        if (!answered) {
                            savedAnsweredByPos[pos] = true
                            markOutcome(slot, ok)
                        }
                        savedFeedbackByPos[pos] = if (ok) {
                            "Correct. ${item.rationale}"
                        } else {
                            "Answer: ${opts[rightIdx]} — ${item.rationale}"
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }
        feedback?.let { Text(it) }
    }
    }
}

@Composable
private fun ReferenceDeckScreen() {
    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        items(LogicCatalog.referenceCards) { card ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("${card.part.label} — ${card.title}", style = MaterialTheme.typography.titleMedium)
                    Text(card.summary)
                    Text("Mnemonic: ${card.mnemonic}")
                    Text("Watch out: ${card.lookAlikeWarning}")
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(
    themeMode: ThemeMode,
    fontPreset: String,
    onThemeChange: (ThemeMode) -> Unit,
    onFontChange: (String) -> Unit
) {
    val appCtx = androidx.compose.ui.platform.LocalContext.current
    val appearancePrefs = remember(appCtx) { AppearancePreferences(appCtx) }
    val fontStorage = remember(appCtx) { FontStorageManager(appCtx) }
    val appearance = LiveAppearanceHolder.state ?: appearancePrefs.load().also { LiveAppearanceHolder.state = it }
    val updateAppearance: (foss.pragmaticlogic.app.ui.state.AppearanceState) -> Unit = { next ->
        LiveAppearanceHolder.state = next
        appearancePrefs.save(next)
    }
    AppearanceControlsSection(
        state = appearance,
        onUpdate = updateAppearance,
        onImportFontUri = { uri ->
            when (val res = fontStorage.importFromUri(uri)) {
                is FontImportResult.Success -> {
                    appearance.customFontFileName?.let { old -> fontStorage.remove(old) }
                    updateAppearance(
                        appearance.copy(
                            fontPreset = FontSelection.CUSTOM,
                            customFontLabel = res.label,
                            customFontFileName = res.fileName,
                            fontError = null,
                        )
                    )
                }
                is FontImportResult.Error -> {
                    updateAppearance(appearance.copy(fontError = res.reason))
                }
            }
        },
        onClearCustomFont = {
            appearance.customFontFileName?.let { old -> fontStorage.remove(old) }
            appearancePrefs.clearCustomFont()
            updateAppearance(
                appearance.copy(
                    fontPreset = FontSelection.DEFAULT,
                    customFontLabel = null,
                    customFontFileName = null,
                    fontError = null,
                )
            )
        },
    )
}

@Composable
private fun AboutScreen() {
    val uriHandler = androidx.compose.ui.platform.LocalUriHandler.current
    androidx.compose.material3.TextButton(
        onClick = { uriHandler.openUri("https://github.com/nick-stupendous/pragmatic-logic") }
    ) {
        Text("nick-stupendous/pragmatic-logic")
    }
    Text("References included:", style = MaterialTheme.typography.titleSmall)
    Text("ZoliQua/Venn-Diagram-Lab")
    Text("Fallacy.in")
    Text("fallacyfiles.org")
}

private object LiveAppearanceHolder {
    var state by mutableStateOf<foss.pragmaticlogic.app.ui.state.AppearanceState?>(null)
}
