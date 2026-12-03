package com.zinemaapp.ui.features.mostpopular

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.zinemaapp.ui.features.lists.ListsViewModel
import com.zinemaapp.ui.features.lists.items.ListItemViewModel
import com.zinemaapp.ui.navigation.navigator.Navigator
import com.zinemaapp.core.error.Error
import com.zinemaapp.core.error.mapper.toAppError
import com.zinemaapp.ui.components.bottombar.AppBottomBar
import com.zinemaapp.ui.components.bottombar.MainDestination
import com.zinemaapp.ui.components.screens.MediaScreen
import com.zinemaapp.ui.components.topbar.MainScreenTopBar
import com.zinemaapp.ui.model.Media


@Composable
fun MostPopularScreen(navigator: Navigator) {

    val viewModel: MostPopularViewModel = hiltViewModel()
    val listsViewModel: ListsViewModel = hiltViewModel()
    val listItemViewModel: ListItemViewModel = hiltViewModel()

    val selectedTab = viewModel.selectedTab
    val lists = listsViewModel.lists
    val films = viewModel.films?.collectAsLazyPagingItems()
    val series = viewModel.series?.collectAsLazyPagingItems()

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
            viewModel.getMostPopularFilms()
        } else {
            viewModel.getMostPopularSeries()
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
                selectedDestination = MainDestination.MOST_POPULAR,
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

            when (selectedTab) {
                0 -> {
                    films?.let {
                        LazyColumn {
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
                    series?.let {
                        LazyColumn {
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

        if (showDialog && selectedTmdbId != null && selectedType != null) {
            AlertDialog(
                onDismissRequest = {
                    showDialog = false
                    selectedTmdbId = null
                    selectedType = null
                },
                title = { Text("Añadir a lista") },

                text = {
                    LazyColumn {
                        items(lists) { list ->
                            Text(
                                text = list.name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        listItemViewModel.addItem(
                                            listId = list.id.toLong(),
                                            tmdbId = selectedTmdbId!!,
                                            type = selectedType!!,
                                            title = "",
                                            poster = ""
                                        )
                                        showDialog = false
                                        selectedTmdbId = null
                                        selectedType = null
                                    }
                                    .padding(12.dp)
                            )
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        showDialog = false
                        selectedTmdbId = null
                        selectedType = null
                    }) {
                        Text("Cancelar")
                    }
                }
            )
        }
    }
}

