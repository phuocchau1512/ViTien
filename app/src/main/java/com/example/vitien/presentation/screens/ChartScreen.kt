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
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import com.example.vitien.utils.formatLargeVnd
import com.example.vitien.utils.navItems


// UI model (color là Color, khác với DataViewModel)
data class UiCategoryStat(val name: String, val value: Float, val color: Color)

@Composable
fun ExpenseStatsScreen(data: List<UiCategoryStat>, totalLabel: String) {
    Column(
        modifier = Modifier
            .fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        Spacer(modifier = Modifier.height(15.dp))

        DonutChartWithCenterText(data = data, totalLabel = totalLabel)

        Spacer(modifier = Modifier.height(15.dp))

        Text(
            text = "Chi tiết các mục:",
            color = black,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(5.dp))
        LegendSection(data = data)
    }
}

@Composable
fun DonutChartWithCenterText(data: List<UiCategoryStat>, totalLabel: String) {
    val total = data.sumOf { it.value.toDouble() }.toFloat()
    var startAngle = -90f

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(220.dp)) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            // Giữ nguyên size thật của Canvas
            val strokeWidth = 60f

            // Làm vòng tròn to ra một chút thay vì thu nhỏ (0.8f)
            val arcSize = Size(size.width * 0.9f, size.height * 0.9f)

            // Căn giữa lại (vì 0.9f nên chỉ dịch 0.05f thay vì 0.1f)
            val topLeft = Offset(size.width * 0.05f, size.height * 0.05f)

            data.forEach { stat ->
                val sweep = 360 * (stat.value / total)
                drawArc(
                    color = stat.color,
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth)
                )
                startAngle += sweep
            }
        }


        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(totalLabel, fontSize = 14.sp, color = Color.Gray)
            Text(
                text = formatLargeVnd(total.toLong()),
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp), // cách 2 bên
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
                    "${percent}% - ${formatLargeVnd(stat.value.toLong())}",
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
   /* val stats by viewModel.expenseStats.observeAsState(emptyList())*/
    val calendar = remember { java.util.Calendar.getInstance() }
    val currentYear = calendar.get(java.util.Calendar.YEAR)
    val currentMonth = calendar.get(java.util.Calendar.MONTH)
    val currentWeek = calendar.get(java.util.Calendar.WEEK_OF_YEAR)

    val stats by viewModel.expenseStats.observeAsState(emptyList())
    val isLoading by viewModel.isLoading.observeAsState(true)

    /*var isLoading by remember { mutableStateOf(true) }*/

    // 0 = Tuần, 1 = Tháng
    var selectedTab by remember { mutableIntStateOf(1) }

    LaunchedEffect(selectedTab) {
        if (selectedTab == 0) {
            viewModel.fetchExpenseStatsThisWeek()
        } else {
            viewModel.fetchExpenseStats(currentYear, currentMonth)
        }
    }





    /*LaunchedEffect(stats) {
        isLoading = false
    }*/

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
                                    popUpTo("home") { inclusive = true } // Xóa tất cả, chỉ còn Home
                                    launchSingleTop = true
                                }
                                1 -> navController.navigate("transactions") {
                                    popUpTo("home") { inclusive = false } // Giữ Home, xóa màn hình khác
                                    launchSingleTop = true
                                }
                                2 -> {}
                                3 -> navController.navigate("setting") {
                                    popUpTo("home") { inclusive = false }
                                    launchSingleTop = true
                                }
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
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(darkGreen),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Phân bổ chi tiêu",
                    color = white,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            // Tabs
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = darkGreen,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        3.dp,
                        darkGreen
                    )
                }
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Tuần", fontWeight = FontWeight.Bold) }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Tháng", fontWeight = FontWeight.Bold) }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(color = darkGreen)
                    }
                    uiStats.isEmpty() -> {
                        val message = if (selectedTab == 0) {
                            "Chưa có chi tiêu trong tuần"
                        } else {
                            "Chưa có chi tiêu trong tháng"
                        }
                        Text(message, color = Color.Gray)
                    }
                    else -> {
                        val label = if (selectedTab == 0) "Tuần này" else "Tháng này"
                        ExpenseStatsScreen(
                            data = uiStats.map { it.copy() }.toList(),
                            totalLabel = label
                        )
                    }
                }
            }
        }
    }
}

