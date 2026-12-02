package com.sonora.appsonora

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun SonoraApp(authViewModel: AuthViewModel = viewModel()) {
    val state by authViewModel.state.collectAsState()

    SonoraTheme {
        Surface(Modifier.fillMaxSize()) {
            if (state.user != null) {
                SignedInScreen(
                    email = state.user?.email ?: "",
                    role = state.role,
                    onRoleChange = authViewModel::setRole,
                    onSignOut = authViewModel::signOut
                )
            } else {
                AuthScreen(state, authViewModel)
            }
        }
    }
}

@Composable
fun AuthScreen(state: AuthState, authViewModel: AuthViewModel) {
    var email = state.email
    var password = state.password

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Sonora Music", style = MaterialTheme.typography.headlineLarge)
        Text("Artists and listeners", modifier = Modifier.padding(top = 8.dp, bottom = 24.dp))

        OutlinedTextField(
            value = email,
            onValueChange = authViewModel::updateEmail,
            label = { Text("Email") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = password,
            onValueChange = authViewModel::updatePassword,
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
        )

        Text("Account type", modifier = Modifier.padding(top = 16.dp))
        RoleSelector(state.role, authViewModel::setRole)

        if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.padding(top = 16.dp))
        } else {
            Button(
                onClick = authViewModel::signIn,
                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
            ) { Text("Sign in") }
            OutlinedButton(
                onClick = authViewModel::createAccount,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
            ) { Text("Create account") }
        }

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 12.dp)) }
    }
}

@Composable
fun RoleSelector(role: AccountRole, onRoleChange: (AccountRole) -> Unit) {
    androidx.compose.foundation.layout.Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 8.dp)) {
        OutlinedButton(onClick = { onRoleChange(AccountRole.LISTENER) }, enabled = role != AccountRole.LISTENER) { Text("Listener") }
        OutlinedButton(onClick = { onRoleChange(AccountRole.ARTIST) }, enabled = role != AccountRole.ARTIST) { Text("Artist") }
    }
}

@Composable
fun SignedInScreen(email: String, role: AccountRole, onRoleChange: (AccountRole) -> Unit, onSignOut: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("Welcome to Sonora Music", style = MaterialTheme.typography.headlineMedium)
        Text(email, modifier = Modifier.padding(top = 12.dp))
        Text("Role: ${role.label}", modifier = Modifier.padding(top = 8.dp))
        RoleSelector(role, onRoleChange)
        OutlinedButton(onClick = onSignOut, modifier = Modifier.padding(top = 24.dp)) { Text("Sign out") }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun AuthPreview() {
    SonoraTheme { Surface(Modifier.fillMaxSize()) { AuthScreen(AuthState(), AuthViewModel()) } }
}
