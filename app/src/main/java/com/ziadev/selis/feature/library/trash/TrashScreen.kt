package com.ziadev.selis.feature.library.trash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ziadev.selis.R
import com.ziadev.selis.AppContainer
import com.ziadev.selis.core.design.component.EmptyState
import com.ziadev.selis.core.design.component.LoadersCard
import com.ziadev.selis.core.design.component.LoadersTopBar
import com.ziadev.selis.core.design.component.SecondaryButton
import com.ziadev.selis.core.design.component.SelisTextButton
import com.ziadev.selis.core.design.theme.Spacing
import com.ziadev.selis.core.model.Document
import kotlinx.coroutines.launch

@Composable
fun TrashScreen(
    container: AppContainer,
    onBack: () -> Unit
) {
    val scope = rememberCoroutineScope()
    val trashed by container.documentRepository.observeTrash().collectAsStateWithLifecycle(emptyList())
    var confirmPurge by remember { mutableStateOf<Document?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            LoadersTopBar(title = stringResource(R.string.trash_title), onBack = onBack)
        }
    ) { innerPadding ->
        if (trashed.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.DeleteOutline,
                title = stringResource(R.string.trash_empty),
                hint = stringResource(R.string.trash_empty_hint),
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(Spacing.md),
                verticalArrangement = Arrangement.spacedBy(Spacing.sm),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                items(trashed, key = { it.id }) { doc ->
                    LoadersCard {
                        Text(doc.title, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${doc.pageCount} صفحات",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(Spacing.sm))
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.xs)
                        ) {
                            SecondaryButton(
                                text = stringResource(R.string.restore),
                                modifier = Modifier.weight(1f),
                                onClick = { scope.launch { container.documentRepository.restore(doc.id) } }
                            )
                            SelisTextButton(
                                text = stringResource(R.string.delete_forever),
                                isDestructive = true,
                                modifier = Modifier.weight(1f),
                                onClick = { confirmPurge = doc }
                            )
                        }
                    }
                }
            }
        }
    }

    confirmPurge?.let { doc ->
        AlertDialog(
            onDismissRequest = { confirmPurge = null },
            title = { Text(stringResource(R.string.delete_forever)) },
            text = { Text("سيُحذف \"${doc.title}\" وملفاته نهائيًا من الجهاز دون إمكانية الاسترجاع.") },
            confirmButton = {
                SelisTextButton(
                    text = stringResource(R.string.delete_forever),
                    isDestructive = true,
                    onClick = {
                        scope.launch { container.documentRepository.permanentlyDelete(doc.id) }
                        confirmPurge = null
                    }
                )
            },
            dismissButton = {
                SelisTextButton(text = stringResource(R.string.cancel), onClick = { confirmPurge = null })
            }
        )
    }
}
