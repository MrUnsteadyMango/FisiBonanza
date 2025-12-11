package com.example.fisibonanza.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fisibonanza.data.repository.AuthRepository
import com.example.fisibonanza.nav.Routes
import com.example.fisibonanza.ui.components.OutlineInput
import com.example.fisibonanza.ui.components.PrimaryButton
import com.example.fisibonanza.ui.components.Spacing
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(
    navController: NavController
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(Spacing.xl),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Iniciar sesión", fontSize = 28.sp, fontWeight = FontWeight.Bold)

            Spacer(Modifier.height(Spacing.xl))

            OutlineInput(
                value = email,
                onValueChange = { email = it },
                placeholder = "Email"
            )
            Spacer(Modifier.height(Spacing.md))

            OutlineInput(
                value = password,
                onValueChange = { password = it },
                placeholder = "Contraseña",
                isPassword = true
            )

            Spacer(Modifier.height(Spacing.xl))

            if (error.isNotEmpty()) {
                Text(error, color = MaterialTheme.colorScheme.error)
                Spacer(Modifier.height(Spacing.md))
            }

            PrimaryButton(
                text = "Entrar",
                onClick = {
                    scope.launch {
                        AuthRepository.loginWithEmail(
                            email = email,
                            password = password,
                            onSuccess = {
                                navController.navigate(Routes.Dashboard) {
                                    popUpTo(Routes.Login) { inclusive = true }
                                }
                            },
                            onError = { error = it }
                        )
                    }
                }
            )

            Spacer(Modifier.height(Spacing.lg))

            TextButton(onClick = { navController.navigate(Routes.Register) }) {
                Text("No tengo cuenta, registrarme")
            }
        }
    }
}