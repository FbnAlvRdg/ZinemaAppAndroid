package com.zinemaapp.ui.features.details

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.zinemaapp.core.error.toUserMessage
import com.zinemaapp.ui.components.state.EmptyScreenState
import com.zinemaapp.ui.components.state.ErrorScreenState
import com.zinemaapp.ui.components.state.LoadingScreenState
import com.zinemaapp.ui.components.topbar.SecondaryScreenTopBar
import com.zinemaapp.ui.navigation.navigator.Navigator
import java.time.format.DateTimeFormatter

private val filmDateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

@Composable
fun DetailFilmScreen(id: Int, navigator: Navigator) {
    val scroll = rememberScrollState()

    val viewModel: DetailsViewModel = hiltViewModel()

    val film = viewModel.film

    val uiState = viewModel.uiState

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(id) {
        viewModel.loadFilm(id)
    }

    LaunchedEffect(
        uiState.error,
        viewModel.filmHasLoadedSuccessfully
    ) {
        val error = uiState.error

        if (error != null && viewModel.filmHasLoadedSuccessfully && film != null) {
            val result = snackbarHostState.showSnackbar(
                message = error.toUserMessage(),
                actionLabel = "Actualizar",
                withDismissAction = true,
                duration = SnackbarDuration.Indefinite
            )

            viewModel.clearError()

            if (result == SnackbarResult.ActionPerformed) {
                viewModel.loadFilm(id)
            }
        }
    }

    Scaffold(
        topBar = {
            SecondaryScreenTopBar(
                title = viewModel.header,
                back = { navigator.back() }
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }

    ) { innerPadding ->
        when {
            uiState.isLoading && !viewModel.filmHasLoadedSuccessfully -> {
                LoadingScreenState(
                    modifier = Modifier.padding(innerPadding)
                )
            }

            uiState.error != null && !viewModel.filmHasLoadedSuccessfully -> {
                ErrorScreenState(
                    message = uiState.error.toUserMessage(),
                    onRetry = {
                        viewModel.loadFilm(id)
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }

            film == null -> {
                EmptyScreenState(
                    title = "No se ha encontrado la película",
                    message = null,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            else -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(state = scroll)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .padding(16.dp)
                                .weight(1f)
                        ) {
                            AsyncImage(
                                model = film.poster,
                                contentDescription = "Póster de ${film.title}",
                                modifier = Modifier
                                    .width(200.dp)
                                    .aspectRatio(2f / 3f)
                            )
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(16.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            Text(
                                text = film.title,
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Géneros",
                                style = MaterialTheme.typography.labelLarge
                            )

                            Text(
                                text = film.genres.takeIf {
                                    it.isNotEmpty()
                                }?.joinToString(", ") { genre ->
                                    genre.name
                                } ?: "No disponible",
                                style = MaterialTheme.typography.labelSmall
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Actores",
                                style = MaterialTheme.typography.labelLarge
                            )

                            Text(
                                text = film.actors.takeIf {
                                    it.isNotEmpty()
                                }?.joinToString(", ") { actor ->
                                    actor.name
                                } ?: "No disponible",
                                style = MaterialTheme.typography.labelSmall
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Lanzamiento",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = film.releaseDate?.format(filmDateFormatter)
                                    ?: "No disponible",
                                style = MaterialTheme.typography.labelSmall
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Valoración",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "⭐ ${film.rating}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {

                        Text(
                            text = "Sinopsis",
                            style = MaterialTheme.typography.titleSmall
                        )

                        Text(
                            text = film.synopsis?.takeIf {
                                it.isNotBlank()
                            } ?: "Sin sinopsis disponible",
                            style = MaterialTheme.typography.bodyMedium,
                            textAlign = TextAlign.Justify

                        )
                    }
                }
            }
        }
    }
}




