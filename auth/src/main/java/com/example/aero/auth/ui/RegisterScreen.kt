package com.example.aero.auth.ui

import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.aero.auth.R
import com.example.aero.auth.viewmodel.AuthViewModel
import com.example.aero.core.R as CoreR
import com.example.aero.core.state.UiState
import com.example.aero.core.ui.LabeledTextField
import com.example.aero.core.ui.LoadingView
import com.example.aero.core.ui.PrimaryActionButton

@Composable
fun RegisterRoute(
    viewModel: AuthViewModel = hiltViewModel(),
    onSignIn: () -> Unit
) {
    val state by viewModel.authState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(state) {
        when (val authState = state) {
            is UiState.Error -> {
                Toast.makeText(context, authState.message, Toast.LENGTH_SHORT).show()
            }
            else -> {}
        }
    }

    RegisterScreen(
        isLoading = state is UiState.Loading,
        onRegister = viewModel::register,
        onGoogleAccount = viewModel::googleSignIn,
        onSignIn = onSignIn
    )
}

@Composable
fun RegisterScreen(
    isLoading: Boolean,
    onRegister: (String, String, String, String) -> Unit,
    onGoogleAccount: (Context) -> Unit,
    onSignIn: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current

    Scaffold { padding ->
        Box(Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(CoreR.drawable.flight),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )

            Spacer(Modifier.height(24.dp))
            Text(
                stringResource(R.string.create_your_account),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground
            )

            Spacer(Modifier.height(28.dp))
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                LabeledTextField(
                    label = stringResource(R.string.name),
                    value = name,
                    placeholder = stringResource(R.string.enter_name),
                    leadingIcon = CoreR.drawable.ic_profile,
                    onValueChange = { name = it }
                )
                LabeledTextField(
                    label = stringResource(R.string.phone),
                    value = phone,
                    placeholder = stringResource(R.string.enter_phone),
                    leadingIconVector = Icons.Default.Phone,
                    onValueChange = { phone = it }
                )
                LabeledTextField(
                    label = stringResource(R.string.email),
                    value = email,
                    placeholder = stringResource(R.string.enter_email),
                    leadingIconVector = Icons.Default.Email,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    onValueChange = { email = it }
                )
                LabeledTextField(
                    label = stringResource(R.string.password),
                    value = password,
                    placeholder = stringResource(R.string.enter_password),
                    leadingIconVector = Icons.Default.Lock,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    onValueChange = { password = it }
                )

                PrimaryActionButton(
                    text = stringResource(R.string.create_account),
                    showArrow = false,
                    onClick = { onRegister(name, email, phone, password) }
                )

                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    Text(stringResource(R.string.or), Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.outline)
                    HorizontalDivider(Modifier.weight(1f), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                }

                OutlinedButton(
                    onClick = { onGoogleAccount(context) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_google),
                        contentDescription = null,
                        modifier = Modifier.height(20.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.continue_with_google), fontWeight = FontWeight.Bold)
                }
            }

            Spacer(Modifier.height(24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    stringResource(R.string.already_have_account),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                )
                TextButton(onClick = onSignIn) {
                    Text(
                        stringResource(R.string.sign_in),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
            if (isLoading) {
                LoadingView()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun RegisterScreenPreview() {
    RegisterScreen(
        isLoading = false,
        onRegister = { _, _, _, _ -> },
        onGoogleAccount = {},
        onSignIn = {}
    )
}
