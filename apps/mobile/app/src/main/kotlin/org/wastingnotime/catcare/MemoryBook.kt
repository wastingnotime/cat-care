package org.wastingnotime.catcare

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.dp
import java.time.ZoneId

@Composable
internal fun milestoneText(stage: Int) = stringArrayResource(R.array.care_keepsakes)[stage - 1]

internal fun LazyListScope.memoryBook(state: CareSnapshot, zone: ZoneId) {
    item {
        val days = remember(state.history, zone) {
            careDays(state.history.values.asSequence().flatten(), zone).sorted().toList()
        }
        StorybookPanel {
            if (state.cats.isNotEmpty()) {
                StorybookScene(StorybookMoment.CATS, state.cats.first().coat, "album",
                    portraits = state.cats.map { it.coat }) { false }
            }
            Heading(tr(R.string.shared_days))
            if (days.isEmpty()) Text(tr(R.string.first_page))
            careMilestones.indices.reversed().forEach { i ->
                days.getOrNull(careMilestones[i] - 1)?.let { day ->
                    MemoryLine(milestoneText(i + 1), day.toString())
                }
            }
        }
    }
    items(state.cats, key = { it.id }) { cat ->
        val entries = state.history[cat.id].orEmpty()
        val first = remember(entries, zone) { careDays(entries.asSequence(), zone).minOrNull() }
        CareCard {
            CatAvatar(cat.coat, Modifier.size(52.dp), describe = false)
            Heading(cat.name)
            if (cat.birth.isNotBlank()) MemoryLine(tr(R.string.memory_birth), cat.birth)
            if (cat.adoption.isNotBlank()) MemoryLine(tr(R.string.memory_home), cat.adoption)
            if (first != null) MemoryLine(tr(R.string.memory_first), first.toString())
            else if (cat.birth.isBlank() && cat.adoption.isBlank()) Text(tr(R.string.first_page))
        }
    }
}

@Composable
private fun MemoryLine(title: String, date: String) {
    Column(Modifier.semantics(mergeDescendants = true) {}) {
        Text(localDate(date), color = Muted, style = MaterialTheme.typography.labelMedium)
        Text(title, style = MaterialTheme.typography.titleMedium)
    }
}
