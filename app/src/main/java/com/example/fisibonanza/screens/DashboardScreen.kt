package com.example.fisibonanza.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.fisibonanza.R
import com.example.fisibonanza.data.model.Transaction
import com.example.fisibonanza.data.repository.AuthRepository
import com.example.fisibonanza.data.repository.TransactionRepository
import com.example.fisibonanza.nav.Routes
import com.example.fisibonanza.ui.components.TransactionItem
import com.example.fisibonanza.ui.components.Spacing
import com.example.fisibonanza.ui.theme.azul
import com.example.fisibonanza.ui.theme.rojo
import com.example.fisibonanza.ui.theme.verde
import kotlinx.coroutines.launch
import okhttp3.Route

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController) {
    val uid = AuthRepository.getCurrentUserId() ?: return
    val scope = rememberCoroutineScope()

    var income by remember { mutableStateOf(0.0) }
    var expense by remember { mutableStateOf(0.0) }
    var recentTransactions by remember { mutableStateOf<List<Transaction>>(emptyList()) }

    LaunchedEffect(Unit) {
        scope.launch {
            val (inc, exp) = TransactionRepository.getMonthlySummary(uid)
            income = inc
            expense = exp
            recentTransactions = TransactionRepository.getAllTransactions(uid).take(6)
        }
    }

    val balance = income - expense

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "FisiBonanza",
                        fontWeight = FontWeight.Bold,
                        fontSize = 22.sp
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(Routes.AddTransaction) },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(painter = painterResource(R.drawable.icon_add),
                    contentDescription = "Agregar transacción",
                    tint = MaterialTheme.colorScheme.onSurface)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Carrusel 1: Resumen mensual
            Text(
                text = "Resumen del mes",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.lg)
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
                contentPadding = PaddingValues(horizontal = Spacing.xl)
            ) {
                item {
                    SummaryCard(title = "Ingresos", amount = income, color = verde)
                }
                item {
                    SummaryCard(title = "Gastos", amount = expense, color = rojo)
                }
                item {
                    SummaryCard(title = "Balance", amount = balance, color = if (balance >= 0) verde else rojo)
                }
            }

            Spacer(Modifier.height(Spacing.xl))

            // Carrusel 2: Últimas transacciones
            Text(
                text = "Últimas transacciones",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.sm)
            )
            if (recentTransactions.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(Spacing.xl),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Aún no hay transacciones", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            } else {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                    contentPadding = PaddingValues(horizontal = Spacing.xl)
                ) {
                    items(recentTransactions.size) { index ->
                        SmallTransactionCard(recentTransactions[index])
                    }
                }
            }

            Spacer(Modifier.height(Spacing.xl))

            // Carrusel 3: Tips de Bonanza
            Text(
                text = "Tips de Bonanza",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.sm)
            )
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(Spacing.lg),
                contentPadding = PaddingValues(horizontal = Spacing.xl)
            ) {
                item { TipCard("Guarda el 10% de tus ingresos") }
                item { TipCard("Evita compras ipulsivas") }
                item { TipCard("Invierte en ti misssmo") }
                item { TipCard("Celebraa cada bonanza") }
            }

            Spacer(Modifier.height(80.dp)) // Espacio para FAB
        }
    }
}

@Composable
fun SummaryCard(title: String, amount: Double, color: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)),
        modifier = Modifier.width(180.dp)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontWeight = FontWeight.Medium, color = color)
            Spacer(Modifier.height(Spacing.sm))
            Text(
                text = "$${String.format("%.2f", amount)}",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}

@Composable
fun SmallTransactionCard(transaction: Transaction) {
    Card(
        modifier = Modifier.width(200.dp)
    ) {
        TransactionItem(transaction = transaction)
    }
}

@Composable
fun TipCard(text: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        modifier = Modifier.width(220.dp)
    ) {
        Box(
            modifier = Modifier.padding(Spacing.xl),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontWeight = FontWeight.Medium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}