package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BlockMastery
import com.example.data.PiDigitsProvider
import com.example.ui.components.BrassMeridianRule
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.LocalObservatoryPalette
import kotlinx.coroutines.launch

private enum class CatalogFilter(val label: String) {
    ALL("Tout"),
    MASTERED("Maîtrisés"),
    LEARNING("En cours"),
    LANDMARKS("Repères"),
}

/**
 * Typographic logarithm-table Catalog:
 * Tight, naturally chunked 10-digit rows (`14159  26535`) aligned cleanly on hairline rules.
 * Designed for effortless visual scanning and photographic memorization.
 */
@Composable
fun CatalogScreen(
    blockMastery: Map<Int, BlockMastery>,
    highestBest: Int,
    onPracticeBlock: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = LocalObservatoryPalette.current
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    var filter by remember { mutableStateOf(CatalogFilter.ALL) }
    var hideAll by remember { mutableStateOf(false) }
    val revealedOverrides = remember { mutableStateMapOf<Int, Boolean>() }
    var jumpQuery by remember { mutableStateOf("") }
    var highlightedBlock by remember { mutableStateOf<Int?>(null) }

    val masteredCount = remember(blockMastery) { blockMastery.values.count { it.isMastered } }

    val filteredBlocks = remember(filter, blockMastery) {
        PiDigitsProvider.blocks.filter { block ->
            val mastery = blockMastery[block.blockIndex]
            when (filter) {
                CatalogFilter.ALL -> true
                CatalogFilter.MASTERED -> mastery?.isMastered == true
                CatalogFilter.LEARNING -> mastery?.isMastered != true
                CatalogFilter.LANDMARKS -> block.landmarkNote != null
            }
        }
    }

    fun jumpToPosition() {
        val pos = jumpQuery.trim().toIntOrNull() ?: return
        val clamped = pos.coerceIn(1, PiDigitsProvider.TOTAL_DIGITS)
        val blockIdx = (clamped - 1) / 10
        filter = CatalogFilter.ALL
        highlightedBlock = blockIdx
        scope.launch {
            listState.animateScrollToItem(index = blockIdx.coerceAtLeast(0))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 22.dp)
            .padding(top = 12.dp),
    ) {
        // Editorial Masthead
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Table des décimales", style = MaterialTheme.typography.headlineLarge)
                Text(
                    text = "3,14159…  ·  $masteredCount / 100 dizaines maîtrisées",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(
                onClick = {
                    hideAll = !hideAll
                    revealedOverrides.clear()
                },
                modifier = Modifier.testTag("catalog_hide_all_button"),
            ) {
                Icon(
                    imageVector = if (hideAll) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                    contentDescription = if (hideAll) "Révéler tout" else "Masquer pour réviser",
                    tint = if (hideAll) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Compact underlined Jump-to-# bar + Filters
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = palette.inkMuted,
                modifier = Modifier.size(16.dp),
            )
            BasicTextField(
                value = jumpQuery,
                onValueChange = { if (it.length <= 4) jumpQuery = it.filter(Char::isDigit) },
                singleLine = true,
                textStyle = TextStyle(
                    fontFamily = JetBrainsMono,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Search,
                ),
                keyboardActions = KeyboardActions(onSearch = { jumpToPosition() }),
                decorationBox = { inner ->
                    if (jumpQuery.isEmpty()) {
                        Text(
                            text = "Aller à la position # (1–1000)",
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.inkMuted,
                        )
                    }
                    inner()
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("catalog_jump_input"),
            )
            if (jumpQuery.isNotEmpty()) {
                Text(
                    text = "Aller",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clickable { jumpToPosition() }
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                        .testTag("catalog_jump_button"),
                )
            }
        }
        BrassMeridianRule()

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            CatalogFilter.entries.forEach { item ->
                val selected = filter == item
                Column(
                    modifier = Modifier
                        .clickable { filter = item }
                        .padding(vertical = 4.dp)
                        .testTag("catalog_filter_${item.name.lowercase()}"),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = item.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (selected) MaterialTheme.colorScheme.onBackground
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Box(
                        modifier = Modifier
                            .width(if (selected) 26.dp else 0.dp)
                            .height(1.5.dp)
                            .background(MaterialTheme.colorScheme.primary)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Column header aligned with compact table rows
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "POS",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = palette.inkMuted,
                modifier = Modifier.width(56.dp),
            )
            Text(
                text = "1–5     6–10",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = palette.inkMuted,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = "DRILL",
                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 1.sp),
                color = palette.inkMuted,
            )
        }
        BrassMeridianRule(color = palette.hairlineBrass)

        if (filteredBlocks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (filter == CatalogFilter.MASTERED) "Aucune dizaine maîtrisée pour l'instant."
                    else "Aucun repère dans ce filtre.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 24.dp),
            ) {
                items(filteredBlocks, key = { it.blockIndex }) { block ->
                    val mastery = blockMastery[block.blockIndex]
                    val isMastered = mastery?.isMastered == true
                    val isWithinBest = block.endPosition <= highestBest
                    val isHidden = revealedOverrides[block.blockIndex]?.not() ?: hideAll
                    val isHighlighted = highlightedBlock == block.blockIndex

                    val rowBg = if (isHighlighted) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    else androidx.compose.ui.graphics.Color.Transparent

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(rowBg)
                            .clickable {
                                if (hideAll) {
                                    revealedOverrides[block.blockIndex] = isHidden
                                } else {
                                    onPracticeBlock(block.blockIndex)
                                }
                            }
                            .testTag("catalog_block_${block.blockIndex}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            // Subtle vertical status marker
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(22.dp)
                                    .background(
                                        when {
                                            isMastered -> palette.correct
                                            block.landmarkNote != null -> palette.nasaTeal
                                            isWithinBest -> MaterialTheme.colorScheme.primary
                                            else -> androidx.compose.ui.graphics.Color.Transparent
                                        }
                                    )
                            )
                            Spacer(modifier = Modifier.width(8.dp))

                            // Right-aligned quiet start index
                            Text(
                                text = block.startPosition.toString().padStart(3, '0'),
                                fontFamily = JetBrainsMono,
                                fontSize = 12.sp,
                                color = if (isWithinBest || isMastered) MaterialTheme.colorScheme.primary
                                else palette.inkMuted,
                                modifier = Modifier.width(45.dp),
                            )

                            // TIGHT NATURAL CHUNKS: `14159   26535`
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (isHidden) "•••••" else block.firstHalf,
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 20.sp,
                                    letterSpacing = 0.8.sp,
                                    color = if (isHidden) palette.inkMuted else MaterialTheme.colorScheme.onBackground,
                                )
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(
                                    text = if (isHidden) "•••••" else block.secondHalf,
                                    fontFamily = JetBrainsMono,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 20.sp,
                                    letterSpacing = 0.8.sp,
                                    color = if (isHidden) palette.inkMuted else MaterialTheme.colorScheme.onBackground,
                                )
                            }

                            IconButton(
                                onClick = { onPracticeBlock(block.blockIndex) },
                                modifier = Modifier.testTag("practice_block_btn_${block.blockIndex}"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "S'entraîner sur ${block.rangeLabel}",
                                    tint = if (isMastered) palette.correct else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }

                        if (block.landmarkNote != null) {
                            Text(
                                text = "↳  ${block.landmarkNote}",
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.nasaTeal,
                                modifier = Modifier.padding(start = 56.dp, bottom = 10.dp),
                            )
                        }

                        BrassMeridianRule(color = palette.hairline.copy(alpha = 0.7f))
                    }
                }
            }
        }
    }
}
