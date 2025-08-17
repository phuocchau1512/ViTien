package com.example.vitien.presentation.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.vitien.presentation.theme.black
import com.example.vitien.presentation.theme.darkGreen
import com.example.vitien.presentation.theme.white
import com.example.vitien.presentation.viewmodels.DataViewModel
import com.example.vitien.utils.navItems

// UI model (color là Color, khác với DataViewModel)
data class UiCategoryStat(val name: String, val value: Float, val color: Color)

@Composable
fun ExpenseStatsScreen(data: List<UiCategoryStat>) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Phân bổ chi tiêu", fontWeight = FontWeight.SemiBold)

        DonutChartWithCenterText(data = data, totalLabel = "Tháng này")

        LegendSection(data = data)
    }
}

@Composable
fun DonutChartWithCenterText(data: List<UiCategoryStat>, totalLabel: String) {
    val total = data.sumOf { it.value.toDouble() }.toFloat()
    var startAngle = -90f

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val arcSize = Size(size.width * 0.8f, size.height * 0.8f)
            val topLeft = Offset(size.width * 0.1f, size.height * 0.1f)

            data.forEach { stat ->
                val sweep = 360 * (stat.value / total)
                drawArc(
                    color = stat.color,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = 40f)
                )
                startAngle += sweep
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(totalLabel, fontSize = 14.sp, color = Color.Gray)
            Text(
                text = "${total.toInt()} đ",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
        }
    }
}

@Composable
fun LegendSection(data: List<UiCategoryStat>) {
    val total = data.sumOf { it.value.toDouble() }.toFloat()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        data.forEach { stat ->
            val percent = (stat.value / total * 100).toInt()
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(14.dp)
                            .background(stat.color, shape = CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stat.name, fontSize = 14.sp)
                }
                Text(
                    "${percent}% - ${stat.value.toInt()} đ",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun ChartScreen(
    navController: NavController,
    viewModel: DataViewModel = viewModel()
) {
    val stats by viewModel.expenseStats.observeAsState(emptyList())
    val calendar = remember { java.util.Calendar.getInstance() }
    val currentYear = calendar.get(java.util.Calendar.YEAR)
    val currentMonth = calendar.get(java.util.Calendar.MONTH)

    // State loading nằm ở screen
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        isLoading = true
        viewModel.fetchExpenseStats(currentYear, currentMonth)
        // vì fetchExpenseStats gọi callback -> khi dữ liệu về thì LiveData update
        // ta có thể set loading = false tại đây
        // hoặc nếu muốn chắc chắn hơn thì observe stats
    }

    // Khi stats thay đổi thì tắt loading
    LaunchedEffect(stats) {
        isLoading = false
    }

    val uiStats = stats.map {
        UiCategoryStat(
            name = it.name,
            value = it.value,
            color = it.color!!
        )
    }

    var selectedIndex by remember { mutableIntStateOf(2) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedIndex == index,
                        onClick = {
                            selectedIndex = index
                            when (index) {
                                0 -> navController.navigate("home") {
                                    popUpTo("home") { inclusive = true }
                                }
                                1 -> navController.navigate("transactions") {
                                    popUpTo("transactions") { inclusive = false }
                                    launchSingleTop = true
                                }
                                2 -> {}
                            }
                        },
                        icon = {
                            Icon(
                                painter = painterResource(id = item.iconRes),
                                contentDescription = item.contentDesc
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = white,
                            unselectedIconColor = black,
                            indicatorColor = darkGreen
                        )
                    )
                }
            }
        },
        containerColor = Color(0xFFF5F5F5)
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            when {
                isLoading -> {
                    CircularProgressIndicator(color = darkGreen)
                }
                uiStats.isEmpty() -> {
                    Text("Không có dữ liệu chi tiêu", color = Color.Gray)
                }
                else -> {
                    ExpenseStatsScreen(data = uiStats)
                }
            }
        }
    }
}
