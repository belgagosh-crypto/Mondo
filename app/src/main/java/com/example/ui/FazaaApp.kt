package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.R
import com.example.data.WorkerEntity
import com.example.model.TradeCategory
import com.example.ui.screens.AddEditWorkerScreen
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.TradesScreen
import com.example.ui.screens.WorkerDetailScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

object FazaaRoutes {
    const val DIRECTORY = "directory"
    const val TRADES = "trades"
    const val FAVORITES = "favorites"
    const val DETAIL = "worker_detail/{workerId}"
    const val FORM = "worker_form?workerId={workerId}&tradeId={tradeId}"

    fun detailRoute(workerId: Long): String = "worker_detail/$workerId"
    fun formRoute(workerId: Long = -1L, tradeId: String = TradeCategory.ELECTRICIAN.id): String {
        return "worker_form?workerId=$workerId&tradeId=$tradeId"
    }
}

private enum class TopTab(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    DIRECTORY(
        route = FazaaRoutes.DIRECTORY,
        labelRes = R.string.nav_directory,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_directory"
    ),
    TRADES(
        route = FazaaRoutes.TRADES,
        labelRes = R.string.nav_trades,
        selectedIcon = Icons.Rounded.Category,
        unselectedIcon = Icons.Outlined.Category,
        testTag = "nav_tab_trades"
    ),
    FAVORITES(
        route = FazaaRoutes.FAVORITES,
        labelRes = R.string.nav_favorites,
        selectedIcon = Icons.Rounded.Star,
        unselectedIcon = Icons.Outlined.StarOutline,
        testTag = "nav_tab_favorites"
    )
}

