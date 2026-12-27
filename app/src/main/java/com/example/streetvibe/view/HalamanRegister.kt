package com.example.streetvibe.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.streetvibe.R
import com.example.streetvibe.viewmodel.AuthViewModel

@Composable
fun HalamanRegister(
    viewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState = viewModel.uiState
    val form = uiState.registerForm
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmVisible by remember { mutableStateOf(false) }

    val padScreen = dimensionResource(R.dimen.padding_large)
    val spaceMed = dimensionResource(R.dimen.spacing_medium)
    val spaceSmall = dimensionResource(R.dimen.spacing_small)

    Scaffold(modifier = modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = padScreen, vertical = padScreen),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.title_register),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(spaceMed))

            uiState.errorMessage?.let { err ->
                Text(
                    text = err,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = spaceMed)
                )
            }

            // Nama Lengkap
            OutlinedTextField(
                value = form.nama,
                onValueChange = viewModel::onRegisterNamaChange,
                label = { Text(stringResource(R.string.label_nama)) },
                isError = form.namaErrorRes != null,
                supportingText = {
                    form.namaErrorRes?.let { resId ->
                        Text(
                            text = stringResource(resId),
                            modifier = Modifier.padding(top = spaceSmall / 2, bottom = spaceSmall / 2)
                        )
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(spaceSmall))

            // Email
            OutlinedTextField(
                value = form.email,
                onValueChange = viewModel::onRegisterEmailChange,
                label = { Text(stringResource(R.string.label_email)) },
                isError = form.emailErrorRes != null,
                supportingText = {
                    form.emailErrorRes?.let { resId ->
                        Text(
                            text = stringResource(resId),
                            modifier = Modifier.padding(top = spaceSmall / 2, bottom = spaceSmall / 2)
                        )
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(spaceSmall))

            // No. HP (Digit-Only)
            OutlinedTextField(
                value = form.noHp,
                onValueChange = viewModel::onRegisterNoHpChange,
                label = { Text(stringResource(R.string.label_no_hp)) },
                isError = form.noHpErrorRes != null,
                supportingText = {
                    val helperText = form.noHpErrorRes?.let { stringResource(it) }
                        ?: stringResource(R.string.helper_no_hp)
                    Text(
                        text = helperText,
                        modifier = Modifier.padding(top = spaceSmall / 2, bottom = spaceSmall / 2)
                    )
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(spaceSmall))

            // Alamat
            OutlinedTextField(
                value = form.alamat,
                onValueChange = viewModel::onRegisterAlamatChange,
                label = { Text(stringResource(R.string.label_alamat)) },
                maxLines = 3,
                supportingText = {},
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(spaceSmall))

            // Kata Sandi
            OutlinedTextField(
                value = form.password,
                onValueChange = viewModel::onRegisterPasswordChange,
                label = { Text(stringResource(R.string.label_password)) },
                isError = form.passwordErrorRes != null,
                supportingText = {
                    val helperText = form.passwordErrorRes?.let { stringResource(it) }
                        ?: stringResource(R.string.helper_password)
                    Text(
                        text = helperText,
                        modifier = Modifier.padding(top = spaceSmall / 2, bottom = spaceSmall / 2)
                    )
                },
                singleLine = true,
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Default.VisibilityOff
                            } else {
                                Icons.Default.Visibility
                            },
                            contentDescription = stringResource(R.string.cd_toggle_password)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(spaceSmall))

            // Konfirmasi Kata Sandi
            OutlinedTextField(
                value = form.konfirmasiPassword,
                onValueChange = viewModel::onRegisterKonfirmasiPasswordChange,
                label = { Text(stringResource(R.string.label_konfirmasi_password)) },
                isError = form.konfirmasiPasswordErrorRes != null,
                supportingText = {
                    form.konfirmasiPasswordErrorRes?.let { resId ->
                        Text(
                            text = stringResource(resId),
                            modifier = Modifier.padding(top = spaceSmall / 2, bottom = spaceSmall / 2)
                        )
                    }
                },
                singleLine = true,
                visualTransformation = if (confirmVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    IconButton(onClick = { confirmVisible = !confirmVisible }) {
                        Icon(
                            imageVector = if (confirmVisible) {
                                Icons.Default.VisibilityOff
                            } else {
                                Icons.Default.Visibility
                            },
                            contentDescription = stringResource(R.string.cd_toggle_password)
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (!uiState.isLoading) viewModel.register(onRegisterSuccess)
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(spaceSmall))

            // Pilihan Role
            Text(
                text = stringResource(R.string.label_role),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(spaceSmall))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(spaceSmall)
            ) {
                FilterChip(
                    selected = form.role == "buyer",
                    onClick = { viewModel.onRegisterRoleChange("buyer") },
                    label = { Text(stringResource(R.string.role_buyer)) },
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = form.role == "seller",
                    onClick = { viewModel.onRegisterRoleChange("seller") },
                    label = { Text(stringResource(R.string.role_seller)) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(spaceMed))

            Button(
                onClick = { viewModel.register(onRegisterSuccess) },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.button_height))
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size_medium)),
                        strokeWidth = dimensionResource(R.dimen.divider_thickness) * 2,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(stringResource(R.string.btn_register))
                }
            }

            Spacer(modifier = Modifier.height(spaceSmall))

            TextButton(
                onClick = {
                    viewModel.clearMessages()
                    onNavigateToLogin()
                }
            ) {
                Text(stringResource(R.string.link_to_login))
            }
        }
    }
}