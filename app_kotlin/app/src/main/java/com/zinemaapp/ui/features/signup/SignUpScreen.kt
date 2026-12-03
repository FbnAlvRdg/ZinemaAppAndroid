package com.zinemaapp.ui.features.signup

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zinemaapp.R
import com.zinemaapp.ui.navigation.navigator.Navigator
import com.zinemaapp.core.error.Error
import com.zinemaapp.core.utils.checkEmail
import com.zinemaapp.core.utils.checkEqualPassword
import com.zinemaapp.core.utils.checkPassword
import com.zinemaapp.data.datastore.saveEmail
import com.zinemaapp.ui.theme.PureWhite

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Composable
fun SignUpScreen(navigator: Navigator) {
    val viewModel: SignUpViewModel = hiltViewModel()

    val uiState = viewModel.uiState

    val focusManager = LocalFocusManager.current

    val snackbarHostState = remember { SnackbarHostState() }

    val alertDialogEmail = remember { mutableStateOf(false) }

    val alertDialogPassword = remember { mutableStateOf(false) }

    val alertDialogEqualPas = remember { mutableStateOf(false) }

    val context = LocalContext.current

    val scroll = rememberScrollState()

    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    var confirmPasswordVisible by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.error) {
        uiState.error?.let { error ->
            val message = when (error) {
                Error.CONNECTION_ERROR ->
                    "No se ha podido conectar con el servidor"

                Error.INVALID_CREDENTIALS ->
                    "Email o contraseña incorrectos"

                Error.CONFLICT ->
                    "El email o el nombre de usuario ya existen"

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

    LaunchedEffect(viewModel.registerSuccess) {
        if (viewModel.registerSuccess) navigator.back()
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(scroll),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(100.dp))

            Text(
                text = "¡Regístrate!",
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedTextField(
                    value = viewModel.email,
                    onValueChange = viewModel::onEmailChange,
                    label = {
                        Text(
                            text = "Email"
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedLabelColor = MaterialTheme.colorScheme.outline,
                        unfocusedLabelColor = MaterialTheme.colorScheme.outline,
                        focusedBorderColor = MaterialTheme.colorScheme.outline,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedPlaceholderColor = MaterialTheme.colorScheme.outline
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(focusDirection = FocusDirection.Down)
                        }
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedTextField(
                    value = viewModel.username,
                    onValueChange = viewModel::onUsernameChange,
                    label = {
                        Text(
                            text = "Nombre de usuario"
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedLabelColor = MaterialTheme.colorScheme.outline,
                        unfocusedLabelColor = MaterialTheme.colorScheme.outline,
                        focusedBorderColor = MaterialTheme.colorScheme.outline,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedPlaceholderColor = MaterialTheme.colorScheme.outline
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(focusDirection = FocusDirection.Down)
                        }
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedTextField(
                    value = viewModel.password,
                    onValueChange = viewModel::onPasswordChange,
                    label = {
                        Text(
                            text = "Contraseña"
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedLabelColor = MaterialTheme.colorScheme.outline,
                        unfocusedLabelColor = MaterialTheme.colorScheme.outline,
                        focusedBorderColor = MaterialTheme.colorScheme.outline,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedPlaceholderColor = MaterialTheme.colorScheme.outline
                    ),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                passwordVisible = !passwordVisible
                            }
                        ) {
                            Icon(
                                painter = painterResource(
                                    if (passwordVisible) R.drawable.visibility_off_icon else R.drawable.visibility_icon
                                ),
                                contentDescription = if (passwordVisible) "Ocultar contraseña" else "Mostrar contraseña"
                            )
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(
                                focusDirection = FocusDirection.Down
                            )
                        }
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedTextField(
                    value = viewModel.confirmPassword,
                    onValueChange = viewModel::onConfirmPasswordChange,
                    label = {
                        Text(
                            text = "Repite la contraseña"
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedLabelColor = MaterialTheme.colorScheme.outline,
                        unfocusedLabelColor = MaterialTheme.colorScheme.outline,
                        focusedBorderColor = MaterialTheme.colorScheme.outline,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedPlaceholderColor = MaterialTheme.colorScheme.outline
                    ),
                    visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                confirmPasswordVisible = !confirmPasswordVisible
                            }
                        ) {
                            Icon(
                                painter = painterResource(
                                    if (confirmPasswordVisible) R.drawable.visibility_off_icon else R.drawable.visibility_icon
                                ),
                                contentDescription = if (confirmPasswordVisible) "Ocultar confirmación contraseña" else "Mostrar confirmación contraseña"
                            )
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Next
                    ),
                    keyboardActions = KeyboardActions(
                        onNext = {
                            focusManager.moveFocus(focusDirection = FocusDirection.Down)
                        }
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedTextField(
                    value = viewModel.phone,
                    onValueChange = viewModel::onPhoneChange,
                    label = {
                        Text(
                            text = "Teléfono"
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedLabelColor = MaterialTheme.colorScheme.outline,
                        unfocusedLabelColor = MaterialTheme.colorScheme.outline,
                        focusedBorderColor = MaterialTheme.colorScheme.outline,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedPlaceholderColor = MaterialTheme.colorScheme.outline
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                        }
                    )
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = viewModel.checkedTerms,
                    onCheckedChange = { viewModel.onCheckedTermsChange() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.primary,
                        uncheckedColor = MaterialTheme.colorScheme.primary,
                        checkmarkColor = MaterialTheme.colorScheme.onPrimary
                    )
                )

                Text(
                    text = "Acepto los términos y condiciones",
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .width(120.dp),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(

                    text = "o",
                    color = MaterialTheme.colorScheme.onBackground
                )
                HorizontalDivider(
                    Modifier
                        .padding(horizontal = 16.dp)
                        .width(120.dp),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Text(
                text = "Continuar con:",
                color = MaterialTheme.colorScheme.onBackground
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                IconButton(
                    onClick = {},
                    modifier = Modifier.background(
                        color = PureWhite,
                        shape = CircleShape
                    )
                ) {
                    Image(
                        modifier = Modifier.size(60.dp),
                        contentDescription = "Registrarse con Google",
                        painter = painterResource(R.drawable.icono_google)
                    )
                }

                Spacer(modifier = Modifier.width(32.dp))

                IconButton(
                    onClick = {},
                    modifier = Modifier.background(
                        color = PureWhite,
                        shape = CircleShape
                    )
                ) {
                    Image(
                        modifier = Modifier.size(60.dp),
                        contentDescription = "Registrarse con Apple",
                        painter = painterResource(R.drawable.icono_apple)
                    )
                }

                Spacer(modifier = Modifier.width(32.dp))

                IconButton(
                    onClick = {},
                    shape = CircleShape,
                    modifier = Modifier.background(
                        color = PureWhite,
                        shape = CircleShape
                    )
                ) {
                    Image(
                        modifier = Modifier.size(60.dp),
                        contentDescription = "Registrarse con X",
                        painter = painterResource(R.drawable.icono_x)
                    )
                }

            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    modifier = Modifier.weight(1f),
                    enabled = viewModel.checkedTerms && !uiState.isLoading,
                    onClick = {
                        if (!checkEmail(viewModel.email)) {
                            alertDialogEmail.value = true
                            return@Button
                        }

                        if (!checkPassword(viewModel.password)) {
                            alertDialogPassword.value = true

                            return@Button
                        }

                        if (!checkEqualPassword(viewModel.password, viewModel.confirmPassword)) {
                            alertDialogEqualPas.value = true
                            return@Button
                        }

                        CoroutineScope(Dispatchers.IO).launch {
                            saveEmail(context, viewModel.email)
                        }

                        viewModel.register()
                    }
                ) {
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    }
                    Text(
                        text = "Registrarse"
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    modifier = Modifier.weight(1f),
                    enabled = !uiState.isLoading,
                    onClick = {
                        navigator.back()
                        viewModel.clean()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary
                    )
                ) {
                    Text(
                        text = "Cancelar"
                    )
                }
            }
        }
    }

    if (alertDialogEmail.value) {
        AlertDialog(
            onDismissRequest = { alertDialogEmail.value = false },
            title = {
                Text(
                    text = "ERROR"
                )
            },
            text = {
                Text(
                    text = "El email introducido NO es válido"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    alertDialogEmail.value = false
                }) {
                    Text(
                        text = "OK"
                    )
                }
            }
        )
    }

    if (alertDialogPassword.value) {
        AlertDialog(
            onDismissRequest = { alertDialogPassword.value = false },
            title = {
                Text(
                    text = "ERROR"
                )
            },
            text = {
                Text(
                    text = "La contraseña introducida NO es válida"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    alertDialogPassword.value = false
                }) {
                    Text(
                        text = "OK"
                    )
                }
            }
        )
    }

    if (alertDialogEqualPas.value) {
        AlertDialog(
            onDismissRequest = { alertDialogEqualPas.value = false },
            title = {
                Text(
                    text = "ERROR"
                )
            },
            text = {
                Text(
                    text = "Las contraseñas NO coinciden"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    alertDialogEqualPas.value = false
                }) {
                    Text(
                        text = "OK"
                    )
                }
            }
        )
    }
}

