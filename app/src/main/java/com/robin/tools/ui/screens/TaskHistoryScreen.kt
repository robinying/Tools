package com.robin.tools.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.robin.tools.R
import com.robin.tools.core.ui.Dimension
import com.robin.tools.core.ui.EmptyState
import com.robin.tools.core.ui.StudioActionButton
import com.robin.tools.core.ui.StudioActionStyle
import com.robin.tools.core.ui.StudioSurface
import com.robin.tools.core.ui.StudioSurfaceTone
import com.robin.tools.core.ui.ToolsTopAppBar
import com.robin.tools.history.TaskHistoryEntity
import com.robin.tools.history.TaskHistoryViewModel
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskHistoryScreen(
    viewModel: TaskHistoryViewModel,
    onBack: () -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            ToolsTopAppBar(
                title = stringResource(R.string.history_title),
                onBack = onBack,
                backContentDescription = stringResource(R.string.app_back),
                scrollBehavior = scrollBehavior
            )
        }
    ) { innerPadding ->
        TaskHistoryContent(
            viewModel = viewModel,
            contentPadding = innerPadding
        )
    }
}

@Composable
internal fun TaskHistoryContent(
    viewModel: TaskHistoryViewModel,
    contentPadding: PaddingValues = PaddingValues()
) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(contentPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimension.pageHorizontal, vertical = Dimension.md),
        verticalArrangement = Arrangement.spacedBy(Dimension.md)
    ) {
        if (entries.isEmpty()) {
            EmptyState(
                icon = Icons.Default.History,
                title = stringResource(R.string.history_empty_title),
                description = stringResource(R.string.history_empty_desc)
            )
        } else {
            entries.forEach { entry ->
                HistoryCard(
                    entry = entry,
                    onOpen = { openOutput(context, entry.outputUri) },
                    onShare = { shareOutput(context, entry.outputUri) }
                )
            }
            Spacer(Modifier.height(Dimension.xs))
            StudioActionButton(
                label = stringResource(R.string.history_clear),
                onClick = viewModel::clear,
                style = StudioActionStyle.DESTRUCTIVE,
                icon = Icons.Default.DeleteOutline
            )
        }
        Spacer(Modifier.height(Dimension.lg))
    }
}

@Composable
private fun HistoryCard(
    entry: TaskHistoryEntity,
    onOpen: () -> Unit,
    onShare: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    val statusBg = if (entry.isSuccess) {
        colorScheme.primaryContainer
    } else {
        colorScheme.errorContainer
    }
    val statusFg = if (entry.isSuccess) {
        colorScheme.onPrimaryContainer
    } else {
        colorScheme.onErrorContainer
    }

    StudioSurface(tone = StudioSurfaceTone.STANDARD) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(Dimension.sm)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(Dimension.xxs)
            ) {
                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                entry.detail?.takeIf { it.isNotBlank() }?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = formatTime(entry.createdAt),
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = CircleShape,
                color = statusBg
            ) {
                Text(
                    text = stringResource(
                        if (entry.isSuccess) R.string.history_success else R.string.history_failure
                    ),
                    style = MaterialTheme.typography.labelSmall,
                    color = statusFg,
                    modifier = Modifier.padding(horizontal = Dimension.sm, vertical = Dimension.xs)
                )
            }
        }
        if (!entry.outputUri.isNullOrBlank()) {
            Spacer(Modifier.height(Dimension.md))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimension.sm)
            ) {
                StudioActionButton(
                    label = stringResource(R.string.history_open),
                    onClick = onOpen,
                    style = StudioActionStyle.SECONDARY,
                    icon = Icons.Default.OpenInNew,
                    modifier = Modifier.weight(1f)
                )
                StudioActionButton(
                    label = stringResource(R.string.history_share),
                    onClick = onShare,
                    style = StudioActionStyle.SECONDARY,
                    icon = Icons.Default.Share,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

private fun formatTime(epochMillis: Long): String =
    SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(epochMillis))

private fun resolveUri(context: Context, raw: String?): Uri? {
    if (raw.isNullOrBlank()) return null
    return if (raw.startsWith("content://") || raw.startsWith("file://")) {
        Uri.parse(raw)
    } else {
        val file = File(raw)
        if (!file.exists()) return null
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }
}

private fun openOutput(context: Context, raw: String?) {
    val uri = resolveUri(context, raw) ?: return
    val intent = Intent(Intent.ACTION_VIEW).apply {
        setDataAndType(uri, context.contentResolver.getType(uri) ?: "*/*")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching { context.startActivity(intent) }
}

private fun shareOutput(context: Context, raw: String?) {
    val uri = resolveUri(context, raw) ?: return
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = context.contentResolver.getType(uri) ?: "*/*"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching { context.startActivity(Intent.createChooser(intent, null)) }
}
