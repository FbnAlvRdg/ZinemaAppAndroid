package com.zinemaapp.ui.features.toprated

import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.zinemaapp.ui.features.lists.ListsViewModel
import com.zinemaapp.ui.features.lists.items.ListItemViewModel
import com.zinemaapp.ui.navigation.navigator.Navigator
import com.zinemaapp.core.error.Error
import com.zinemaapp.core.error.mapper.toAppError
import com.zinemaapp.core.error.toUserMessage
import com.zinemaapp.ui.components.bottombar.AppBottomBar
import com.zinemaapp.ui.components.bottombar.MainDestination
import com.zinemaapp.ui.components.dialogs.AddToListDialog
import com.zinemaapp.ui.components.screens.MediaScreen
import com.zinemaapp.ui.components.state.EmptyScreenState
import com.zinemaapp.ui.components.state.ErrorScreenState
import com.zinemaapp.ui.components.state.LoadingScreenState
import com.zinemaapp.ui.components.topbar.MainScreenTopBar

import com.zinemaapp.ui.model.Media


@Composable
fun TopRatedScreen(navigator: Navigator) {

    val viewModel: TopRatedViewModel = hiltViewModel()
    val listsViewModel: ListsViewModel = hiltViewModel()
    val listItemViewModel: ListItemViewModel = hiltViewModel()

    val selectedTab = viewModel.selectedTab
    val films = viewModel.films?.collectAsLazyPagingItems()
    val series = viewModel.series?.collectAsLazyPagingItems()

    val lists = listsViewModel.lists

    var showDialog by remember { mutableStateOf(false) }
    var selectedTmdbId by remember { mutableStateOf<Long?>(null) }
    var selectedType by remember { mutableStateOf<String?>(null) }
    var selectedTitle by remember { mutableStateOf<String?>(null) }
    var selectedPoster by remember { mutableStateOf<String?>(null) }

    val context = LocalContext.current
    val confirmation = listItemViewModel.confirmation
    val listItemError = listItemViewModel.uiState.error
    val uiState = viewModel.uiState
    val snackbarHostState by remember { mutableStateOf(SnackbarHostState()) }


    LaunchedEffect(Unit) {
        listsViewModel.loadLists()
    }

    LaunchedEffect(selectedTab) {
        if (selectedTab == 0) {
            viewModel.getTopRatedFilms()
        } else {
            viewModel.getTopRatedSeries()
        }
    }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            val message = when (error) {
                Error.CONNECTION_ERROR ->
                    "Se ha producido un error de conexión"

                Error.SERVER_ERROR ->
                    "Error en el servidor"

                Error.NOT_FOUND ->
                    "No se ha encontrado el contenido"

                Error.UNKNOWN ->
                    "Ha ocurrido un error inesperado"

                else ->
                    "Error desconocido"
            }

            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )

            viewModel.cleanError()
        }
    }

    LaunchedEffect(selectedTab, films?.loadState?.refresh) {
        val pagingItems = films
        val refreshState = films?.loadState?.refresh

        if (selectedTab == 0 && pagingItems != null && refreshState is LoadState.Error && pagingItems.itemCount > 0) {
            val result = snackbarHostState.showSnackbar(
                message = refreshState.error.toAppError().toUserMessage(),
                actionLabel = "Actualizar",
                withDismissAction = true,
                duration = SnackbarDuration.Indefinite
            )

            if (result == SnackbarResult.ActionPerformed) {
                pagingItems.retry()
            }
        }
    }

    LaunchedEffect(selectedTab, series?.loadState?.refresh) {
        val pagingItems = series
        val refreshState = series?.loadState?.refresh

        if (selectedTab == 1 && pagingItems != null && refreshState is LoadState.Error && pagingItems.itemCount > 0) {
            val result = snackbarHostState.showSnackbar(
                message = refreshState.error.toAppError().toUserMessage(),
                actionLabel = "Actualizar",
                withDismissAction = true,
                duration = SnackbarDuration.Indefinite
            )

            if (result == SnackbarResult.ActionPerformed) {
                pagingItems.retry()
            }
        }
    }

    LaunchedEffect(listItemError) {
        listItemError?.let {
            Toast.makeText(context, it.toString(), Toast.LENGTH_SHORT).show()
            listItemViewModel.clearError()
        }
    }

    LaunchedEffect(confirmation) {
        confirmation?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            listItemViewModel.clearConfirmation()
        }
    }

    Scaffold(
        topBar = {
            MainScreenTopBar(
                title = viewModel.header,
                onLogOut = {
                    viewModel.logOut {
                        navigator.navigateToLoginClearBackStack()
                    }
                }
            )
        },

        bottomBar = {
            AppBottomBar(
                selectedDestination = MainDestination.TOP_RATED,
                onExplore = { navigator.navigateToExplore() },
                onMostPopular = { navigator.navigateToMostPopularFilms() },
                onTopRated = { navigator.navigateToTopRatedFilms() },
                onList = { navigator.navigateToLists() }
            )
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            PrimaryTabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = viewModel.selectedTab == 0,
                    onClick = { viewModel.selectTab(0) },
                    text = {
                        Text(text = "Películas")
                    })
                Tab(
                    selected = viewModel.selectedTab == 1,
                    onClick = { viewModel.selectTab(1) },
                    text = {
                        Text(
                            text = "Series"
                        )
                    }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (selectedTab) {
                    0 -> {
                        films?.let { pagingItems ->
                            when (val refreshState = pagingItems.loadState.refresh) {
                                is LoadState.Loading if pagingItems.itemCount == 0 -> {
                                    LoadingScreenState()
                                }

                                is LoadState.Error if pagingItems.itemCount == 0 -> {
                                    ErrorScreenState(
                                        message = refreshState.error.toAppError().toUserMessage(),
                                        onRetry = {
                                            pagingItems.retry()
                                        }
                                    )
                                }

                                is LoadState.NotLoading if pagingItems.itemCount == 0 -> {
                                    EmptyScreenState(
                                        title = "No hay peliculas para mostrar",
                                        message = null
                                    )
                                }

                                else -> {
                                    PullToRefreshBox(
                                        isRefreshing = refreshState is LoadState.Loading,
                                        onRefresh = {
                                            pagingItems.refresh()
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            items(pagingItems.itemCount) { index ->
                                                pagingItems[index]?.let { film ->
                                                    MediaScreen(
                                                        navigator = navigator,
                                                        media = Media.MediaFilm(film),
                                                        onLongClick = {
                                                            selectedTmdbId = film.id.toLong()
                                                            selectedType = "movie"
                                                            selectedTitle = film.title
                                                            selectedPoster = film.poster
                                                            showDialog = true
                                                        }
                                                    )
                                                }
                                            }

                                            when (val appendState = pagingItems.loadState.append) {
                                                is LoadState.Loading -> {
                                                    item {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(16.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            CircularProgressIndicator()
                                                        }
                                                    }
                                                }

                                                is LoadState.Error -> {
                                                    item {
                                                        Column(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(16.dp),
                                                            horizontalAlignment = Alignment.CenterHorizontally
                                                        ) {
                                                            Text(
                                                                text = appendState.error.toAppError()
                                                                    .toUserMessage(),
                                                                color = MaterialTheme.colorScheme.error,
                                                                textAlign = TextAlign.Center
                                                            )

                                                            TextButton(
                                                                onClick = {
                                                                    pagingItems.retry()
                                                                }
                                                            ) {
                                                                Text(
                                                                    text = "Reintentar"
                                                                )
                                                            }
                                                        }
                                                    }
                                                }

                                                is LoadState.NotLoading -> Unit
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        series?.let { pagingItems ->
                            when (val refreshState = pagingItems.loadState.refresh) {
                                is LoadState.Loading if pagingItems.itemCount == 0 -> {
                                    LoadingScreenState()
                                }

                                is LoadState.Error if pagingItems.itemCount == 0 -> {
                                    ErrorScreenState(
                                        message = refreshState.error.toAppError().toUserMessage(),
                                        onRetry = {
                                            pagingItems.retry()
                                        }
                                    )
                                }

                                is LoadState.NotLoading if pagingItems.itemCount == 0 -> {
                                    EmptyScreenState(
                                        title = "No hay series para mostrar",
                                        message = null
                                    )
                                }

                                else -> {
                                    PullToRefreshBox(
                                        isRefreshing = refreshState is LoadState.Loading,
                                        onRefresh = {
                                            pagingItems.refresh()
                                        },
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        LazyColumn(
                                            modifier = Modifier.fillMaxSize()
                                        ) {
                                            items(pagingItems.itemCount) { index ->
                                                pagingItems[index]?.let { serie ->
                                                    MediaScreen(
                                                        navigator = navigator,
                                                        media = Media.MediaSerie(serie),
                                                        onLongClick = {
                                                            selectedTmdbId = serie.id.toLong()
                                                            selectedType = "tv"
                                                            selectedTitle = serie.name ?: "Sin título"
                                                            selectedPoster = serie.poster
                                                            showDialog = true
                                                        }
                                                    )
                                                }
                                            }

                                            when (val appendState = pagingItems.loadState.append) {
                                                is LoadState.Loading -> {
                                                    item {
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(16.dp),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            CircularProgressIndicator()
                                                        }
                                                    }
                                                }

                                                is LoadState.Error -> {
                                                    item {
                                                        Column(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(16.dp),
                                                            horizontalAlignment = Alignment.CenterHorizontally
                                                        ) {
                                                            Text(
                                                                text = appendState.error.toAppError()
                                                                    .toUserMessage(),
                                                                color = MaterialTheme.colorScheme.error,
                                                                textAlign = TextAlign.Center
                                                            )

                                                            TextButton(
                                                                onClick = {
                                                                    pagingItems.retry()
                                                                }
                                                            ) {
                                                                Text(
                                                                    text = "Reintentar"
                                                                )
                                                            }
                                                        }
                                                    }
                                                }

                                                is LoadState.NotLoading -> Unit
                                            }

                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    AddToListDialog(
        show = showDialog,
        lists = lists,
        onDismiss = {
            showDialog = false
            selectedTmdbId = null
            selectedType = null
            selectedTitle = null
            selectedPoster = null
        },
        onConfirm = { listId ->
            val tmdbId = selectedTmdbId
            val type = selectedType
            val title = selectedTitle
            val poster = selectedPoster

            if (tmdbId != null && type != null && title != null) {
                listItemViewModel.addItem(
                    listId = listId,
                    tmdbId = tmdbId,
                    type = type,
                    title = title,
                    poster = poster
                )
            }
            showDialog = false
            selectedTmdbId = null
            selectedType = null
            selectedTitle = null
            selectedPoster = null
        }
    )
}