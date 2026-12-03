package com.zinemaapp.ui.components.topbar

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.painterResource

import androidx.compose.ui.text.font.FontWeight
import com.zinemaapp.R


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogInTopBar(header: String, onAction: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = header,
                fontWeight = FontWeight.SemiBold,
                style = MaterialTheme.typography.headlineMedium
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary
        ),
        actions = {
            IconButton(
                onClick = { onAction() }
            ) {
                Icon(
                    painter = painterResource(R.drawable.more_vert_icon),
                    contentDescription = "Menú tres puntos",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreenTopBar(
    title: String,
    onLogOut: () -> Unit
) {
    var showLogOutDialog by remember { mutableStateOf(false) }

    TopAppBar(
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold
            )
        },
        actions = {
            IconButton(
                onClick = {
                    showLogOutDialog = true
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.log_out_icon),
                    contentDescription = "Cerrar sesión"
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )

    if (showLogOutDialog) {
        AlertDialog(
            onDismissRequest = {
                showLogOutDialog = false
            },
            title = {
                Text(
                    text = "Cerrar Sesión"
                )
            },
            text = {
                Text(
                    text = "¿Quieres cerrar la sesión?"
                )
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showLogOutDialog = false
                    }
                ) {
                    Text(
                        text = "Cancelar"
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogOutDialog = false
                        onLogOut()
                    }
                ) {
                    Text(
                        text = "Cerrar Sesión"
                    )
                }
            }

        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SecondaryScreenTopBar(
    title: String,
    back: () -> Unit
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.SemiBold

            )
        },
        navigationIcon = {
            IconButton(
                onClick = { back() },
            ) {
                Icon(
                    painter = painterResource(R.drawable.icono_back),
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}