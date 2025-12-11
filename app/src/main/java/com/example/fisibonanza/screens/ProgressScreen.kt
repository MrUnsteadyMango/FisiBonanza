package com.example.fisibonanza.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fisibonanza.data.repository.AuthRepository
import com.example.fisibonanza.data.repository.TransactionRepository
import com.example.fisibonanza.ui.components.Spacing
import com.example.fisibonanza.ui.theme.amarillo
import com.example.fisibonanza.ui.theme.azul
import com.example.fisibonanza.ui.theme.celeste
import com.example.fisibonanza.ui.theme.marron
import com.example.fisibonanza.ui.theme.morado
import com.example.fisibonanza.ui.theme.naranja
import com.example.fisibonanza.ui.theme.verde
import com.example.fisibonanza.ui.theme.rojo
import com.example.fisibonanza.ui.theme.rosado
import com.github.tehras.charts.line.LineChart
import com.github.tehras.charts.line.LineChartData
import com.github.tehras.charts.line.renderer.line.SolidLineDrawer
import com.github.tehras.charts.line.renderer.point.FilledCircularPointDrawer
import com.github.tehras.charts.line.renderer.xaxis.SimpleXAxisDrawer
import com.github.tehras.charts.line.renderer.yaxis.SimpleYAxisDrawer
import com.github.tehras.charts.piechart.PieChart
import com.github.tehras.charts.piechart.PieChartData
import com.github.tehras.charts.piechart.animation.simpleChartAnimation
import com.github.tehras.charts.piechart.renderer.SimpleSliceDrawer
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen() {
    val uid = AuthRepository.getCurrentUserId() ?: return
    val scope = rememberCoroutineScope()

    data class SliceWithLabel(
        val slice: PieChartData.Slice,
        val label: String
    )

    var monthlyBalanceData by remember { mutableStateOf<List<LineChartData.Point>>(emptyList()) }
    var expenseByCategory by remember { mutableStateOf<List<SliceWithLabel>>(emptyList()) }
    var totalIncome by remember { mutableStateOf(0.0) }
    var totalExpense by remember { mutableStateOf(0.0) }

    LaunchedEffect(Unit) {
        scope.launch {
            val allTransactions = TransactionRepository.getAllTransactions(uid)

            // Calcular balance acumulado por mes
            val balanceMap = mutableMapOf<String, Double>()
            val dayFormat = SimpleDateFormat("dd MMM", Locale.getDefault())

            val dailyData = allTransactions
                .sortedBy { it.date }
                .map { trans ->
                    val change = if (trans.type == "income") trans.amount else -trans.amount
                    change
                }
                .runningReduce { acc, d -> acc + d }   // acumulado
                .mapIndexed { index, balance ->
                    val dateLabel = dayFormat.format(allTransactions[index].date!!)
                    LineChartData.Point(balance.toFloat(), dateLabel)
                }

            monthlyBalanceData = if (dailyData.size >= 2) dailyData else monthlyBalanceData


            // Gastos por categoría (simplificado)
            val categoryMap = mutableMapOf<String, Double>()
            allTransactions.filter { it.type == "expense" }.forEach { trans ->
                val cat = trans.category.ifBlank { "Otro" }
                categoryMap[cat] = categoryMap.getOrDefault(cat, 0.0) + trans.amount
            }

            val colors = listOf(
                morado, celeste, marron, amarillo, rosado, azul
            )

            expenseByCategory = categoryMap.entries.mapIndexed { index, (cat, amount) ->
                SliceWithLabel(
                    slice = PieChartData.Slice(
                        value = amount.toFloat(),
                        color = colors[index % colors.size]
                    ),
                    label = cat
                )
            }

            totalIncome = allTransactions.filter { it.type == "income" }.sumOf { it.amount }
            totalExpense = allTransactions.filter { it.type == "expense" }.sumOf { it.amount }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.xl)
    ) {
        Text(
            text = "Progreso Financiero",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(Modifier.height(Spacing.xl))

        // Resumen rápido
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            SummaryStat(title = "Ingresos totales", amount = totalIncome, color = verde)
            SummaryStat(title = "Gastos totales", amount = totalExpense, color = rojo)
            SummaryStat(title = "Balance", amount = totalIncome - totalExpense, color = MaterialTheme.colorScheme.primary)
        }

        Spacer(Modifier.height(Spacing.xxl))

        // Gráfico de línea: Balance acumulado por mes
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(Spacing.lg)) {
                Text("Evolución del balance", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                Spacer(Modifier.height(Spacing.md))

                if (monthlyBalanceData.isEmpty()) {
                    Box(modifier = Modifier.height(200.dp), contentAlignment = Alignment.Center) {
                        Text("Aún no hay datos suficientes", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                } else {
                    LineChart(
                        linesChartData = listOf(
                            LineChartData(
                                points = monthlyBalanceData,
                                lineDrawer = SolidLineDrawer(thickness = 6.dp, color = naranja)
                            )
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(250.dp),
                        animation = simpleChartAnimation(),
                        pointDrawer = FilledCircularPointDrawer(color = MaterialTheme.colorScheme.primary),
                        xAxisDrawer = SimpleXAxisDrawer(),
                        yAxisDrawer = SimpleYAxisDrawer(),
                        horizontalOffset = 5f
                    )
                }
            }
        }

        Spacer(Modifier.height(Spacing.xxl))

        // Gráfico de torta: Gastos por categoría
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(Spacing.lg)) {
                Text("Gastos por categoría", fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
                Spacer(Modifier.height(Spacing.md))

                if (expenseByCategory.isEmpty()) {
                    Box(modifier = Modifier.height(250.dp), contentAlignment = Alignment.Center) {
                        Text("Sin gastos registrados aún", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    }
                } else {
                    PieChart(
                        pieChartData = PieChartData(slices = expenseByCategory.map { it.slice }),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        animation = simpleChartAnimation(),
                        sliceDrawer = SimpleSliceDrawer(sliceThickness = 100f)
                    )

                    Spacer(Modifier.height(Spacing.md))
                    expenseByCategory.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .background(item.slice.color, MaterialTheme.shapes.small)
                                )
                                Spacer(Modifier.width(Spacing.sm))
                                Text(item.label)
                            }
                            Text("$${String.format("%.2f", item.slice.value)}")
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(80.dp)) // Espacio para BottomBar
    }
}

@Composable
fun SummaryStat(title: String, amount: Double, color: Color) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)),
        modifier = Modifier.width(110.dp)
    ) {
        Column(
            modifier = Modifier.padding(Spacing.md),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontSize = 12.sp, color = color.copy(alpha = 0.8f))
            Spacer(Modifier.height(Spacing.xs))
            Text(
                "$${String.format("%.2f", amount)}",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}