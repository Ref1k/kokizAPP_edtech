package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.DemoSeedData
import com.example.ui.components.AccentTag
import com.example.ui.components.KokizCard
import com.example.ui.theme.KokizThemeTokens
import com.example.viewmodel.KokizUiState

@Composable
fun KutuphaneScreen(
    state: KokizUiState,
    onSearchChanged: (String) -> Unit,
    onSelectTopic: (String?) -> Unit,
    onToggleBookmark: (String) -> Unit
) {
    val colors = KokizThemeTokens.colors
    val query = state.librarySearchQuery.trim()

    val entries = DemoSeedData.libraryEntries.filter { entry ->
        val matchesTopic = state.selectedLibraryTopic == null || entry.topic == state.selectedLibraryTopic
        val matchesQuery = query.isEmpty() ||
            entry.misconceptionName.contains(query, ignoreCase = true) ||
            entry.topic.contains(query, ignoreCase = true) ||
            entry.commonMistake.contains(query, ignoreCase = true) ||
            entry.rootHint.contains(query, ignoreCase = true)
        matchesTopic && matchesQuery
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 640.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Text(
                text = "Kavram Yanılgısı Kütüphanesi",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.inkPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Sık düşülen kavramsal tuzakları, kök ipuçlarını ve hızlı karşı örnekleri incele.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.inkSecondary
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = state.librarySearchQuery,
                onValueChange = onSearchChanged,
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = colors.inkTertiary
                    )
                },
                placeholder = {
                    Text(
                        text = "Yanılgı, konu veya ipucu ara...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.inkTertiary
                    )
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = colors.cyan,
                    unfocusedBorderColor = colors.surfaceOutline,
                    focusedTextColor = colors.inkPrimary,
                    unfocusedTextColor = colors.inkPrimary,
                    cursorColor = colors.cyan
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("library_search_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LibraryTopicChip("Tümü", state.selectedLibraryTopic == null) {
                    onSelectTopic(null)
                }
                DemoSeedData.topics.forEach { topic ->
                    LibraryTopicChip(topic, state.selectedLibraryTopic == topic) {
                        onSelectTopic(topic)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (entries.isEmpty()) {
                KokizCard {
                    Text(
                        text = "Aramanla eşleşen kavram kartı bulunamadı.",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.inkPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Farklı bir anahtar kelime dene veya konu filtresini 'Tümü' yap.",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.inkSecondary
                    )
                }
            } else {
                entries.forEach { entry ->
                    val bookmarked = entry.id in state.bookmarkedLibraryIds
                    KokizCard(
                        borderColor = if (bookmarked) colors.cyan.copy(alpha = 0.45f) else colors.surfaceOutline,
                        modifier = Modifier
                            .padding(bottom = 12.dp)
                            .testTag("library_card_${entry.id}")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AccentTag(
                                text = entry.subject.uppercase(),
                                accentColor = colors.violetBright,
                                containerColor = colors.violetContainer
                            )
                            IconButton(
                                onClick = { onToggleBookmark(entry.id) },
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("bookmark_${entry.id}")
                            ) {
                                Icon(
                                    imageVector = if (bookmarked) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                    contentDescription = if (bookmarked) "Yer imini kaldır" else "Yer imine ekle",
                                    tint = if (bookmarked) colors.amberBright else colors.inkTertiary
                                )
                            }
                        }

                        Text(
                            text = entry.topic,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.cyanBright
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = entry.misconceptionName,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.inkPrimary
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "SIK YAPILAN HATA",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.amberBright
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = entry.commonMistake,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkSecondary
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        HorizontalDivider(color = colors.surfaceOutlineSubtle)
                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = "KÖK İPUCU",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.cyanBright
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = entry.rootHint,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.inkPrimary
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = colors.obsidianIndigo,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, colors.surfaceOutlineSubtle)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "HIZLI KONTROL",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.violetBright
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = entry.quickCheck,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.inkSecondary
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))
        }
    }
}

@Composable
private fun LibraryTopicChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = KokizThemeTokens.colors
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, style = MaterialTheme.typography.labelSmall, maxLines = 1) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = colors.cyanContainer,
            selectedLabelColor = colors.cyanBright,
            containerColor = colors.surfaceCard,
            labelColor = colors.inkSecondary
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = colors.surfaceOutline,
            selectedBorderColor = colors.cyan
        )
    )
}
