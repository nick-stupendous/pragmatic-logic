package foss.pragmaticlogic.app.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import foss.pragmaticlogic.app.data.content.OriginalLogicDrillBank
import kotlin.random.Random

@Composable
fun OriginalDrillPanel(modifier: Modifier = Modifier) {
    val items = OriginalLogicDrillBank.items
    val history = remember {
        mutableStateListOf(Random.nextInt(items.size))
    }
    var pos by remember { mutableIntStateOf(0) }

    val itemIndex = history[pos]
    val item = items[itemIndex]

    val shuffled = remember(pos, item.id) {
        val order = item.options.indices.shuffled()
        Pair(order.map { item.options[it] }, order.indexOf(item.answerIndex))
    }
    val options = shuffled.first
    val correctIndex = shuffled.second

    var selected by remember(pos, item.id) { mutableStateOf<Int?>(null) }
    var submitted by remember(pos, item.id) { mutableStateOf(false) }

    fun goRandomNext() {
        if (pos + 1 < history.size) {
            pos += 1
            return
        }
        val recent = history.toSet()
        val remaining = items.indices.filter { it !in recent }
        val pool = if (remaining.isNotEmpty()) remaining else items.indices.filter { it != itemIndex }
        val nextIdx = if (pool.isNotEmpty()) pool.random() else itemIndex
        history.add(nextIdx)
        pos = history.lastIndex
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedButton(
                onClick = { if (pos > 0) pos -= 1 },
                enabled = pos > 0,
            ) {
                Text("Previous")
            }
            Text(
                text = item.unit,
                style = MaterialTheme.typography.labelLarge,
            )
            Button(onClick = { goRandomNext() }) {
                Text("Next")
            }
        }

        Text(
            text = item.prompt,
            style = MaterialTheme.typography.bodyLarge,
        )

        options.forEachIndexed { optIdx, label ->
            ChoiceShineButton(
                label = label,
                selected = selected == optIdx,
                onClick = {
                    if (!submitted) {
                        selected = optIdx
                    }
                },
                modifier = Modifier.fillMaxWidth(),
            )
        }

        if (!submitted) {
            Button(
                onClick = {
                    if (selected != null) {
                        submitted = true
                    }
                },
                enabled = selected != null,
            ) {
                Text("Check")
            }
        } else if (selected != null) {
            val isCorrect = selected == correctIndex
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = if (isCorrect) {
                            "Correct"
                        } else {
                            "Answer: ${options[correctIndex]}"
                        },
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = item.rationale,
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
            }
            Button(onClick = { goRandomNext() }) {
                Text("Next Question")
            }
        }
    }
}
