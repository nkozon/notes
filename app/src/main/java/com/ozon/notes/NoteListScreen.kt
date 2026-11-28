package com.ozon.notes

import com.ozon.notes.RimButton as Button
import com.ozon.notes.RimFloatingActionButton as FloatingActionButton
import com.ozon.notes.RimIconButton as IconButton
import com.ozon.notes.RimSurface as Surface
import com.ozon.notes.RimTextButton as TextButton

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.unit.lerp
import kotlin.math.roundToInt
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.List
import androidx.compose.material.icons.automirrored.rounded.Sort
import androidx.compose.material.icons.automirrored.rounded.ViewSidebar
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.zIndex
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import android.net.Uri
import android.content.Intent
import androidx.compose.ui.graphics.vector.ImageVector
import coil.compose.AsyncImage
import dev.chrisbanes.haze.rememberHazeState
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TooltipIconButton(
    onClick: () -> Unit,
    icon: ImageVector,
    tooltip: String
) {
    TooltipBox(
        positionProvider = TooltipDefaults.rememberTooltipPositionProvider(),
        tooltip = { PlainTooltip { Text(tooltip) } },
        state = rememberTooltipState()
    ) {
        Surface(
            onClick = onClick,
            shape = RoundedCornerShape(percent = 50),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            modifier = Modifier.size(width = 54.dp, height = 38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = tooltip,
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
private fun CollapsedSidePanel(
    selectedTab: MainTab,
    highlightSelectedCategory: Boolean,
    tabs: List<MainTab>,
    isSettingsActive: Boolean,
    onTabSelected: (MainTab) -> Unit,
    onExpand: () -> Unit,
    onSearch: () -> Unit,
    onCreate: () -> Unit,
    onSettingsClick: () -> Unit,
    onCategoryAnchor: ((MainTab, Rect) -> Unit)? = null,
    hiddenCategoryButtons: Set<MainTab> = emptySet(),
    hideSidebarSearch: Boolean = false,
    onSearchAnchor: ((Rect) -> Unit)? = null,
    creationMenu: @Composable () -> Unit = {},
) {
    WithButtonLightRim {
    val inactiveTabColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val settingsContainerColor = if (isSettingsActive) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val settingsContentColor = if (isSettingsActive) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            tabs.forEach { tab ->
                val isSelected = highlightSelectedCategory && !isSettingsActive && tab == selectedTab
                var buttonBounds by remember(tab) { mutableStateOf(Rect.Zero) }
                CircleIconButton(
                    onClick = {
                        onCategoryAnchor?.invoke(tab, buttonBounds)
                        onTabSelected(tab)
                    },
                    modifier = Modifier.onGloballyPositioned { buttonBounds = it.boundsInWindow() }
                        .graphicsLayer { alpha = if (tab in hiddenCategoryButtons) 0f else 1f },
                    icon = tab.getIcon(),
                    contentDescription = tab.getTitle(),
                    shape = if (isSelected) RoundedCornerShape(12.dp) else CircleShape,
                    containerColor = if (isSelected) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        inactiveTabColor
                    },
                    contentColor = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    iconSize = 22.dp
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        var searchBounds by remember { mutableStateOf(Rect.Zero) }
        CircleIconButton(
            onClick = {
                onSearchAnchor?.invoke(searchBounds)
                onSearch()
            },
            modifier = Modifier.onGloballyPositioned { searchBounds = it.boundsInWindow() }
                .graphicsLayer { alpha = if (hideSidebarSearch) 0f else 1f },
            icon = Icons.Rounded.Search,
            contentDescription = "Search",
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.height(6.dp))
        Box {
        CircleIconButton(
            onClick = onCreate,
            icon = Icons.Rounded.Add,
            contentDescription = "Create new item",
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
            creationMenu()
        }

        Spacer(Modifier.height(8.dp))
        HorizontalDivider(
            modifier = Modifier.width(36.dp),
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
        )
        Spacer(Modifier.height(8.dp))

        CircleIconButton(
            onClick = onSettingsClick,
            icon = Icons.Rounded.Settings,
            contentDescription = "Settings",
            shape = if (isSettingsActive) RoundedCornerShape(12.dp) else CircleShape,
            containerColor = settingsContainerColor,
            contentColor = settingsContentColor
        )
    }
    }
}

enum class TabletLibraryAction { BROWSE, SEARCH, CREATE }

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun NoteListScreen(
    notesViewModel: NotesViewModel,
    settingsViewModel: SettingsViewModel,
    activeRoute: DetailRoute? = null,
    onAddClick: (String?) -> Unit,
    onAddDrawingClick: (String?) -> Unit,
    onNoteClick: (String, NoteType) -> Unit,
    onListClick: (String) -> Unit,
    onSettingsClick: () -> Unit,
    isTabletUi: Boolean = false,
    isSidePanelCollapsed: Boolean = false,
    onToggleSidePanelCollapse: (() -> Unit)? = null,
    showAllCategories: Boolean = false,
    categoryPopup: Boolean = false,
    workspaceOverview: Boolean = false,
    highlightSelectedCategory: Boolean = true,
    globalSearch: Boolean = false,
    categoryOverride: MainTab? = null,
    libraryAction: TabletLibraryAction? = null,
    onOpenLibrary: ((TabletLibraryAction) -> Unit)? = null,
    onCategoryAnchor: ((MainTab, Rect) -> Unit)? = null,
    libraryBackdrop: dev.chrisbanes.haze.HazeState? = null,
    hiddenCategoryButtons: Set<MainTab> = emptySet(),
    hideSidebarSearch: Boolean = false,
    onSearchAnchor: ((Rect) -> Unit)? = null,
) {
    val useUnfilteredLibrary = workspaceOverview || (isTabletUi && isSidePanelCollapsed)
    val notes by (if (useUnfilteredLibrary) notesViewModel.overviewNotesState else notesViewModel.notesState).collectAsStateWithLifecycle()
    val noteSortOrder by notesViewModel.noteSortOrder.collectAsStateWithLifecycle()
    val listsSortOrder by notesViewModel.listsSortOrder.collectAsStateWithLifecycle()
    val activeSearchQuery by notesViewModel.searchQuery.collectAsStateWithLifecycle()
    val searchQuery = if (workspaceOverview) "" else activeSearchQuery
    
    val listsWithCounts by (if (useUnfilteredLibrary) notesViewModel.allListsWithCountsState else notesViewModel.listsWithCountsState).collectAsStateWithLifecycle()
    val showEntryCount by settingsViewModel.showEntryCountState.collectAsStateWithLifecycle()
    val showNotesTab by settingsViewModel.showNotesTabState.collectAsStateWithLifecycle()
    val showListsTab by settingsViewModel.showListsTabState.collectAsStateWithLifecycle()
    val hideUncreatedTabs by settingsViewModel.hideUncreatedTabsState.collectAsStateWithLifecycle()
    val showTabLabels by settingsViewModel.showTabLabelsState.collectAsStateWithLifecycle()
    val tabOrder by settingsViewModel.tabOrderState.collectAsStateWithLifecycle()
    val importProgress by notesViewModel.importProgress.collectAsStateWithLifecycle()
    val isDropboxSyncing by notesViewModel.isDropboxSyncing.collectAsStateWithLifecycle()
    val dropboxSyncingItems by notesViewModel.dropboxSyncingItems.collectAsStateWithLifecycle()
    val dropboxAuthState by settingsViewModel.dropboxAuthState.collectAsStateWithLifecycle()
    val dropboxSyncWifiOnly by settingsViewModel.dropboxSyncWifiOnly.collectAsStateWithLifecycle()
    val hasPendingChanges by settingsViewModel.hasPendingChanges.collectAsStateWithLifecycle()
    val mobileDataPrompt by settingsViewModel.mobileDataDownloadPrompt.collectAsStateWithLifecycle()
    val advancedUi by settingsViewModel.advancedUiState.collectAsStateWithLifecycle()
    val headerButtonBackground = if (advancedUi && liquidGlassControlsEnabled()) {
        MaterialTheme.colorScheme.surfaceContainerHigh
    } else Color.Transparent
    val hazeState = rememberHazeState()
    var showHeaderSort by remember { mutableStateOf(false) }
    val sortHeaderMorph = rememberHeaderMorphState(showHeaderSort)

    val lastSelectedTab by settingsViewModel.lastSelectedTabState.collectAsStateWithLifecycle()
    val selectedTab = categoryOverride ?: lastSelectedTab
    val currentSortOrder = if (showAllCategories) noteSortOrder else if (selectedTab == MainTab.TEXT || selectedTab == MainTab.DRAWINGS) noteSortOrder else listsSortOrder
    val availableSortOrders = remember {
        listOf(
            ListSortOrder.ALPHABETICAL, 
            ListSortOrder.REVERSE_ALPHABETICAL,
            ListSortOrder.NEWEST, 
            ListSortOrder.OLDEST
        )
    }
    val onSortOrderSelected: (ListSortOrder) -> Unit = { order ->
        if (showAllCategories) {
            notesViewModel.onEvent(NoteEvent.UpdateNoteSortOrder(order))
            notesViewModel.onEvent(NoteEvent.UpdateListsSortOrder(order))
        } else if (selectedTab == MainTab.TEXT || selectedTab == MainTab.DRAWINGS) {
            notesViewModel.onEvent(NoteEvent.UpdateNoteSortOrder(order))
        } else {
            notesViewModel.onEvent(NoteEvent.UpdateListsSortOrder(order))
        }
    }


    LaunchedEffect(showNotesTab, showListsTab, lastSelectedTab) {
        if (!showNotesTab && showListsTab && (lastSelectedTab == MainTab.TEXT || lastSelectedTab == MainTab.DRAWINGS)) {
            settingsViewModel.onEvent(NoteEvent.UpdateLastSelectedTab(MainTab.CHECKLISTS))
        } else if (showNotesTab && !showListsTab && (lastSelectedTab == MainTab.CHECKLISTS || lastSelectedTab == MainTab.RATINGS || lastSelectedTab == MainTab.UPCOMING)) {
            settingsViewModel.onEvent(NoteEvent.UpdateLastSelectedTab(MainTab.TEXT))
        }
    }

    LaunchedEffect(activeRoute) {
        // Browsing a category must not be overridden by the editor behind the popup.
        if (categoryPopup || onOpenLibrary != null) return@LaunchedEffect
        if (activeRoute is DetailRoute.List && showListsTab) {
            val list = listsWithCounts.find { it.list.id == activeRoute.id }?.list
            if (list?.type == ListType.RATING) settingsViewModel.onEvent(NoteEvent.UpdateLastSelectedTab(MainTab.RATINGS))
            else if (list?.type == ListType.UPCOMING) settingsViewModel.onEvent(NoteEvent.UpdateLastSelectedTab(MainTab.UPCOMING))
            else settingsViewModel.onEvent(NoteEvent.UpdateLastSelectedTab(MainTab.CHECKLISTS))
        } else if ((activeRoute is DetailRoute.Note || activeRoute is DetailRoute.Drawing) && showNotesTab) {
            val note = notes.find { it.id == (activeRoute as? DetailRoute.Note)?.id ?: (activeRoute as? DetailRoute.Drawing)?.id }
            if (note?.type == NoteType.DRAWING) settingsViewModel.onEvent(NoteEvent.UpdateLastSelectedTab(MainTab.DRAWINGS))
            else settingsViewModel.onEvent(NoteEvent.UpdateLastSelectedTab(MainTab.TEXT))
        }
    }

    val context = androidx.compose.ui.platform.LocalContext.current

    val networkState by remember(context) { NetworkHelper.observeNetworkState(context) }.collectAsStateWithLifecycle(
        initialValue = NetworkState(
            isConnected = NetworkHelper.isNetworkConnected(context),
            isWifi = NetworkHelper.isWifiConnected(context),
            isCellular = NetworkHelper.isCellularConnected(context)
        )
    )

    val isSyncActive = isDropboxSyncing
    val isCellularAndWifiOnly = dropboxAuthState.isConnected && dropboxSyncWifiOnly && !networkState.isWifi
    val showMobileDataSyncButton = !isSyncActive && isCellularAndWifiOnly && (hasPendingChanges || dropboxSyncingItems.isNotEmpty())

    var selectedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var showMarginDialog by remember { mutableStateOf(false) }
    var showSyncDetailsDialog by remember { mutableStateOf(false) }
    val syncDetailsMorph = rememberHeaderMorphState(showSyncDetailsDialog)

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri ->
            if (uri != null) {
                try {
                    context.contentResolver.takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (e: Exception) { e.printStackTrace() }
                selectedPdfUri = uri
                showMarginDialog = true
            }
        }
    )

    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val dummyFocusRequester = remember { FocusRequester() }

    var noteToDelete by remember { mutableStateOf<Note?>(null) }
    var listToDelete by remember { mutableStateOf<NoteList?>(null) }
    var listToRename by remember { mutableStateOf<NoteList?>(null) }
    var showCreateListDialog by remember { mutableStateOf(false) }
    var initialListType by remember { mutableStateOf(ListType.CHECKLIST) }
    var showDrawingTypeDialog by remember { mutableStateOf(false) }
    var isSearchActive by remember { mutableStateOf(false) }
    var isCreateMenuOpen by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(libraryAction, if (categoryPopup) selectedTab else null) {
        if (categoryPopup) {
            isSearchActive = libraryAction == TabletLibraryAction.SEARCH
            isCreateMenuOpen = libraryAction == TabletLibraryAction.CREATE
        }
    }
    val menuProgress = animateFloatAsState(
        targetValue = if (isCreateMenuOpen) 1f else 0f,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "menuProgress"
    )

    BackHandler(enabled = isCreateMenuOpen || isSearchActive) {
        if (isCreateMenuOpen) {
            isCreateMenuOpen = false
        } else if (isSearchActive) {
            isSearchActive = false
            notesViewModel.onEvent(NoteEvent.UpdateSearchQuery(""))
            focusManager.clearFocus()
            keyboardController?.hide()
        }
    }

    val gridState = androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState()

    val isAtTop by remember {
        derivedStateOf {
            !gridState.canScrollBackward
        }
    }

    val settingsButtonBackgroundAlpha by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 200),
        label = "settingsButtonBackgroundAlpha"
    )
    val settingsButtonBaseColor = if (activeRoute is DetailRoute.Settings) {
        MaterialTheme.colorScheme.primaryContainer
    } else MaterialTheme.colorScheme.secondaryContainer

    val topAlpha by remember {
        derivedStateOf {
            if (gridState.firstVisibleItemIndex > 0) 1f
            else (gridState.firstVisibleItemScrollOffset / 100f).coerceIn(0f, 1f)
        }
    }

    LaunchedEffect(Unit) {
        focusManager.clearFocus()
        keyboardController?.hide()
    }

    val topPadding = if (isTabletUi && !workspaceOverview) 0.dp else WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    val headerHeight = 64.dp
    val hasContent = notes.isNotEmpty() || listsWithCounts.isNotEmpty()
    val hasTabBar = !categoryPopup && hasContent && !showAllCategories && (showNotesTab || showListsTab)
    val topHeaderHeight = when {
        showAllCategories -> headerHeight
        hasTabBar -> headerHeight + 50.dp + 8.dp
        else -> headerHeight
    }

    val createOptions = remember(showNotesTab, showListsTab, notesViewModel, pdfPickerLauncher) {
        buildList {
            if (showNotesTab) {
                add(CreateOption("Text Note", Icons.Rounded.Description) {
                    isCreateMenuOpen = false
                    onAddClick(notesViewModel.createNewNote())
                })
                add(CreateOption("Drawing", Icons.Rounded.Brush) {
                    isCreateMenuOpen = false
                    showDrawingTypeDialog = true
                })
                add(CreateOption("Import PDF", Icons.Rounded.PictureAsPdf) {
                    isCreateMenuOpen = false
                    pdfPickerLauncher.launch(arrayOf("application/pdf"))
                })
            }
            if (showListsTab) {
                add(CreateOption("Checklist", Icons.AutoMirrored.Rounded.List) {
                    isCreateMenuOpen = false
                    initialListType = ListType.CHECKLIST
                    showCreateListDialog = true
                })
                add(CreateOption("Rating List", Icons.Rounded.Star) {
                    isCreateMenuOpen = false
                    initialListType = ListType.RATING
                    showCreateListDialog = true
                })
                add(CreateOption("Upcoming List", Icons.Rounded.Event) {
                    isCreateMenuOpen = false
                    initialListType = ListType.UPCOMING
                    showCreateListDialog = true
                })
            }
        }
    }

    val visibleMainTabs = remember(
        tabOrder, showNotesTab, showListsTab, hideUncreatedTabs, selectedTab,
        notes, listsWithCounts
    ) {
        if (notes.isEmpty() && listsWithCounts.isEmpty()) emptyList() else tabOrder.filter { tab ->
            when (tab) {
                MainTab.TEXT -> showNotesTab && (!hideUncreatedTabs || notes.any { it.type == NoteType.TEXT } || selectedTab == MainTab.TEXT)
                MainTab.DRAWINGS -> showNotesTab && (!hideUncreatedTabs || notes.any { it.type == NoteType.DRAWING } || selectedTab == MainTab.DRAWINGS)
                MainTab.CHECKLISTS -> showListsTab && (!hideUncreatedTabs || listsWithCounts.any { it.list.type == ListType.CHECKLIST } || selectedTab == MainTab.CHECKLISTS)
                MainTab.RATINGS -> showListsTab && (!hideUncreatedTabs || listsWithCounts.any { it.list.type == ListType.RATING } || selectedTab == MainTab.RATINGS)
                MainTab.UPCOMING -> showListsTab && (!hideUncreatedTabs || listsWithCounts.any { it.list.type == ListType.UPCOMING } || selectedTab == MainTab.UPCOMING)
            }
        }
    }

    CompositionLocalProvider(LocalHazeState provides hazeState) {
        if (isTabletUi && isSidePanelCollapsed) {
            CollapsedSidePanel(
                selectedTab = selectedTab,
                highlightSelectedCategory = highlightSelectedCategory,
                tabs = visibleMainTabs,
                isSettingsActive = activeRoute != null && activeRoute !is DetailRoute.Note && activeRoute !is DetailRoute.Drawing && activeRoute !is DetailRoute.List,
                onTabSelected = {
                    if (onOpenLibrary != null) notesViewModel.onEvent(NoteEvent.UpdateSearchQuery(""))
                    settingsViewModel.onEvent(NoteEvent.UpdateLastSelectedTab(it))
                    if (onCategoryAnchor == null) {
                        if (onOpenLibrary != null) onOpenLibrary(TabletLibraryAction.BROWSE)
                        else onToggleSidePanelCollapse?.invoke()
                    }
                },
                onExpand = { onToggleSidePanelCollapse?.invoke() },
                onSearch = {
                    if (onSearchAnchor == null) {
                        if (onOpenLibrary != null) onOpenLibrary(TabletLibraryAction.SEARCH)
                        else {
                            isSearchActive = true
                            onToggleSidePanelCollapse?.invoke()
                        }
                    }
                },
                onCreate = {
                    if (onOpenLibrary != null) {
                        isCreateMenuOpen = !isCreateMenuOpen
                        onOpenLibrary(TabletLibraryAction.CREATE)
                    }
                    else {
                        isCreateMenuOpen = true
                        onToggleSidePanelCollapse?.invoke()
                    }
                },
                onSettingsClick = onSettingsClick,
                onCategoryAnchor = onCategoryAnchor,
                hiddenCategoryButtons = hiddenCategoryButtons,
                hideSidebarSearch = hideSidebarSearch,
                onSearchAnchor = onSearchAnchor,
                creationMenu = {
                    CompositionLocalProvider(
                        LocalHazeState provides (libraryBackdrop ?: hazeState),
                        LocalAdvancedUiEnabled provides advancedUi,
                    ) {
                        AdvancedUiDropdownMenu(
                            expanded = isCreateMenuOpen,
                            onDismissRequest = { isCreateMenuOpen = false },
                            modifier = Modifier.width(240.dp),
                        ) {
                            createOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option.title) },
                                    leadingIcon = { Icon(option.icon, null) },
                                    onClick = option.onClick,
                                )
                            }
                        }
                    }
                },
            )
        } else {
        @Suppress("UnusedMaterial3ScaffoldPaddingParameter")
        Scaffold(
            containerColor = Color.Transparent,
        floatingActionButton = {
            WithButtonLightRim {
            if (!categoryPopup && !workspaceOverview) {
            val haptics = LocalHapticFeedback.current
            val fabRotation by animateFloatAsState(
                targetValue = if (isCreateMenuOpen) 135f else 0f,
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                label = "fabRotation"
            )
            val fabContainerColor by animateColorAsState(
                targetValue = if (isCreateMenuOpen) {
                    MaterialTheme.colorScheme.surfaceContainerHighest
                } else {
                    MaterialTheme.colorScheme.primaryContainer
                },
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                label = "fabContainerColor"
            )
            val fabContentColor by animateColorAsState(
                targetValue = if (isCreateMenuOpen) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onPrimaryContainer
                },
                animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
                label = "fabContentColor"
            )
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars.union(WindowInsets.ime))
                    .padding(bottom = 6.dp)
                    .zIndex(3f)
            ) {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .then(
                            if (isCreateMenuOpen) {
                                Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    isCreateMenuOpen = false
                                }
                            } else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    val collapsedSearchWidth = if (isTabletUi) {
                        minOf(TabletSearchWidth, (maxWidth - 68.dp).coerceAtLeast(56.dp))
                    } else {
                        (maxWidth - 68.dp - 48.dp).coerceAtLeast(56.dp)
                    }
                    val rowWidth by animateDpAsState(
                        targetValue = if (isSearchActive) maxWidth else collapsedSearchWidth + 68.dp,
                        animationSpec = tween(250, easing = FastOutSlowInEasing),
                        label = "searchRowWidth"
                    )
                    val searchCornerRadius by animateDpAsState(
                        targetValue = if (isSearchActive) 20.dp else 28.dp,
                        animationSpec = tween(250, easing = FastOutSlowInEasing),
                        label = "searchCornerRadius"
                    )
                    val searchShape = RoundedCornerShape(searchCornerRadius)

                    // Keep the creation options aligned with the button in the centered row.
                    Column(
                        modifier = Modifier.width(rowWidth),
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!isSearchActive && menuProgress.value > 0.001f) {
                            Column(
                                horizontalAlignment = Alignment.End,
                                modifier = Modifier
                                    .width(200.dp)
                                    .padding(bottom = 8.dp)
                                    .layout { measurable, constraints ->
                                        val placeable = measurable.measure(constraints)
                                        val animatedHeight = (placeable.height * menuProgress.value).roundToInt()
                                        layout(placeable.width, animatedHeight) {
                                            placeable.placeRelative(0, animatedHeight - placeable.height)
                                        }
                                    }
                                    .graphicsLayer {
                                        scaleY = menuProgress.value
                                        transformOrigin = TransformOrigin(1f, 1f)
                                    },
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                createOptions.forEach { option ->
                                    CreateOptionItem(
                                        option = option,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.width(rowWidth),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Surface(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(56.dp)
                                    .advancedUiBlur(
                                        liquidGlass = true,
                                        hazeState = hazeState,
                                        shape = searchShape,
                                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                        enabled = advancedUi
                                    ),
                                shape = searchShape,
                                color = advancedUiSurfaceColor(
                                    liquidGlass = true,
                                    originalColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    tint = MaterialTheme.colorScheme.primary,
                                    enabled = advancedUi
                                ),
                                tonalElevation = if (advancedUi) 0.dp else 3.dp,
                                shadowElevation = if (advancedUi) 0.dp else 3.dp
                            ) {
                                if (isSearchActive) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        CircleIconButton(
                                            onClick = {
                                                isSearchActive = false
                                                notesViewModel.onEvent(NoteEvent.UpdateSearchQuery(""))
                                                focusManager.clearFocus()
                                                keyboardController?.hide()
                                            },
                                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                                            contentDescription = "Close Search",
                                            containerColor = Color.Transparent
                                        )
                                        TextField(
                                            value = searchQuery,
                                            onValueChange = { notesViewModel.onEvent(NoteEvent.UpdateSearchQuery(it)) },
                                            placeholder = {
                                                Text(if (showAllCategories) "Search notes and lists..." else if (selectedTab == MainTab.TEXT || selectedTab == MainTab.DRAWINGS) "Search notes..." else "Search lists...")
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .focusRequester(dummyFocusRequester),
                                            textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Start),
                                            colors = TextFieldDefaults.colors(
                                                focusedContainerColor = Color.Transparent,
                                                unfocusedContainerColor = Color.Transparent,
                                                focusedIndicatorColor = Color.Transparent,
                                                unfocusedIndicatorColor = Color.Transparent
                                            ),
                                            singleLine = true,
                                            trailingIcon = {
                                                if (searchQuery.isNotEmpty()) {
                                                    IconButton(onClick = { notesViewModel.onEvent(NoteEvent.UpdateSearchQuery("")) }) {
                                                        Icon(Icons.Rounded.Clear, contentDescription = "Clear")
                                                    }
                                                }
                                            }
                                        )
                                        LaunchedEffect(Unit) {
                                            dummyFocusRequester.requestFocus()
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                            .clickable {
                                                if (isCreateMenuOpen) isCreateMenuOpen = false
                                                isSearchActive = true
                                            }
                                            .padding(start = 16.dp, end = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Search,
                                            contentDescription = "Search",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(
                                            modifier = Modifier
                                                .weight(1f),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = if (searchQuery.isNotEmpty()) searchQuery else if (isTabletUi) "Search" else if (showAllCategories) "Search notes and lists..." else if (selectedTab == MainTab.TEXT || selectedTab == MainTab.DRAWINGS) "Search notes..." else "Search lists...",
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = if (searchQuery.isNotEmpty()) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (searchQuery.isNotEmpty()) {
                                                IconButton(
                                                    onClick = { notesViewModel.onEvent(NoteEvent.UpdateSearchQuery("")) }
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.Clear,
                                                        contentDescription = "Clear",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = !isSearchActive,
                                enter = expandHorizontally(animationSpec = tween(250, easing = FastOutSlowInEasing)) +
                                    fadeIn(animationSpec = tween(250)),
                                exit = shrinkHorizontally(animationSpec = tween(250, easing = FastOutSlowInEasing)) +
                                    fadeOut(animationSpec = tween(250))
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Spacer(Modifier.width(12.dp))
                                    FloatingActionButton(
                                        onClick = {
                                            if (isSearchActive) {
                                                isSearchActive = false
                                                focusManager.clearFocus()
                                                keyboardController?.hide()
                                            }
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            isCreateMenuOpen = !isCreateMenuOpen
                                        },
                                        shape = CircleShape,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .advancedUiBlur(
                                                liquidGlass = true,
                                                hazeState = hazeState,
                                                shape = CircleShape,
                                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                                enabled = advancedUi
                                            ),
                                        containerColor = advancedUiSurfaceColor(
                                            liquidGlass = true,
                                            originalColor = fabContainerColor,
                                            tint = MaterialTheme.colorScheme.primary,
                                            enabled = advancedUi
                                        ),
                                        contentColor = fabContentColor,
                                        elevation = if (advancedUi) FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp) else FloatingActionButtonDefaults.elevation(
                                            defaultElevation = if (isCreateMenuOpen) 6.dp else 4.dp,
                                            pressedElevation = 8.dp
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = if (isCreateMenuOpen) "Close create menu" else "Create new item",
                                            modifier = Modifier
                                                .size(28.dp)
                                                .graphicsLayer {
                                                    rotationZ = fabRotation
                                                }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            }
                    }
        },
        floatingActionButtonPosition = androidx.compose.material3.FabPosition.Center,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CompositionLocalProvider(LocalButtonLightRimEnabled provides !LocalSolidHeaders.current) {
            Box(modifier = Modifier.fillMaxWidth().zIndex(3f)) {
                SolidHeader(isAtTop) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        TopAppBar(
                            title = {
                                Text(
                                    text = if (workspaceOverview) "All notes" else if (globalSearch) "Search results" else if (categoryPopup) selectedTab.getTitle() else "Notes",
                                    style = if (categoryPopup) MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.SemiBold
                                    ) else MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(start = 4.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            colors = TopAppBarDefaults.topAppBarColors(
                                containerColor = Color.Transparent,
                                scrolledContainerColor = Color.Transparent
                            ),
                            actions = {
                                Row(
                                    modifier = Modifier.padding(end = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    if (isSyncActive) {
                                        val count = dropboxSyncingItems.size
                                        Surface(
                                            onClick = { showSyncDetailsDialog = true },
                                            shape = CircleShape,
                                            color = if (LocalSolidHeaders.current) Color.Transparent else advancedUiSurfaceColor(
                                                liquidGlass = true,
                                                originalColor = MaterialTheme.colorScheme.primaryContainer,
                                                tint = MaterialTheme.colorScheme.primary,
                                                enabled = advancedUi
                                            ),
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier
                                                .headerMorphAnchor(syncDetailsMorph)
                                                .height(38.dp)
                                                .advancedUiBlur(
                                                    liquidGlass = true,
                                                    hazeState = hazeState,
                                                    shape = CircleShape,
                                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                                    enabled = advancedUi && !LocalSolidHeaders.current
                                                )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(14.dp),
                                                    strokeWidth = 2.dp,
                                                    color = MaterialTheme.colorScheme.primary
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (count > 0) "$count" else "Syncing",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    } else if (showMobileDataSyncButton) {
                                        Surface(
                                            onClick = {
                                                settingsViewModel.syncWithDropbox(silent = false, forceMobileData = false)
                                            },
                                            shape = CircleShape,
                                            color = if (LocalSolidHeaders.current) Color.Transparent else advancedUiSurfaceColor(
                                                liquidGlass = true,
                                                originalColor = MaterialTheme.colorScheme.primaryContainer,
                                                tint = MaterialTheme.colorScheme.primary,
                                                enabled = advancedUi
                                            ),
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier
                                                .height(38.dp)
                                                .advancedUiBlur(
                                                    liquidGlass = true,
                                                    hazeState = hazeState,
                                                    shape = CircleShape,
                                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                                    enabled = advancedUi && !LocalSolidHeaders.current
                                                )
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CloudUpload,
                                                    contentDescription = "Sync Now",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Sync",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                    if (isTabletUi && !categoryPopup && onToggleSidePanelCollapse != null) {
                                        CircleIconButton(
                                            onClick = {
                                                isCreateMenuOpen = false
                                                if (isSearchActive) {
                                                    focusManager.clearFocus()
                                                    keyboardController?.hide()
                                                }
                                                onToggleSidePanelCollapse.invoke()
                                            },
                                            icon = Icons.AutoMirrored.Rounded.ViewSidebar,
                                            contentDescription = "Collapse side panel",
                                            containerColor = if (LocalSolidHeaders.current) Color.Transparent else headerButtonBackground,
                                            contentColor = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = if (LocalSolidHeaders.current) Color.Transparent else advancedUiSurfaceColor(
                                            originalColor = settingsButtonBaseColor.copy(alpha = settingsButtonBackgroundAlpha),
                                            translucentAlpha = settingsButtonBackgroundAlpha * AdvancedUiHeaderSurfaceAlpha,
                                            tintAlpha = 0.15f * settingsButtonBackgroundAlpha,
                                            enabled = advancedUi,
                                            liquidGlass = true,
                                        ),
                                        modifier = Modifier.headerMorphAnchor(sortHeaderMorph).advancedUiBlur(
                                            hazeState = hazeState,
                                            shape = CircleShape,
                                            blurRadius = 24.dp * settingsButtonBackgroundAlpha,
                                            enabled = advancedUi && !LocalSolidHeaders.current,
                                            liquidGlass = true,
                                        ),
                                        shadowElevation = if (advancedUi || LocalSolidHeaders.current) 0.dp else 4.dp,
                                        tonalElevation = 0.dp,
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            WithoutButtonLightRim {
                                            SortDropdown(
                                                selectedOrder = currentSortOrder,
                                                onOrderSelected = onSortOrderSelected,
                                                availableOrders = availableSortOrders,
                                                iconOnly = true,
                                                expanded = showHeaderSort,
                                                onExpandedChange = { showHeaderSort = it },
                                                morphState = sortHeaderMorph,
                                            )
                                            if (!categoryPopup && !workspaceOverview) IconButton(onClick = onSettingsClick, modifier = Modifier.size(48.dp)) {
                                                Icon(
                                                    Icons.Rounded.Settings,
                                                    contentDescription = "Settings",
                                                    tint = if (activeRoute is DetailRoute.Settings) MaterialTheme.colorScheme.onPrimaryContainer
                                                        else MaterialTheme.colorScheme.onSurface,
                                                )
                                            }
                                                                                }
                                        }
                                    }
                                }
                            }
                        )

                    if (hasTabBar) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .padding(bottom = 8.dp)
                        ) {
                            MainScreenTabBar(
                                selectedTab = selectedTab,
                                onTabSelected = { settingsViewModel.onEvent(NoteEvent.UpdateLastSelectedTab(it)) },
                                showNotesTab = showNotesTab,
                                showListsTab = showListsTab,
                                hasTextNotes = notes.any { it.type == NoteType.TEXT },
                                hasDrawings = notes.any { it.type == NoteType.DRAWING },
                                hasChecklists = listsWithCounts.any { it.list.type == ListType.CHECKLIST },
                                hasRatings = listsWithCounts.any { it.list.type == ListType.RATING },
                                hasUpcoming = listsWithCounts.any { it.list.type == ListType.UPCOMING },
                                hideUncreatedTabs = hideUncreatedTabs,
                                showTabLabels = showTabLabels,
                                tabOrder = tabOrder
                            )
                        }
                    }
                }
                }

            AnimatedVisibility(
                visible = isCreateMenuOpen,
                enter = fadeIn(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)),
                exit = fadeOut(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)),
                modifier = Modifier.matchParentSize()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            isCreateMenuOpen = false
                        }
                )
            }
        }
                }
        }
    ) { _ ->
        Box(
            modifier = Modifier.fillMaxSize()
        ) {
            val bottomPadding = if (isTabletUi) 0.dp else WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

            val filteredNotes = remember(notes, selectedTab) {
                if (selectedTab == MainTab.TEXT) {
                    notes.filter { it.type == NoteType.TEXT }
                } else if (selectedTab == MainTab.DRAWINGS) {
                    notes.filter { it.type == NoteType.DRAWING }
                } else emptyList()
            }

            val filteredLists = remember(listsWithCounts, selectedTab) {
                when (selectedTab) {
                    MainTab.CHECKLISTS -> listsWithCounts.filter { it.list.type == ListType.CHECKLIST }
                    MainTab.RATINGS -> listsWithCounts.filter { it.list.type == ListType.RATING }
                    MainTab.UPCOMING -> listsWithCounts.filter { it.list.type == ListType.UPCOMING }
                    else -> emptyList()
                }
            }

            val textNotes = remember(notes) { notes.filter { it.type == NoteType.TEXT } }
            val drawingNotes = remember(notes) { notes.filter { it.type == NoteType.DRAWING } }
            val checklistLists = remember(listsWithCounts) { listsWithCounts.filter { it.list.type == ListType.CHECKLIST } }
            val ratingLists = remember(listsWithCounts) { listsWithCounts.filter { it.list.type == ListType.RATING } }
            val upcomingLists = remember(listsWithCounts) { listsWithCounts.filter { it.list.type == ListType.UPCOMING } }
            val firstSearchCategory = if (globalSearch) (tabOrder + MainTab.entries).distinct().firstOrNull {
                when (it) {
                    MainTab.TEXT -> textNotes.isNotEmpty()
                    MainTab.DRAWINGS -> drawingNotes.isNotEmpty()
                    MainTab.CHECKLISTS -> checklistLists.isNotEmpty()
                    MainTab.RATINGS -> ratingLists.isNotEmpty()
                    MainTab.UPCOMING -> upcomingLists.isNotEmpty()
                }
            } else null
            val hasAnyContent = ((showNotesTab || globalSearch || workspaceOverview) && (textNotes.isNotEmpty() || drawingNotes.isNotEmpty())) ||
                ((showListsTab || globalSearch || workspaceOverview) && (checklistLists.isNotEmpty() || ratingLists.isNotEmpty() || upcomingLists.isNotEmpty()))

            LazyVerticalStaggeredGrid(
                state = gridState,
                columns = if (showAllCategories && !categoryPopup) {
                    StaggeredGridCells.Adaptive(minSize = 340.dp)
                } else {
                    StaggeredGridCells.Fixed(1)
                },
                contentPadding = PaddingValues(
                    start = 16.dp, 
                    top = topPadding + topHeaderHeight + if (globalSearch) 0.dp else 16.dp, 
                    end = 16.dp, 
                    bottom = if (categoryPopup) 16.dp else if (workspaceOverview) bottomPadding + 16.dp else bottomPadding + 100.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalItemSpacing = 0.dp,
                modifier = Modifier
                    .fillMaxSize()
                    .advancedUiSource(hazeState, advancedUi)
            ) {
                if (showAllCategories) {
                    if (!hasAnyContent) {
                        item(span = StaggeredGridItemSpan.FullLine) {
                            EmptyTabState(
                                icon = Icons.Rounded.Description,
                                message = if (searchQuery.isNotEmpty()) "No notes found" else "Nothing here yet",
                                subMessage = if (searchQuery.isNotEmpty()) {
                                    "Try searching with a different keyword"
                                } else {
                                    "Use the buttons above to create your first note or list"
                                }
                            )
                        }
                    } else {
                        (if (globalSearch || workspaceOverview) (tabOrder + MainTab.entries).distinct() else tabOrder).forEach { tab ->
                            when (tab) {
                                MainTab.TEXT -> if ((showNotesTab || globalSearch || workspaceOverview) && textNotes.isNotEmpty()) {
                                    item(key = "header_text", span = StaggeredGridItemSpan.FullLine) {
                                        CategoryHeader("Text Notes", Icons.Rounded.Description, textNotes.size, topPadding = if (globalSearch && tab == firstSearchCategory) 0.dp else 16.dp)
                                    }
                                    items(textNotes.size, key = { i -> "text_${textNotes[i].id}" }) { index ->
                                        val note = textNotes[index]
                                        val isSelected = activeRoute is DetailRoute.Note && activeRoute.id == note.id
                                        val shape = RoundedCornerShape(18.dp)
                                        val haptics = LocalHapticFeedback.current
                                        SwipeActionWrapper(
                                            onDelete = { noteToDelete = note },
                                            onPin = { notesViewModel.onEvent(NoteEvent.TogglePinNote(note.id)) },
                                            isPinned = note.isPinned,
                                            shape = shape,
                                            modifier = Modifier.padding(bottom = 4.dp).animateItem()
                                        ) {
                                            NoteCard(
                                                note = note,
                                                onClick = { onNoteClick(note.id, note.type) },
                                                onLongClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    notesViewModel.onEvent(NoteEvent.ToggleHideNoteContent(note.id))
                                                },
                                                shape = shape,
                                                isSelected = isSelected
                                            )
                                        }
                                    }
                                }
                                MainTab.DRAWINGS -> if ((showNotesTab || globalSearch || workspaceOverview) && drawingNotes.isNotEmpty()) {
                                    item(key = "header_drawings", span = StaggeredGridItemSpan.FullLine) {
                                        CategoryHeader("Drawings", Icons.Rounded.Brush, drawingNotes.size, topPadding = if (globalSearch && tab == firstSearchCategory) 0.dp else 16.dp)
                                    }
                                    items(drawingNotes.size, key = { i -> "drawing_${drawingNotes[i].id}" }) { index ->
                                        val note = drawingNotes[index]
                                        val isSelected = activeRoute is DetailRoute.Drawing && activeRoute.id == note.id
                                        val shape = RoundedCornerShape(18.dp)
                                        SwipeActionWrapper(
                                            onDelete = { noteToDelete = note },
                                            onPin = { notesViewModel.onEvent(NoteEvent.TogglePinNote(note.id)) },
                                            isPinned = note.isPinned,
                                            shape = shape,
                                            modifier = Modifier.padding(bottom = 4.dp).animateItem()
                                        ) {
                                            NoteCard(
                                                note = note,
                                                onClick = { onNoteClick(note.id, note.type) },
                                                shape = shape,
                                                isSelected = isSelected
                                            )
                                        }
                                    }
                                }
                                MainTab.CHECKLISTS -> if ((showListsTab || globalSearch || workspaceOverview) && checklistLists.isNotEmpty()) {
                                    item(key = "header_checklists", span = StaggeredGridItemSpan.FullLine) {
                                        CategoryHeader("Checklists", Icons.AutoMirrored.Rounded.List, checklistLists.size, topPadding = if (globalSearch && tab == firstSearchCategory) 0.dp else 16.dp)
                                    }
                                    items(
                                        count = checklistLists.size,
                                        key = { i -> "checklist_${checklistLists[i].list.id}" }
                                    ) { index ->
                                        val listWithCounts = checklistLists[index]
                                        CategoryListCard(
                                            listWithCounts = listWithCounts,
                                            activeRoute = activeRoute,
                                            showCounts = showEntryCount,
                                            onListClick = onListClick,
                                            onDelete = { listToDelete = listWithCounts.list },
                                            onRename = { listToRename = listWithCounts.list },
                                            onTogglePin = { notesViewModel.onEvent(NoteEvent.TogglePinList(listWithCounts.list.id)) }
                                        )
                                    }
                                }
                                MainTab.RATINGS -> if ((showListsTab || globalSearch || workspaceOverview) && ratingLists.isNotEmpty()) {
                                    item(key = "header_ratings", span = StaggeredGridItemSpan.FullLine) {
                                        CategoryHeader("Rating Lists", Icons.Rounded.Star, ratingLists.size, topPadding = if (globalSearch && tab == firstSearchCategory) 0.dp else 16.dp)
                                    }
                                    items(
                                        count = ratingLists.size,
                                        key = { i -> "rating_${ratingLists[i].list.id}" }
                                    ) { index ->
                                        val listWithCounts = ratingLists[index]
                                        CategoryListCard(
                                            listWithCounts = listWithCounts,
                                            activeRoute = activeRoute,
                                            showCounts = showEntryCount,
                                            onListClick = onListClick,
                                            onDelete = { listToDelete = listWithCounts.list },
                                            onRename = { listToRename = listWithCounts.list },
                                            onTogglePin = { notesViewModel.onEvent(NoteEvent.TogglePinList(listWithCounts.list.id)) }
                                        )
                                    }
                                }
                                MainTab.UPCOMING -> if ((showListsTab || globalSearch || workspaceOverview) && upcomingLists.isNotEmpty()) {
                                    item(key = "header_upcoming", span = StaggeredGridItemSpan.FullLine) {
                                        CategoryHeader("Upcoming Lists", Icons.Rounded.Event, upcomingLists.size, topPadding = if (globalSearch && tab == firstSearchCategory) 0.dp else 16.dp)
                                    }
                                    items(
                                        count = upcomingLists.size,
                                        key = { i -> "upcoming_${upcomingLists[i].list.id}" }
                                    ) { index ->
                                        val listWithCounts = upcomingLists[index]
                                        CategoryListCard(
                                            listWithCounts = listWithCounts,
                                            activeRoute = activeRoute,
                                            showCounts = showEntryCount,
                                            onListClick = onListClick,
                                            onDelete = { listToDelete = listWithCounts.list },
                                            onRename = { listToRename = listWithCounts.list },
                                            onTogglePin = { notesViewModel.onEvent(NoteEvent.TogglePinList(listWithCounts.list.id)) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (selectedTab == MainTab.TEXT || selectedTab == MainTab.DRAWINGS) {
                    // NOTES SECTION
                    if (filteredNotes.isEmpty()) {
                        item(span = StaggeredGridItemSpan.FullLine) {
                            EmptyTabState(
                                icon = if (selectedTab == MainTab.TEXT) Icons.Rounded.Description else Icons.Rounded.Brush,
                                message = if (searchQuery.isNotEmpty()) "No notes found" else "No notes yet",
                                subMessage = if (searchQuery.isNotEmpty()) "Try searching with a different keyword" else if (selectedTab == MainTab.TEXT) "Tap + to create a new text note" else "Tap + to create a new drawing or import a PDF"
                            )
                        }
                    } else {
                        items(filteredNotes.size, key = { i -> "note_${filteredNotes[i].id}" }) { index ->
                            val note = filteredNotes[index]
                            val isSelected = (activeRoute is DetailRoute.Note && activeRoute.id == note.id) ||
                                             (activeRoute is DetailRoute.Drawing && activeRoute.id == note.id)
                            
                            val isFirst = index == 0
                            val isLast = index == filteredNotes.size - 1
                            
                            val targetTopRadius = if (isSelected) 32.dp else if (isFirst) 28.dp else 4.dp
                            val targetBottomRadius = if (isSelected) 32.dp else if (isLast) 28.dp else 4.dp

                            val topRadius by animateDpAsState(targetValue = targetTopRadius, label = "topRadius")
                            val bottomRadius by animateDpAsState(targetValue = targetBottomRadius, label = "bottomRadius")
                            
                            val shape = remember(topRadius, bottomRadius) {
                                RoundedCornerShape(topRadius, topRadius, bottomRadius, bottomRadius)
                            }

                            val haptics = LocalHapticFeedback.current
                            SwipeActionWrapper(
                                onDelete = { noteToDelete = note },
                                onPin = { notesViewModel.onEvent(NoteEvent.TogglePinNote(note.id)) },
                                isPinned = note.isPinned,
                                shape = shape,
                                modifier = Modifier.padding(bottom = 4.dp).animateItem()
                            ) {
                                NoteCard(
                                    note = note,
                                    onClick = { onNoteClick(note.id, note.type) },
                                    onLongClick = if (note.type == NoteType.TEXT) {
                                        {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                             notesViewModel.onEvent(NoteEvent.ToggleHideNoteContent(note.id))
                                        }
                                    } else null,
                                    shape = shape,
                                    isSelected = isSelected
                                )
                            }
                        }
                    }
                } else {
                    // LISTS SECTION
                    if (filteredLists.isEmpty()) {
                        item(span = StaggeredGridItemSpan.FullLine) {
                            EmptyTabState(
                                icon = when (selectedTab) {
                                    MainTab.CHECKLISTS -> Icons.AutoMirrored.Rounded.List
                                    MainTab.RATINGS -> Icons.Rounded.Star
                                    else -> Icons.Rounded.Event
                                },
                                message = if (searchQuery.isNotEmpty()) "No lists found" else "No lists yet",
                                subMessage = if (searchQuery.isNotEmpty()) "Try searching with a different keyword" else when (selectedTab) {
                                    MainTab.CHECKLISTS -> "Tap + to create a new checklist"
                                    MainTab.RATINGS -> "Tap + to create a new rating list"
                                    else -> "Tap + to create a new upcoming list"
                                }
                            )
                        }
                    } else {
                        items(
                            count = filteredLists.size,
                            key = { i -> "list_${filteredLists[i].list.id}" },
                            span = { StaggeredGridItemSpan.FullLine }
                        ) { index ->
                            val listWithCounts = filteredLists[index]
                            val list = listWithCounts.list
                            val isSelected = activeRoute is DetailRoute.List && activeRoute.id == list.id
                            
                            val isFirst = index == 0
                            val isLast = index == filteredLists.size - 1
                            
                            val targetTopRadius = if (isSelected) 32.dp else if (isFirst) 28.dp else 4.dp
                            val targetBottomRadius = if (isSelected) 32.dp else if (isLast) 28.dp else 4.dp

                            val topRadius by animateDpAsState(targetValue = targetTopRadius, label = "listTopRadius")
                            val bottomRadius by animateDpAsState(targetValue = targetBottomRadius, label = "listBottomRadius")
                            
                            val shape = remember(topRadius, bottomRadius) {
                                RoundedCornerShape(topRadius, topRadius, bottomRadius, bottomRadius)
                            }

                            SwipeActionWrapper(
                                onDelete = { listToDelete = list },
                                onPin = { notesViewModel.onEvent(NoteEvent.TogglePinList(list.id)) },
                                isPinned = list.isPinned,
                                shape = shape,
                                modifier = Modifier.padding(bottom = 4.dp).animateItem()
                            ) {
                                ListCard(
                                    list = list,
                                    entryCount = listWithCounts.entryCount,
                                    subEntryCount = listWithCounts.subEntryCount,
                                    checkedCount = listWithCounts.checkedCount,
                                    watchingCount = listWithCounts.watchingCount,
                                    pausedCount = listWithCounts.pausedCount,
                                    showCounts = showEntryCount,
                                    onClick = { onListClick(list.id) },
                                    onLongClick = { listToRename = list },
                                    shape = shape,
                                    isSelected = isSelected
                                )
                            }
                        }
                    }
                }
            }

            if (!isTabletUi) {
                SystemBarGradients(
                    modifier = Modifier.zIndex(1f),
                    topAlpha = { topAlpha }
                )
            }

            AnimatedVisibility(
                visible = isCreateMenuOpen,
                enter = fadeIn(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)),
                exit = fadeOut(animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing)),
                modifier = Modifier.zIndex(2f)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.45f))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            isCreateMenuOpen = false
                        }
                )
            }
        }
        }
    }
}

    DeleteNoteDialog(
        note = noteToDelete,
        onDismiss = { noteToDelete = null },
        onConfirm = { note ->
            notesViewModel.onEvent(NoteEvent.DeleteNote(note.id))
            noteToDelete = null
        }
    )

    DeleteListDialog(
        list = listToDelete,
        onDismiss = { listToDelete = null },
        onConfirm = { list ->
            notesViewModel.onEvent(NoteEvent.DeleteList(list.id))
            listToDelete = null
        }
    )

    CreateListDialog(
        show = showCreateListDialog,
        initialType = initialListType,
        onDismiss = { showCreateListDialog = false },
        onConfirm = { title, type, sectionName ->
            notesViewModel.onEvent(NoteEvent.SaveList(NoteList(title = title, type = type, currentSectionName = sectionName)))
            showCreateListDialog = false
        }
    )

    RenameListDialog(
        list = listToRename,
        onDismiss = { listToRename = null },
        onConfirm = { list, newTitle, sectionName ->
            notesViewModel.onEvent(NoteEvent.SaveList(list.copy(title = newTitle, currentSectionName = sectionName)))
            listToRename = null
        }
    )

    if (showDrawingTypeDialog) {
        AlertDialog(
            onDismissRequest = { showDrawingTypeDialog = false },
            title = { Text("Drawing Type") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(
                        onClick = {
                            showDrawingTypeDialog = false
                            notesViewModel.createNewDrawing(onImportComplete = { id -> onAddDrawingClick(id) })
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.AllInclusive, contentDescription = null)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Infinite Canvas", style = MaterialTheme.typography.titleMedium)
                                Text("Free-form space for sketching", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    TextButton(
                        onClick = {
                            showDrawingTypeDialog = false
                            val config = DrawingData(
                                canvasType = CanvasType.PAGED,
                                pageLayout = PageLayout(width = 842f, height = 1191f) // A4 size
                            )
                            notesViewModel.createNewDrawing(config, onImportComplete = { id -> onAddDrawingClick(id) })
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Description, contentDescription = null)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Paged Canvas (A4)", style = MaterialTheme.typography.titleMedium)
                                Text("Fixed size pages for structured notes", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    TextButton(
                        onClick = {
                            showDrawingTypeDialog = false
                            val config = DrawingData(
                                canvasType = CanvasType.PAGED,
                                pageLayout = PageLayout(width = 1600f, height = 900f) // 16:9 Slides
                            )
                            notesViewModel.createNewDrawing(config, onImportComplete = { id -> onAddDrawingClick(id) })
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.Rectangle, contentDescription = null)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Paged Canvas (16:9)", style = MaterialTheme.typography.titleMedium)
                                Text("Slide format for presentations", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    TextButton(
                        onClick = {
                            showDrawingTypeDialog = false
                            pdfPickerLauncher.launch(arrayOf("application/pdf"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Rounded.PictureAsPdf, contentDescription = null)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("Import PDF", style = MaterialTheme.typography.titleMedium)
                                Text("Annotate or draw on a PDF document", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showDrawingTypeDialog = false }) { Text("Cancel") }
            }
        )
    }

    if (showMarginDialog && selectedPdfUri != null) {
        MarginSettingsDialog(
            uri = selectedPdfUri!!,
            onDismiss = { 
                showMarginDialog = false
                selectedPdfUri = null
            },
            onConfirm = { margins ->
                showMarginDialog = false
                val config = DrawingData(
                    canvasType = CanvasType.PDF,
                    pageLayout = margins
                )
                notesViewModel.createNewDrawing(config, selectedPdfUri, context, onImportComplete = { id -> onAddDrawingClick(id) })
                selectedPdfUri = null
            }
        )
    }

    importProgress?.let { progress ->
        AlertDialog(
            onDismissRequest = { },
            properties = androidx.compose.ui.window.DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
            title = { Text("Importing PDF") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(16.dp))
                    Text(progress)
                }
            },
            confirmButton = { }
        )
    }

    CompositionLocalProvider(LocalHazeState provides hazeState) {
        HeaderMorphDialog(
            expanded = showSyncDetailsDialog,
            state = syncDetailsMorph,
            onDismissRequest = { showSyncDetailsDialog = false },
            icon = {
                Icon(
                    Icons.Rounded.CloudSync,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("Cloud Synchronization") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (dropboxSyncingItems.isNotEmpty()) {
                            "The following changed items are currently being synchronized with Dropbox:"
                        } else {
                            "Live delta synchronization in progress..."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (dropboxSyncingItems.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(Modifier.width(12.dp))
                                Text("Synchronizing changes...", style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    } else {
                        dropboxSyncingItems.forEach { item ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = when (item.type) {
                                                "Note" -> Icons.Rounded.Description
                                                "List" -> Icons.AutoMirrored.Rounded.List
                                                "Tags" -> Icons.Rounded.Sell
                                                else -> Icons.Rounded.DeleteSweep
                                            },
                                            contentDescription = null,
                                            tint = if (item.status == "Completed") Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.title.ifBlank { "Untitled ${item.type}" },
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = item.type,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Spacer(Modifier.width(8.dp))

                                        val (badgeBg, badgeFg, badgeText) = when (item.status) {
                                            "Completed" -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), "Completed")
                                            "Syncing", "Uploading" -> Triple(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer, "Syncing")
                                            "Downloading" -> Triple(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, "Downloading")
                                            "Deleting" -> Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer, "Deleting")
                                            else -> Triple(MaterialTheme.colorScheme.surfaceContainerHighest, MaterialTheme.colorScheme.onSurfaceVariant, "Pending")
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = badgeBg
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (item.status == "Completed") {
                                                    Icon(
                                                        Icons.Rounded.Check,
                                                        contentDescription = null,
                                                        tint = badgeFg,
                                                        modifier = Modifier.size(12.dp)
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                }
                                                Text(
                                                    text = badgeText,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = badgeFg
                                                )
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(8.dp))

                                    // Individual Progress Bar for each item
                                    when (item.status) {
                                        "Completed" -> {
                                            LinearProgressIndicator(
                                                progress = { 1f },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(2.dp)),
                                                color = Color(0xFF2E7D32),
                                                trackColor = Color(0xFFC8E6C9),
                                            )
                                        }
                                        "Syncing", "Uploading", "Downloading", "Deleting" -> {
                                            LinearProgressIndicator(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(2.dp)),
                                                color = MaterialTheme.colorScheme.primary,
                                                trackColor = MaterialTheme.colorScheme.primaryContainer
                                            )
                                        }
                                        else -> {
                                            // Pending (0%)
                                            LinearProgressIndicator(
                                                progress = { 0f },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(4.dp)
                                                    .clip(RoundedCornerShape(2.dp)),
                                                color = MaterialTheme.colorScheme.outlineVariant,
                                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showSyncDetailsDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    // Mobile Data Warning / Confirmation Dialog with itemized list of changes
    mobileDataPrompt?.let { downloadBytes ->
        val sizeText = settingsViewModel.backupEngine.formatSize(downloadBytes)
        AlertDialog(
            onDismissRequest = { settingsViewModel.dismissMobileDataPrompt() },
            icon = {
                Icon(
                    Icons.Rounded.SignalCellularAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = { Text("Sync on Mobile Data?") },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = if (downloadBytes > 0) {
                            "The following items have pending changes. Syncing will download/upload approximately $sizeText over cellular data:"
                        } else {
                            "The following items have pending changes and will be synchronized over cellular mobile data:"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    if (dropboxSyncingItems.isNotEmpty()) {
                        Text(
                            text = "Items to sync (${dropboxSyncingItems.size}):",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )

                        dropboxSyncingItems.forEach { item ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = when {
                                            item.status == "Incoming Download" -> Icons.Rounded.CloudDownload
                                            item.status == "Incoming Deletion" -> Icons.Rounded.DeleteSweep
                                            item.type == "Note" -> Icons.Rounded.Description
                                            item.type == "List" -> Icons.AutoMirrored.Rounded.List
                                            item.type == "Tags" -> Icons.Rounded.Sell
                                            else -> Icons.Rounded.CloudUpload
                                        },
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.title.ifBlank { "Untitled ${item.type}" },
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = item.type,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    
                                    val (badgeBg, badgeFg, badgeText) = when (item.status) {
                                        "Incoming Download" -> Triple(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer, "Download")
                                        "Incoming Deletion" -> Triple(MaterialTheme.colorScheme.errorContainer, MaterialTheme.colorScheme.onErrorContainer, "Deletion")
                                        else -> Triple(MaterialTheme.colorScheme.surfaceContainerHighest, MaterialTheme.colorScheme.onSurfaceVariant, "Upload")
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = badgeBg
                                    ) {
                                        Text(
                                            text = badgeText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = badgeFg,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else if (downloadBytes > 0) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Rounded.CloudDownload,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Cloud Updates",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "Remote delta catalog & files",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MaterialTheme.colorScheme.secondaryContainer
                                ) {
                                    Text(
                                        text = sizeText,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { settingsViewModel.confirmMobileDataSync() }) {
                    Text(if (downloadBytes > 0) "Sync ($sizeText)" else "Sync Now")
                }
            },
            dismissButton = {
                TextButton(onClick = { settingsViewModel.dismissMobileDataPrompt() }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun MarginSettingsDialog(
    uri: Uri,
    onDismiss: () -> Unit,
    onConfirm: (PageLayout) -> Unit
) {
    var marginTop by remember { mutableFloatStateOf(0f) }
    var marginBottom by remember { mutableFloatStateOf(0f) }
    var marginLeft by remember { mutableFloatStateOf(0f) }
    var marginRight by remember { mutableFloatStateOf(0f) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("PDF Margin Settings") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Add extra space around each PDF page for your notes.")
                
                MarginSlider("Top", marginTop) { marginTop = it }
                MarginSlider("Bottom", marginBottom) { marginBottom = it }
                MarginSlider("Left", marginLeft) { marginLeft = it }
                MarginSlider("Right", marginRight) { marginRight = it }
            }
        },
        confirmButton = {
            TextButton(onClick = { 
                onConfirm(PageLayout(
                    marginTop = marginTop,
                    marginBottom = marginBottom,
                    marginLeft = marginLeft,
                    marginRight = marginRight
                ))
            }) { Text("Import") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun MarginSlider(label: String, value: Float, onValueChange: (Float) -> Unit) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelMedium)
            Text("${value.toInt()} units", style = MaterialTheme.typography.labelMedium)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = 0f..1000f,
            steps = 19
        )
    }
}

@Composable
private fun RenameListDialog(
    list: NoteList?,
    onDismiss: () -> Unit,
    onConfirm: (NoteList, String, String?) -> Unit
) {
    if (list != null) {
        var newTitle by remember { 
            mutableStateOf(
                TextFieldValue(
                    text = list.title,
                    selection = TextRange(list.title.length)
                )
            ) 
        }
        var sectionName by remember {
            mutableStateOf(list.currentSectionName ?: "Currently Watching")
        }
        val focusRequester = remember { FocusRequester() }
        val keyboardController = LocalSoftwareKeyboardController.current

        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(if (list.type == ListType.RATING) "Edit Rating List" else "Rename List") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("List Title") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                    )
                    LaunchedEffect(Unit) {
                        focusRequester.requestFocus()
                        keyboardController?.show()
                    }

                    if (list.type == ListType.RATING) {
                        Spacer(Modifier.height(4.dp))
                        RatingListActiveSectionSelector(
                            sectionName = sectionName,
                            onSectionNameChange = { sectionName = it }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newTitle.text.isNotBlank()) {
                            onConfirm(list, newTitle.text, sectionName.takeIf { list.type == ListType.RATING && it.isNotBlank() })
                        }
                    }
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun DeleteNoteDialog(
    note: Note?,
    onDismiss: () -> Unit,
    onConfirm: (Note) -> Unit
) {
    if (note != null) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Delete Note?") },
            text = { Text("Are you sure you want to delete '${note.title.ifBlank { "New Note" }}'?") },
            confirmButton = {
                TextButton(
                    onClick = { onConfirm(note) },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun DeleteListDialog(
    list: NoteList?,
    onDismiss: () -> Unit,
    onConfirm: (NoteList) -> Unit
) {
    if (list != null) {
        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text("Delete List?") },
            text = { Text("Are you sure you want to delete '${list.title}' and all its entries?") },
            confirmButton = {
                TextButton(
                    onClick = { onConfirm(list) },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CreateListDialog(
    show: Boolean,
    initialType: ListType = ListType.CHECKLIST,
    onDismiss: () -> Unit,
    onConfirm: (String, ListType, String?) -> Unit
) {
    if (show) {
        var listTitle by remember { 
            mutableStateOf(
                TextFieldValue(
                    text = "",
                    selection = TextRange(0)
                )
            ) 
        }
        var sectionName by remember { mutableStateOf("Currently Watching") }
        val focusRequester = remember { FocusRequester() }
        val keyboardController = LocalSoftwareKeyboardController.current

        val dialogTitle = when (initialType) {
            ListType.CHECKLIST -> "Create Checklist"
            ListType.RATING -> "Create Rating List"
            ListType.UPCOMING -> "Create Upcoming List"
        }

        AlertDialog(
            onDismissRequest = onDismiss,
            title = { Text(dialogTitle) },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = listTitle,
                        onValueChange = { listTitle = it },
                        placeholder = { Text("List Title") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences)
                    )
                    LaunchedEffect(Unit) {
                        focusRequester.requestFocus()
                        keyboardController?.show()
                    }

                    if (initialType == ListType.RATING) {
                        Spacer(Modifier.height(4.dp))
                        RatingListActiveSectionSelector(
                            sectionName = sectionName,
                            onSectionNameChange = { sectionName = it }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (listTitle.text.isNotBlank()) {
                            onConfirm(listTitle.text, initialType, sectionName.takeIf { initialType == ListType.RATING && it.isNotBlank() })
                        }
                    }
                ) { Text("Create") }
            },
            dismissButton = {
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun CategoryHeader(
    title: String,
    icon: ImageVector,
    count: Int,
    topPadding: Dp = 16.dp,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = topPadding, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(Modifier.width(8.dp))
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun CategoryListCard(
    listWithCounts: NoteListWithCounts,
    activeRoute: DetailRoute?,
    showCounts: Boolean,
    onListClick: (String) -> Unit,
    onDelete: () -> Unit,
    onRename: () -> Unit,
    onTogglePin: () -> Unit
) {
    val list = listWithCounts.list
    val isSelected = activeRoute is DetailRoute.List && activeRoute.id == list.id
    val shape = RoundedCornerShape(18.dp)

    SwipeActionWrapper(
        onDelete = onDelete,
        onPin = onTogglePin,
        isPinned = list.isPinned,
        shape = shape,
        modifier = Modifier.padding(bottom = 4.dp)
    ) {
        ListCard(
            list = list,
            entryCount = listWithCounts.entryCount,
            subEntryCount = listWithCounts.subEntryCount,
            checkedCount = listWithCounts.checkedCount,
            watchingCount = listWithCounts.watchingCount,
            pausedCount = listWithCounts.pausedCount,
            showCounts = showCounts,
            onClick = { onListClick(list.id) },
            onLongClick = onRename,
            shape = shape,
            isSelected = isSelected
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun EmptyTabState(
    icon: ImageVector,
    message: String,
    subMessage: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp, horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(72.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(36.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = subMessage,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

private data class CreateOption(
    val title: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
private fun CreateOptionItem(
    option: CreateOption,
    modifier: Modifier = Modifier
) {
    val haptics = LocalHapticFeedback.current
    val shape = CircleShape

    val advancedUi = LocalAdvancedUiEnabled.current
    val hazeState = LocalHazeState.current

    Surface(
        onClick = {
            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
            option.onClick()
        },
        shape = shape,
        color = advancedUiSurfaceColor(
            liquidGlass = true,
            originalColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            tint = MaterialTheme.colorScheme.primary,
            enabled = advancedUi
        ),
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = if (advancedUi) 0.dp else 6.dp,
        shadowElevation = if (advancedUi) 0.dp else 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp)
            .advancedUiBlur(
                liquidGlass = true,
                dimAtLowFrosting = true,
                hazeState = hazeState,
                shape = shape,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                enabled = advancedUi
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = option.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = option.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
