package com.robin.tools.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MediumTopAppBar
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.robin.tools.R
import com.robin.tools.core.ui.Dimension
import com.robin.tools.core.ui.EmptyState
import com.robin.tools.core.ui.StudioSectionHeader
import com.robin.tools.history.TaskHistoryViewModel
import com.robin.tools.tool.ToolCategory
import com.robin.tools.tool.ToolEntry
import com.robin.tools.tool.ToolRegistry
import com.robin.tools.ui.theme.ThemeConfig
import com.robin.tools.ui.theme.ThemeMode
import com.robin.tools.ui.theme.ThemeSettingsSheet

private enum class HomeTab {
    TOOLS,
    FAVORITES,
    HISTORY
}

/**
 * Material 3 top-level shell with NavigationBar (Tools / Favorites / History),
 * pill search bar, 2x2 category grid, and in-app theme settings sheet.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    favorites: Set<String>,
    recents: List<String>,
    historyViewModel: TaskHistoryViewModel,
    themeConfig: ThemeConfig,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onCategoryClick: (ToolCategory) -> Unit,
    onToolClick: (ToolEntry) -> Unit,
    onToggleFavorite: (ToolEntry) -> Unit
) {
    var selectedTab by rememberSaveable { mutableStateOf(HomeTab.TOOLS) }
    var showThemeSheet by rememberSaveable { mutableStateOf(false) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val topBarTitle = when (selectedTab) {
        HomeTab.TOOLS -> stringResource(R.string.home_title)
        HomeTab.FAVORITES -> stringResource(R.string.nav_tab_favorites)
        HomeTab.HISTORY -> stringResource(R.string.history_title)
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            MediumTopAppBar(
                title = {
                    Text(
                        text = topBarTitle,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                actions = {
                    IconButton(onClick = { showThemeSheet = true }) {
                        Icon(
                            imageVector = Icons.Default.Palette,
                            contentDescription = stringResource(R.string.theme_settings_button)
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.mediumTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                    actionIconContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            ) {
                NavigationBarItem(
                    selected = selectedTab == HomeTab.TOOLS,
                    onClick = { selectedTab = HomeTab.TOOLS },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == HomeTab.TOOLS) {
                                Icons.Filled.Build
                            } else {
                                Icons.Outlined.Build
                            },
                            contentDescription = null
                        )
                    },
                    label = { Text(stringResource(R.string.nav_tab_tools)) }
                )
                NavigationBarItem(
                    selected = selectedTab == HomeTab.FAVORITES,
                    onClick = { selectedTab = HomeTab.FAVORITES },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == HomeTab.FAVORITES) {
                                Icons.Filled.Star
                            } else {
                                Icons.Outlined.StarBorder
                            },
                            contentDescription = null
                        )
                    },
                    label = { Text(stringResource(R.string.nav_tab_favorites)) }
                )
                NavigationBarItem(
                    selected = selectedTab == HomeTab.HISTORY,
                    onClick = { selectedTab = HomeTab.HISTORY },
                    icon = {
                        Icon(
                            imageVector = if (selectedTab == HomeTab.HISTORY) {
                                Icons.Filled.History
                            } else {
                                Icons.Outlined.History
                            },
                            contentDescription = null
                        )
                    },
                    label = { Text(stringResource(R.string.nav_tab_history)) }
                )
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            HomeTab.TOOLS -> ToolsTabContent(
                innerPadding = innerPadding,
                favorites = favorites,
                recents = recents,
                onCategoryClick = onCategoryClick,
                onToolClick = onToolClick,
                onToggleFavorite = onToggleFavorite
            )
            HomeTab.FAVORITES -> FavoritesTabContent(
                innerPadding = innerPadding,
                favorites = favorites,
                onToolClick = onToolClick,
                onToggleFavorite = onToggleFavorite,
                onBrowseTools = { selectedTab = HomeTab.TOOLS }
            )
            HomeTab.HISTORY -> TaskHistoryContent(
                viewModel = historyViewModel,
                contentPadding = innerPadding
            )
        }
    }

    if (showThemeSheet) {
        ThemeSettingsSheet(
            config = themeConfig,
            onModeChange = onThemeModeChange,
            onDynamicColorChange = onDynamicColorChange,
            onDismiss = { showThemeSheet = false }
        )
    }
}

@Composable
private fun ToolsTabContent(
    innerPadding: PaddingValues,
    favorites: Set<String>,
    recents: List<String>,
    onCategoryClick: (ToolCategory) -> Unit,
    onToolClick: (ToolEntry) -> Unit,
    onToggleFavorite: (ToolEntry) -> Unit
) {
    val context = LocalContext.current
    var query by rememberSaveable { mutableStateOf("") }

    val allTools = ToolRegistry.tools
    val filtered = remember(query, allTools) {
        if (query.isBlank()) {
            emptyList()
        } else {
            allTools.filter { tool ->
                val haystack = buildString {
                    append(context.getString(tool.titleRes))
                    append(' ')
                    append(context.getString(tool.descriptionRes))
                    append(' ')
                    append(tool.keywords.joinToString(" "))
                }
                haystack.contains(query.trim(), ignoreCase = true)
            }
        }
    }
    val recentTools = remember(recents) {
        recents.mapNotNull(ToolRegistry::byId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimension.pageHorizontal, vertical = Dimension.md),
        verticalArrangement = Arrangement.spacedBy(Dimension.lg)
    ) {
        HomeSearchBar(
            query = query,
            onQueryChange = { query = it }
        )

        if (query.isNotBlank()) {
            StudioSectionHeader(title = stringResource(R.string.home_search_results))
            if (filtered.isEmpty()) {
                EmptyState(
                    icon = Icons.Default.Search,
                    title = stringResource(R.string.home_search_empty, query)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(Dimension.sm)) {
                    filtered.forEach { tool ->
                        ToolCard(
                            tool = tool,
                            isFavorite = tool.id in favorites,
                            onToolClick = onToolClick,
                            onToggleFavorite = onToggleFavorite
                        )
                    }
                }
            }
        } else {
            if (recentTools.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(Dimension.sm)) {
                    Text(
                        text = stringResource(R.string.home_section_recent),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    QuickToolRow(
                        tools = recentTools,
                        onToolClick = onToolClick
                    )
                }
            }

            StudioSectionHeader(
                title = stringResource(R.string.home_browse_title),
                description = stringResource(R.string.home_browse_desc)
            )

            CategoryGrid(
                allTools = allTools,
                onCategoryClick = onCategoryClick
            )
        }

        Spacer(Modifier.height(Dimension.lg))
    }
}

@Composable
private fun FavoritesTabContent(
    innerPadding: PaddingValues,
    favorites: Set<String>,
    onToolClick: (ToolEntry) -> Unit,
    onToggleFavorite: (ToolEntry) -> Unit,
    onBrowseTools: () -> Unit
) {
    val favoriteTools = remember(favorites) {
        ToolRegistry.tools.filter { it.id in favorites }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Dimension.pageHorizontal, vertical = Dimension.md),
        verticalArrangement = Arrangement.spacedBy(Dimension.sm)
    ) {
        if (favoriteTools.isEmpty()) {
            EmptyState(
                icon = Icons.Outlined.StarBorder,
                title = stringResource(R.string.favorites_empty_title),
                description = stringResource(R.string.favorites_empty_desc),
                actionLabel = stringResource(R.string.favorites_browse_action),
                onAction = onBrowseTools
            )
        } else {
            favoriteTools.forEach { tool ->
                ToolCard(
                    tool = tool,
                    isFavorite = true,
                    onToolClick = onToolClick,
                    onToggleFavorite = onToggleFavorite
                )
            }
        }
        Spacer(Modifier.height(Dimension.lg))
    }
}

@Composable
private fun HomeSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    TextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        shape = CircleShape,
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        trailingIcon = {
            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = stringResource(R.string.home_search_clear)
                    )
                }
            }
        },
        placeholder = {
            Text(
                text = stringResource(R.string.home_search_hint),
                style = MaterialTheme.typography.bodyLarge
            )
        },
        colors = TextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent
        )
    )
}

@Composable
private fun CategoryGrid(
    allTools: List<ToolEntry>,
    onCategoryClick: (ToolCategory) -> Unit
) {
    val rows = ToolCategory.entries.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(Dimension.md)) {
        rows.forEach { rowCategories ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Dimension.md)
            ) {
                rowCategories.forEach { category ->
                    val count = allTools.count { it.category == category }
                    CategoryGridCard(
                        category = category,
                        toolCount = count,
                        onClick = { onCategoryClick(category) },
                        modifier = Modifier.weight(1f)
                    )
                }
                if (rowCategories.size == 1) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun CategoryGridCard(
    category: ToolCategory,
    toolCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colorScheme = MaterialTheme.colorScheme
    val (iconBg, iconTint) = when (category) {
        ToolCategory.CREATE -> colorScheme.primaryContainer to colorScheme.onPrimaryContainer
        ToolCategory.IMAGE -> colorScheme.secondaryContainer to colorScheme.onSecondaryContainer
        ToolCategory.MEDIA -> colorScheme.tertiaryContainer to colorScheme.onTertiaryContainer
        ToolCategory.UTILITY -> colorScheme.surfaceContainerHighest to colorScheme.onSurface
    }

    Card(
        onClick = onClick,
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surfaceContainerLow,
            contentColor = colorScheme.onSurface
        ),
        border = BorderStroke(1.dp, colorScheme.outlineVariant.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimension.lg),
            verticalArrangement = Arrangement.spacedBy(Dimension.sm)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(iconBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = category.icon,
                        contentDescription = stringResource(category.labelRes),
                        modifier = Modifier.size(24.dp),
                        tint = iconTint
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = colorScheme.surfaceContainerHigh
                ) {
                    Text(
                        text = stringResource(R.string.home_category_tool_count, toolCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = Dimension.sm, vertical = Dimension.xs)
                    )
                }
            }
            Spacer(Modifier.height(Dimension.xxs))
            Text(
                text = stringResource(category.labelRes),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(category.descriptionRes),
                style = MaterialTheme.typography.bodySmall,
                color = colorScheme.onSurfaceVariant,
                minLines = 2,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/** Compact recent-tools strip that keeps the home page focused. */
@Composable
private fun QuickToolRow(
    tools: List<ToolEntry>,
    onToolClick: (ToolEntry) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(Dimension.sm)
    ) {
        tools.forEach { tool ->
            AssistChip(
                onClick = { onToolClick(tool) },
                label = { Text(stringResource(tool.titleRes)) },
                leadingIcon = {
                    Icon(
                        imageVector = tool.icon,
                        contentDescription = null,
                        modifier = Modifier.size(AssistChipDefaults.IconSize)
                    )
                },
                shape = CircleShape
            )
        }
    }
}
