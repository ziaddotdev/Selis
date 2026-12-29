package com.ziadev.selis.feature.library.search

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ziadev.selis.R
import com.ziadev.selis.AppContainer
import com.ziadev.selis.core.design.component.EmptyState
import com.ziadev.selis.core.design.component.LoadersCard
import com.ziadev.selis.core.design.component.LoadersTopBar
import com.ziadev.selis.core.design.theme.Spacing
import com.ziadev.selis.core.model.PageTextHit
import com.ziadev.selis.core.ocr.normalizeArabic
import kotlinx.coroutines.delay

@Composable
fun SearchScreen(
    container: AppContainer,
    onBack: () -> Unit,
    onOpenDocument: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var debouncedQuery by remember { mutableStateOf("") }

    LaunchedEffect(query) {
        delay(250L)
        debouncedQuery = query.trim()
    }

    val allDocs by container.documentRepository.observeAll().collectAsStateWithLifecycle(emptyList())
    val normalized = remember(debouncedQuery) { normalizeArabic(debouncedQuery) }

    val textHits: List<PageTextHit> by (
        if (normalized.isNotEmpty()) container.searchRepository.searchFts(normalized)
        else kotlinx.coroutines.flow.flowOf(emptyList())
        ).collectAsStateWithLifecycle(emptyList())

    val docMatches = remember(allDocs, normalized) {
        if (normalized.isEmpty()) emptyList()
        else allDocs.filter { normalizeArabic(it.title).contains(normalized) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LoadersTopBar(title = "البحث", onBack = onBack)
        }
    ) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = Spacing.md)
        ) {
            Spacer(Modifier.height(Spacing.sm))
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = MaterialTheme.shapes.large,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(Spacing.md))

            if (debouncedQuery.isEmpty()) {
                EmptyState(
                    icon = Icons.Filled.Search,
                    title = "ابحث بالاسم أو داخل النص",
                    hint = "يتعرف البحث العربي تلقائيًا على اختلاف الهمزات والياء والتاء المربوطة"
                )
            } else if (docMatches.isEmpty() && textHits.isEmpty()) {
                EmptyState(
                    icon = Icons.Outlined.Description,
                    title = "لا توجد نتائج",
                    hint = "جرّب كلمة أخرى أو ابحث في أسماء المستندات"
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(Spacing.xs),
                    contentPadding = PaddingValues(bottom = Spacing.lg)
                ) {
                    if (docMatches.isNotEmpty()) {
                        item {
                            Text("المستندات", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        items(docMatches, key = { "doc_${it.id}" }) { doc ->
                            LoadersCard(onClick = { onOpenDocument(doc.id) }) {
                                Text(doc.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${doc.pageCount} صفحات",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    if (textHits.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(Spacing.xs))
                            Text("داخل النص (OCR)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        items(textHits, key = { "hit_${it.pageId}" }) { hit ->
                            val title = allDocs.find { it.id == hit.documentId }?.title ?: "مستند"
                            LoadersCard(onClick = { onOpenDocument(hit.documentId) }) {
                                Text(title, style = MaterialTheme.typography.titleMedium)
                                Spacer(Modifier.height(Spacing.xxs))
                                Text(
                                    text = hit.text,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
