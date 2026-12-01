package com.zinemaapp.ui.features.explore

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.FilterChip
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.zinemaapp.domain.model.Genre
import com.zinemaapp.core.error.Error
import com.zinemaapp.core.error.mapper.toAppError
import com.zinemaapp.ui.components.bottombar.AppBottomBar
import com.zinemaapp.ui.components.bottombar.MainDestination
import com.zinemaapp.ui.components.dialogs.AddToListDialog
import com.zinemaapp.ui.components.screens.MediaScreen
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

    val context = LocalContext.current
    val listItemError = listItemViewModel.uiState.error
    val confirmation = listItemViewModel.confirmation
    val uiState = viewModel.uiState
    val snackbarHostState by remember { mutableStateOf(SnackbarHostState()) }


    LaunchedEffect(Unit) {
        listsViewModel.loadLists()
        viewModel.getFilmGenres()
        viewModel.getTvSeriesGenres()
        viewModel.loadInitialFilms()
        viewModel.loadInitialTvSeries()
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

    LaunchedEffect(films?.loadState?.refresh) {
        val loadState = films?.loadState?.refresh

        if (loadState is LoadState.Error) {
            val error = loadState.error.toAppError()

            val message = when (error) {
                Error.CONNECTION_ERROR -> "Se ha producido un error de conexión"

                Error.SERVER_ERROR -> "Se ha producido un error en el servidor"

                Error.NOT_FOUND -> "No se ha encontrado contenido"

                else -> "Ha ocurrido un error inesperado"
            }

            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    LaunchedEffect(series?.loadState?.refresh) {
        val loadState = series?.loadState?.refresh

        if (loadState is LoadState.Error) {
            val error = loadState.error.toAppError()

            val message = when (error) {
                Error.CONNECTION_ERROR -> "Se ha producido un error de conexión"

                Error.SERVER_ERROR -> "Se ha producido un error en el servidor"

                Error.NOT_FOUND -> "No se ha encontrado contenido"

                else -> "Ha ocurrido un error inesperado"
            }

            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    LaunchedEffect(films?.loadState?.append) {
        val loadState = films?.loadState?.append

        if (loadState is LoadState.Error) {
            val error = loadState.error.toAppError()

            val message = when (error) {
                Error.CONNECTION_ERROR -> "Se ha producido un error de conexión"

                Error.SERVER_ERROR -> "Se ha producido un error en el servidor"

                Error.NOT_FOUND -> "No se ha encontrado contenido"

                else -> "Ha ocurrido un error inesperado"
            }

            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
        }
    }

    LaunchedEffect(series?.loadState?.append) {
        val loadState = series?.loadState?.append

        if (loadState is LoadState.Error) {
            val error = loadState.error.toAppError()

            val message = when (error) {
                Error.CONNECTION_ERROR -> "Se ha producido un error de conexión"

                Error.SERVER_ERROR -> "Se ha producido un error en el servidor"

                Error.NOT_FOUND -> "No se ha encontrado contenido"

                else -> "Ha ocurrido un error inesperado"
            }

            snackbarHostState.showSnackbar(
                message = message,
                duration = SnackbarDuration.Short
            )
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
                        Text(text = "Peliculas")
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

                    films?.let { films ->
                        LazyColumn(modifier = Modifier.weight(1f)) {
                            items(films.itemCount) { index ->
                                val film = films[index]
                                film?.let {
                                    MediaScreen(
                                        navigator = navigator,
                                        media = Media.MediaFilm(film),
                                        onLongClick = {
                                            selectedTmdbId = it.id.toLong()
                                            selectedType = "movie"
                                            selectedTitle = it.title
                                            selectedPoster = it.poster
                                            showDialog = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                1 -> {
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

                    series?.let { series ->
                        LazyColumn(modifier = Modifier.weight(1f)) {
                            items(series.itemCount) { index ->
                                val serie = series[index]
                                serie?.let {
                                    MediaScreen(
                                        navigator = navigator,
                                        media = Media.MediaSerie(serie),
                                        onLongClick = {
                                            selectedTmdbId = it.id.toLong()
                                            selectedType = "tv"
                                            selectedTitle = it.name
                                            selectedPoster = it.poster
                                            showDialog = true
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

    AddToListDialog(
        show = showDialog,
        lists = lists,
        onDismiss = {
            showDialog = false
            selectedTmdbId = null
            selectedType = null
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
        }
    )
}

