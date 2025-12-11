package com.example.fisibonanza.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fisibonanza.data.model.Transaction
import com.example.fisibonanza.data.repository.AuthRepository
import com.example.fisibonanza.data.repository.TransactionRepository
import com.example.fisibonanza.ui.components.TransactionItem
import com.example.fisibonanza.ui.components.Spacing
import kotlinx.coroutines.launch
import com.example.fisibonanza.R
import com.example.fisibonanza.nav.Routes
import com.example.fisibonanza.ui.theme.verde
import com.example.fisibonanza.ui.theme.rojo
import kotlin.math.absoluteValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(navController: NavController) {
    val uid = AuthRepository.getCurrentUserId() ?: return
    val scope = rememberCoroutineScope()

    var transactions by remember { mutableStateOf<List<Transaction>>(emptyList()) }
    var filterType by remember { mutableStateOf("all") } // "all", "income", "expense"

    LaunchedEffect(filterType) {
        scope.launch {
            val all = TransactionRepository.getAllTransactions(uid)
            transactions = when (filterType) {
                "income" -> all.filter { it.type == "income" }
                "expense" -> all.filter { it.type == "expense" }
                else -> all
            }
        }
    }

    val filteredTotal = transactions.sumOf {
        if (it.type == "income") it.amount else -it.amount
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Movimientos", fontWeight = FontWeight.Bold) },
                actions = {
                    var expanded by remember { mutableStateOf(false) }
                    IconButton(onClick = { expanded = true }) {
                        Icon(
                            painter = painterResource(R.drawable.icon_filter),
                            contentDescription = "Filtro",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                        DropdownMenuItem(
                            text = { Text("Todos") },
                            onClick = { filterType = "all"; expanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Ingresos") },
                            onClick = { filterType = "income"; expanded = false }
                        )
                        DropdownMenuItem(
                            text = { Text("Gastos") },
                            onClick = { filterType = "expense"; expanded = false }
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Routes.AddTransaction) },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(painter = painterResource(R.drawable.icon_add), contentDescription = "Agregar transacción")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Resumen rápido del filtro
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(Spacing.xl),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier.padding(Spacing.lg),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when (filterType) {
                            "income" -> "Ingresos totales:      "
                            "expense" -> "Gastos totales:       "
                            else -> "Balance neto:      "
                        },
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = "$${String.format("%.2f", filteredTotal.absoluteValue)}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            filterType == "income" -> verde
                            filterType == "expense" -> rojo
                            filteredTotal >= 0 -> verde
                            else -> rojo
                        }
                    )
                }
            }

            if (transactions.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Aún no hay movimientos",
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                        Spacer(Modifier.height(Spacing.md))
                        Text(
                            text = "¡Empieza a registrar tu bonanza!",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(Spacing.md)
                ) {
                    items(transactions) { transaction ->
                        TransactionItem(transaction = transaction)
                    }
                }
            }
        }
    }
}