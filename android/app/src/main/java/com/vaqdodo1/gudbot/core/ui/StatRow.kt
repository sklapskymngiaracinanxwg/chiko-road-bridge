package com.vaqdodo1.gudbot.core.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun StatRow(
    entries: List<StatEntry>,
    modifier: Modifier = Modifier,
    valueSize: Int = 22
) {
    if (entries.size < 2) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        for (entry in entries) {
            StatCard(
                entry = entry,
                valueSize = valueSize,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
