package com.example.fisibonanza.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.navigation.NavController
import com.example.fisibonanza.data.model.Transaction
import com.example.fisibonanza.data.repository.AuthRepository
import com.example.fisibonanza.data.repository.TransactionRepository
import com.example.fisibonanza.ui.components.OutlineInput
import com.example.fisibonanza.ui.components.PrimaryButton
import com.example.fisibonanza.ui.components.Spacing
import kotlinx.coroutines.launch
import com.example.fisibonanza.R
import com.example.fisibonanza.ui.theme.verde
import com.example.fisibonanza.ui.theme.rojo

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(navController: NavController) {
    val uid = AuthRepository.getCurrentUserId() ?: run {
        navController.popBackStack()
        return
    }
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var type by remember { mutableStateOf("expense") } // "income" o "expense"
    var amount by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("General") }
    var isSaving by remember { mutableStateOf(false) }

    val categories = listOf(
        "General", "Comida", "Transporte", "Entretenimiento", "Salud",
        "Educación", "Servicios", "Ropa", "Otros"
    )

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Nueva transacción", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(painter = painterResource(R.drawable.icon_back),
                            contentDescription = "Atras",
                            tint = MaterialTheme.colorScheme.onSurface)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(Spacing.xl)
        ) {
            // Selector de tipo
            Text("Tipo de transacción", fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(Spacing.md))
            Row(
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                FilterChip(
                    selected = type == "income",
                    onClick = { type = "income" },
                    label = { Text("Ingreso") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = verde.copy(alpha = 0.2f)
                    )
                )
                FilterChip(
                    selected = type == "expense",
                    onClick = { type = "expense" },
                    label = { Text("Gasto") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = rojo.copy(alpha = 0.2f)
                    )
                )
            }

            Spacer(Modifier.height(Spacing.xl))

            // Monto
            OutlineInput(
                value = amount,
                onValueChange = { if (it.all { char -> char.isDigit() || char == '.' }) amount = it },
                placeholder = "Monto",
                keyboardType = KeyboardType.Number
            )

            Spacer(Modifier.height(Spacing.lg))

            // Descripción
            OutlineInput(
                value = description,
                onValueChange = { description = it },
                placeholder = "Descripción (opcional)"
            )

            Spacer(Modifier.height(Spacing.lg))

            // Categoría
            Text("Categoría", fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(Spacing.sm))

            var expanded by remember { mutableStateOf(false) }
            ExposedDropdownMenuBox(
                expanded = false,
                onExpandedChange = { expanded = !expanded}
            ) {

                TextField(
                    value = category,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .menuAnchor()
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    categories.forEach { cat ->
                        DropdownMenuItem(
                            text = { Text(cat) },
                            onClick = {
                                category = cat
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.height(Spacing.xxl))

            PrimaryButton(
                text = if (isSaving) "Guardando..." else "Guardar transacción",
                onClick = {
                    val monto = amount.toDoubleOrNull()
                    if (monto == null || monto <= 0) {
                        scope.launch {
                            snackbarHostState.showSnackbar("Ingresa un monto válido")
                        }
                        return@PrimaryButton
                    }

                    scope.launch {
                        isSaving = true
                        val transaction = Transaction(
                            amount = monto,
                            type = type,
                            description = description,
                            category = category
                        )
                        TransactionRepository.addTransaction(
                            uid = uid,
                            transaction = transaction,
                            onSuccess = {
                                navController.popBackStack()
                            },
                            onError = { msg ->
                                scope.launch {
                                    snackbarHostState.showSnackbar("Ingresa un monto válido")
                                }
                            }
                        )
                        isSaving = false
                    }
                },
                enabled = !isSaving
            )
        }
    }
}

@Composable
fun OutlineInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "",
    placeholder: String = "",
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = if (label.isNotEmpty()) { { Text(label) } } else null,
        placeholder = if (placeholder.isNotEmpty()) { { Text(placeholder) } } else null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType
        ),
        modifier = Modifier.fillMaxWidth()
    )
}