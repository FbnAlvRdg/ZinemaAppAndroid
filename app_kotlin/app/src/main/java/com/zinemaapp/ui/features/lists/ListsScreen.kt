package com.zinemaapp.ui.features.lists

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zinemaapp.R
import com.zinemaapp.ui.components.bottombar.AppBottomBar
import com.zinemaapp.ui.navigation.navigator.Navigator
import com.zinemaapp.core.error.toUserMessage
import com.zinemaapp.ui.components.bottombar.MainDestination
import com.zinemaapp.ui.components.dialogs.ConfirmationDialog
import com.zinemaapp.ui.components.state.EmptyScreenState
import com.zinemaapp.ui.components.state.ErrorScreenState
import com.zinemaapp.ui.components.state.LoadingScreenState
import com.zinemaapp.ui.components.topbar.MainScreenTopBar

@Composable
fun ListScreen(navigator: Navigator) {
    val viewModel: ListsViewModel = hiltViewModel()
    val lists = viewModel.lists
    val header = viewModel.header
    var showDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedListId by remember { mutableStateOf<Long?>(null) }
    var listName by remember { mutableStateOf("") }
    val uiState = viewModel.uiState
    val snackbarHostState by remember { mutableStateOf(SnackbarHostState()) }

    LaunchedEffect(Unit) {
        viewModel.loadLists()
    }

    LaunchedEffect(
        uiState.error,
        viewModel.hasLoadedSuccessfully
    ) {
        val error = uiState.error

        if (error != null && viewModel.hasLoadedSuccessfully && lists.isNotEmpty()) {
            val result = snackbarHostState.showSnackbar(
                message = error.toUserMessage(),
                actionLabel = "Actualizar",
                withDismissAction = true,
                duration = SnackbarDuration.Indefinite
            )

            viewModel.cleanError()

            if (result == SnackbarResult.ActionPerformed) {
                viewModel.loadLists()
            }
        }
    }

    Scaffold(
        topBar = {
            MainScreenTopBar(
                title = header,
                onLogOut = {
                    viewModel.logOut {
                        navigator.navigateToLoginClearBackStack()
                    }
                }
            )
        },
        bottomBar = {
            AppBottomBar(
                selectedDestination = MainDestination.LISTS,
                onExplore = { navigator.navigateToExplore() },
                onMostPopular = { navigator.navigateToMostPopularFilms() },
                onTopRated = { navigator.navigateToTopRatedFilms() },
                onList = { navigator.navigateToLists() }
            )
        },
        floatingActionButton = {
            if (viewModel.hasLoadedSuccessfully && !uiState.isLoading && uiState.error == null) {
                FloatingActionButton(
                    onClick = { showDialog = true }
                ) {
                    Icon(
                        painter = painterResource(R.drawable.icono_add),
                        contentDescription = "Add"
                    )
                }
            }
        },
        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        }
    ) { paddingValues ->
        when {
            uiState.isLoading && (!viewModel.hasLoadedSuccessfully || lists.isEmpty()) -> {
                LoadingScreenState(
                    modifier = Modifier.padding(paddingValues)
                )
            }

            uiState.error != null && (!viewModel.hasLoadedSuccessfully || lists.isEmpty()) -> {
                ErrorScreenState(
                    message = uiState.error.toUserMessage(),
                    onRetry = { viewModel.loadLists() },
                    modifier = Modifier.padding(paddingValues)
                )
            }

            lists.isEmpty() -> {
                EmptyScreenState(
                    title = "Todavía no tienes listas creadas",
                    message = "Crea una lista para guardar tus películas y series",
                    modifier = Modifier.padding(paddingValues)
                )
            }

            else -> {
                LazyColumn(modifier = Modifier.padding(paddingValues)) {
                    items(lists) { list ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .clickable {
                                    navigator.navigateToListItems(list.id.toLong())
                                },
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = list.name,
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center
                            )
                            IconButton(
                                onClick = {
                                    selectedListId = list.id.toLong()
                                    showDeleteDialog = true
                                }
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.icono_delete),
                                    contentDescription = "Delete List"
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { },
                confirmButton = {
                    TextButton(
                        onClick = {
                            viewModel.createList(listName)
                            listName = ""
                            showDialog = false
                        }
                    ) {
                        Text("Crear")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDialog = false
                        }
                    ) {
                        Text("Cancelar")
                    }
                },
                title = { Text("Nueva lista") },
                text = {
                    TextField(
                        value = listName,
                        onValueChange = { listName = it },
                        placeholder = { Text("Nombre de la lista") }
                    )
                }
            )
        }

        ConfirmationDialog(
            show = showDeleteDialog,
            title = "Eliminar lista",
            message = "¿Seguro que quieres eliminar la lista?",
            onConfirm = {
                selectedListId?.let {
                    viewModel.deleteList(it)
                }
                showDeleteDialog = false
                selectedListId = null
            },
            onDismiss = {
                showDeleteDialog = false
                selectedListId = null
            }
        )
    }
}


