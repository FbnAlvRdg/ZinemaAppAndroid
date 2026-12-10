package com.zinemaapp.ui.features.explore

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.zinemaapp.domain.model.Genre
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
import com.zinemaapp.ui.features.lists.ListsViewModel
import com.zinemaapp.ui.features.lists.items.ListItemViewModel
import com.zinemaapp.ui.model.Media
import com.zinemaapp.ui.navigation.navigator.Navigator


@Composable
fun ExploreScreen(navigator: Navigator) {

    val viewModel: ExploreViewModel = hiltViewModel()

    val listsViewModel: ListsViewModel = hiltViewModel()

    val listItemViewModel: ListItemViewModel = hiltViewModel()

    val selectedTab = viewModel.selectedTab

    val films = viewModel.films?.collectAsLazyPagingItems()

    val series = viewModel.tvSeries?.collectAsLazyPagingItems()

    val lists = listsViewModel.lists

    var showDialog by remember { mutableStateOf(false) }

    var selectedFilmGenre by remember { mutableStateOf<Genre?>(null) }

    var selectedTvSerieGenre by remember { mutableStateOf<Genre?>(null) }

    var selectedTmdbId by remember { mutableStateOf<Long?>(null) }

    var selectedType by remember { mutableStateOf<String?>(null) }

    var selectedTitle by remember { mutableStateOf<String?>(null) }

    var selectedPoster by remember { mutableStateOf<String?>(null) }

    val listItemError = listItemViewModel.uiState.error

    val confirmation = listItemViewModel.confirmation

    val filmsGenreUiState = viewModel.filmGenresUiState

    val tvSeriesGenreUiState = viewModel.tvSeriesGenresUiState

    val snackbarHostState by remember { mutableStateOf(SnackbarHostState()) }


    LaunchedEffect(Unit) {
        listsViewModel.loadLists()
        viewModel.getFilmGenres()
        viewModel.getTvSeriesGenres()
        viewModel.loadInitialFilms()
        viewModel.loadInitialTvSeries()
    }

    LaunchedEffect(selectedTab, films?.loadState?.refresh) {
        val pagingItems = films
        val refreshState = pagingItems?.loadState?.refresh

        if (selectedTab == 0 && pagingItems != null && refreshState is LoadState.Error && pagingItems.itemCount > 0) {
            val result = snackbarHostState.showSnackbar(
                message = refreshState.error
                    .toAppError()
                    .toUserMessage(),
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
        val refreshState = series?.loadState?.refresh

        if (
            selectedTab == 1 &&
            series != null &&
            refreshState is LoadState.Error &&
            series.itemCount > 0
        ) {
            val result = snackbarHostState.showSnackbar(
                message = refreshState.error
                    .toAppError()
                    .toUserMessage(),
                actionLabel = "Actualizar",
                withDismissAction = true,
                duration = SnackbarDuration.Indefinite
            )

            if (result == SnackbarResult.ActionPerformed) {
                series.retry()
            }
        }
    }

    LaunchedEffect(listItemError) {
        listItemError?.let { error ->
            snackbarHostState.showSnackbar(
                message = error.toUserMessage(),
                withDismissAction = true,
                duration = SnackbarDuration.Long
            )
            listItemViewModel.clearError()
        }
    }

    LaunchedEffect(confirmation) {
        confirmation?.let { message ->
            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
            listItemViewModel.clearConfirmation()
        }
    }

    Scaffold(
        topBar = {
            MainScreenTopBar(
                title = "Explorar",
                onLogOut = {
                    viewModel.logOut {
                        navigator.navigateToLoginClearBackStack()
                    }
                }
            )
        },
        bottomBar = {
            AppBottomBar(
                selectedDestination = MainDestination.EXPLORE,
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
                    }
                )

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

            when (selectedTab) {
                0 -> {
                    when {
                        filmsGenreUiState.isLoading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        filmsGenreUiState.error != null -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = filmsGenreUiState.error.toUserMessage(),
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center
                                )

                                TextButton(
                                    onClick = {
                                        viewModel.getFilmGenres()
                                    }
                                ) {
                                    Text(
                                        text = "Reintentar"
                                    )
                                }
                            }
                        }

                        viewModel.filmGenres.isEmpty() -> {
                            Text(
                                text = "No hay géneros disponibles",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                textAlign = TextAlign.Center
                            )
                        }

                        else -> {
                            LazyRow(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)

                            ) {
                                items(viewModel.filmGenres) { genre ->
                                    FilterChip(
                                        modifier = Modifier.width(150.dp),
                                        selected = selectedFilmGenre == genre,
                                        onClick = {
                                            selectedFilmGenre = genre
                                            viewModel.getFilmsByGenre(genre.id)
                                        },
                                        label = {
                                            Text(
                                                text = genre.name,
                                                modifier = Modifier.fillMaxWidth(),
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                fontSize = 12.sp
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        val pagingItems = films

                        if (pagingItems == null) {
                            LoadingScreenState()
                        } else {
                            when (val refreshState = pagingItems.loadState.refresh) {
                                is LoadState.Loading if pagingItems.itemCount == 0 -> {
                                    LoadingScreenState()
                                }

                                is LoadState.Error if pagingItems.itemCount == 0 -> {
                                    ErrorScreenState(
                                        message = refreshState.error
                                            .toAppError()
                                            .toUserMessage(),
                                        onRetry = pagingItems::retry
                                    )
                                }

                                is LoadState.NotLoading if pagingItems.itemCount == 0 -> {
                                    EmptyScreenState(
                                        title = "No hay películas para mostrar"
                                    )
                                }

                                else -> {
                                    PullToRefreshBox(
                                        isRefreshing = refreshState is LoadState.Loading,
                                        onRefresh = pagingItems::refresh,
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

                                            when (val appendState =
                                                pagingItems.loadState.append) {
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
                                                                text = appendState.error
                                                                    .toAppError()
                                                                    .toUserMessage(),
                                                                color = MaterialTheme.colorScheme.error,
                                                                textAlign = TextAlign.Center
                                                            )

                                                            TextButton(
                                                                onClick = pagingItems::retry
                                                            ) {
                                                                Text("Reintentar")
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

                1 -> {
                    when {
                        tvSeriesGenreUiState.isLoading -> {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }

                        tvSeriesGenreUiState.error != null -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = tvSeriesGenreUiState.error.toUserMessage(),
                                    color = MaterialTheme.colorScheme.error,
                                    textAlign = TextAlign.Center
                                )

                                TextButton(
                                    onClick = {
                                        viewModel.getTvSeriesGenres()
                                    }
                                ) {
                                    Text(
                                        text = "Reintentar"
                                    )
                                }
                            }
                        }

                        viewModel.tvSeriesGenres.isEmpty() -> {
                            Text(
                                text = "No hay géneros disponibles",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                textAlign = TextAlign.Center
                            )
                        }

                        else -> {
                            LazyRow(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(viewModel.tvSeriesGenres) { genre ->
                                    FilterChip(
                                        modifier = Modifier.width(150.dp),
                                        selected = selectedTvSerieGenre == genre,
                                        onClick = {
                                            selectedTvSerieGenre = genre
                                            viewModel.getSeriesByGenre(genre.id)
                                        },
                                        label = {
                                            Text(
                                                text = genre.name,
                                                modifier = Modifier.fillMaxWidth(),
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                fontSize = 12.sp
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                    ) {
                        val pagingItems = series

                        if (pagingItems == null) {
                            LoadingScreenState()
                        } else {
                            when (val refreshState = pagingItems.loadState.refresh) {
                                is LoadState.Loading if pagingItems.itemCount == 0 -> {
                                    LoadingScreenState()
                                }

                                is LoadState.Error if pagingItems.itemCount == 0 -> {
                                    ErrorScreenState(
                                        message = refreshState.error
                                            .toAppError()
                                            .toUserMessage(),
                                        onRetry = pagingItems::retry
                                    )
                                }

                                is LoadState.NotLoading if pagingItems.itemCount == 0 -> {
                                    EmptyScreenState(
                                        title = "No hay series para mostrar"
                                    )
                                }

                                else -> {
                                    PullToRefreshBox(
                                        isRefreshing = refreshState is LoadState.Loading,
                                        onRefresh = pagingItems::refresh,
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
                                                            selectedTitle =
                                                                serie.name ?: "Sin título"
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
                                                                text = appendState.error
                                                                    .toAppError()
                                                                    .toUserMessage(),
                                                                color = MaterialTheme.colorScheme.error,
                                                                textAlign = TextAlign.Center
                                                            )

                                                            TextButton(
                                                                onClick = pagingItems::retry
                                                            ) {
                                                                Text("Reintentar")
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