@Composable
fun FazaaApp(
    viewModel: WorkersViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isSaving by viewModel.isSaving.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = currentRoute in TopTab.entries.map { it.route }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var showBackupDialog by remember { mutableStateOf(false) }
    var showSearchArabicKeyboard by remember { mutableStateOf(false) }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = viewModel.exportWorkersAsJson()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("Output stream unavailable")
                    }
                    viewModel.notifyBackupExported()
                } catch (_: Exception) {
                    viewModel.notifyBackupFailed()
                }
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)
                            ?.use { it.readText() }
                            ?: error("Input stream unavailable")
                    }
                    viewModel.importWorkersFromJson(json)
                } catch (_: Exception) {
                    viewModel.notifyBackupFailed()
                }
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            val msg = when (event) {
                is UiEvent.WorkerSaved -> context.getString(R.string.msg_worker_saved, event.workerName)
                is UiEvent.WorkerDeleted -> context.getString(R.string.msg_worker_deleted, event.workerName)
                UiEvent.SaveFailed -> context.getString(R.string.msg_save_failed)
                UiEvent.BackupExported -> context.getString(R.string.msg_backup_exported)
                is UiEvent.BackupImported -> context.getString(R.string.msg_backup_imported, event.count)
                UiEvent.BackupFailed -> context.getString(R.string.msg_backup_error)
            }
            snackbarHostState.showSnackbar(msg)
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (showTopLevelNav && !useNavRail) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        TopTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(FazaaRoutes.DIRECTORY) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                modifier = Modifier.testTag(tab.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(text = stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                if (showTopLevelNav && !(currentRoute == FazaaRoutes.DIRECTORY && showSearchArabicKeyboard)) {
                    ExtendedFloatingActionButton(
                        onClick = {
                            val defaultTrade = uiState.selectedTrade ?: TradeCategory.ELECTRICIAN
                            navController.navigate(FazaaRoutes.formRoute(tradeId = defaultTrade.id))
                        },
                        modifier = Modifier.testTag("add_worker_fab"),
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null
                            )
                        },
                        text = {
                            Text(text = stringResource(R.string.add_worker_fab))
                        }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useNavRail) {
                    NavigationRail(
                        modifier = Modifier
                            .fillMaxHeight()
                            .windowInsetsPadding(WindowInsets.navigationBars),
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        TopTab.entries.forEach { tab ->
                            val selected = currentRoute == tab.route
                            NavigationRailItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(tab.route) {
                                        popUpTo(FazaaRoutes.DIRECTORY) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                modifier = Modifier.testTag(tab.testTag),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = stringResource(tab.labelRes)
                                    )
                                },
                                label = { Text(text = stringResource(tab.labelRes)) }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    NavHost(
                        navController = navController,
                        startDestination = FazaaRoutes.DIRECTORY
                    ) {
                        composable(FazaaRoutes.DIRECTORY) {
                            DirectoryScreen(
                                uiState = uiState,
                                onSearchQueryChange = viewModel::updateSearchQuery,
                                onSelectTrade = viewModel::selectTrade,
                                onToggleAvailableOnly = viewModel::toggleAvailableOnly,
                                onClearFilters = viewModel::clearFilters,
                                onWorkerClick = { workerId ->
                                    navController.navigate(FazaaRoutes.detailRoute(workerId))
                                },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onAddWorkerClick = {
                                    val trade = uiState.selectedTrade ?: TradeCategory.ELECTRICIAN
                                    navController.navigate(FazaaRoutes.formRoute(tradeId = trade.id))
                                },
                                onBackupClick = { showBackupDialog = true },
                                showArabicKeyboard = showSearchArabicKeyboard,
                                onToggleArabicKeyboard = { showSearchArabicKeyboard = it }
                            )
                        }

                        composable(FazaaRoutes.TRADES) {
                            TradesScreen(
                                uiState = uiState,
                                onTradeSelected = { trade ->
                                    viewModel.selectTrade(trade)
                                    navController.navigate(FazaaRoutes.DIRECTORY) {
                                        popUpTo(FazaaRoutes.DIRECTORY) { inclusive = true }
                                        launchSingleTop = true
                                    }
                                },
                                onAddWithTrade = { trade ->
                                    navController.navigate(FazaaRoutes.formRoute(tradeId = trade.id))
                                }
                            )
                        }

                        composable(FazaaRoutes.FAVORITES) {
                            FavoritesScreen(
                                uiState = uiState,
                                onWorkerClick = { workerId ->
                                    navController.navigate(FazaaRoutes.detailRoute(workerId))
                                },
                                onToggleFavorite = viewModel::toggleFavorite
                            )
                        }

                        composable(
                            route = FazaaRoutes.DETAIL,
                            arguments = listOf(
                                navArgument("workerId") { type = NavType.LongType }
                            )
                        ) { entry ->
                            val workerId = entry.arguments?.getLong("workerId") ?: -1L
                            val worker by viewModel.observeWorker(workerId)
                                .collectAsStateWithLifecycle(initialValue = null)

                            WorkerDetailScreen(
                                worker = worker,
                                onNavigateBack = { navController.popBackStack() },
                                onEditClick = { id ->
                                    navController.navigate(FazaaRoutes.formRoute(workerId = id))
                                },
                                onToggleFavorite = viewModel::toggleFavorite,
                                onSetAvailability = viewModel::setAvailability,
                                onSetRating = viewModel::setRating,
                                onRecordJobCompleted = viewModel::recordJobCompleted,
                                onDeleteWorker = { id ->
                                    val deletedName = worker?.name.orEmpty()
                                    viewModel.deleteWorker(id, deletedName) {
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }

                        composable(
                            route = FazaaRoutes.FORM,
                            arguments = listOf(
                                navArgument("workerId") {
                                    type = NavType.LongType
                                    defaultValue = -1L
                                },
                                navArgument("tradeId") {
                                    type = NavType.StringType
                                    defaultValue = TradeCategory.ELECTRICIAN.id
                                }
                            )
                        ) { entry ->
                            val workerId = entry.arguments?.getLong("workerId") ?: -1L
                            val tradeId = entry.arguments?.getString("tradeId")
                                ?: TradeCategory.ELECTRICIAN.id
                            val initialTrade = TradeCategory.fromId(tradeId)

                            val loadedState by produceState<Pair<Boolean, WorkerEntity?>>(
                                initialValue = (workerId > 0L) to null,
                                key1 = workerId
                            ) {
                                value = if (workerId > 0L) {
                                    false to viewModel.getWorkerById(workerId)
                                } else {
                                    false to null
                                }
                            }
                            val isLoadingExisting = loadedState.first
                            val existingWorker = loadedState.second

                            AddEditWorkerScreen(
                                existingWorker = existingWorker,
                                isLoadingExisting = isLoadingExisting,
                                isSaving = isSaving,
                                initialTrade = initialTrade,
                                onNavigateBack = { navController.popBackStack() },
                                onValidationError = { errorMsg ->
                                    scope.launch { snackbarHostState.showSnackbar(errorMsg) }
                                },
                                onSaveWorker = { name, trade, phone, area, rate, exp, rating, available, favorite, notes ->
                                    viewModel.saveWorker(
                                        existingId = existingWorker?.id ?: 0L,
                                        name = name,
                                        trade = trade,
                                        phone = phone,
                                        cityOrArea = area,
                                        rateNote = rate,
                                        experienceYears = exp,
                                        rating = rating,
                                        isAvailable = available,
                                        isFavorite = favorite,
                                        notes = notes,
                                        jobsCompleted = existingWorker?.jobsCompleted ?: 0,
                                        createdAt = existingWorker?.createdAt ?: System.currentTimeMillis(),
                                        onSaved = { navController.popBackStack() }
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showBackupDialog) {
        AlertDialog(
            onDismissRequest = { showBackupDialog = false },
            title = { Text(text = stringResource(R.string.backup_dialog_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = stringResource(R.string.backup_dialog_subtitle),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(
                        onClick = {
                            showBackupDialog = false
                            exportBackupLauncher.launch("fazaa_workers_backup.json")
                        },
                        enabled = uiState.totalCount > 0,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("export_backup_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Upload,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.action_export_backup))
                    }
                    OutlinedButton(
                        onClick = {
                            showBackupDialog = false
                            importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("import_backup_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(text = stringResource(R.string.action_import_backup))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showBackupDialog = false }) {
                    Text(text = stringResource(R.string.action_cancel))
                }
            }
        )
    }
}
