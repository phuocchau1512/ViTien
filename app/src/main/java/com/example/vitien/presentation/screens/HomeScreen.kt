package com.example.vitien.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.vitien.R
import com.example.vitien.domain.model.AlertStatus
import com.example.vitien.presentation.theme.black
import com.example.vitien.presentation.theme.darkGreen
import com.example.vitien.presentation.theme.white
import com.example.vitien.presentation.viewmodels.DataViewModel
import com.example.vitien.utils.formatLargeVnd
import com.example.vitien.utils.formatVnd
import com.example.vitien.utils.getCategoryNameById
import com.example.vitien.utils.navItems


@Composable
fun HomeScreen(navController: NavController, viewModel: DataViewModel = viewModel()) {
    val budgets by viewModel.budgets.observeAsState(emptyList())
    val balance by viewModel.monthlyBalance.observeAsState(Triple(0L, 0L, 0L)) // income, expense, total
    val alerts by viewModel.budgetAlerts.observeAsState(emptyList())

    LaunchedEffect(Unit) {
        viewModel.fetchUserInfo()
        viewModel.fetchBudgets()
        viewModel.fetchMonthlyBalance()
        viewModel.fetchBudgetAlerts()
    }

    var selectedIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedIndex == index,
                        onClick = {
                            selectedIndex = index
                            when (index) {
                                0 -> { /* đang ở Home, không cần navigate */ }
                                1 -> navController.navigate("transactions") {
                                    popUpTo("home") { inclusive = false } // Giữ Home
                                    launchSingleTop = true
                                }
                                2 -> navController.navigate("chart") {
                                    popUpTo("home") { inclusive = false } // Giữ Home
                                    launchSingleTop = true
                                }
                                3 -> navController.navigate("setting") {
                                    popUpTo("home") { inclusive = false } // Giữ Home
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
        floatingActionButton =  {
            FloatingActionButton(
                onClick = {
                    navController.navigate("addTransaction")
                },
                containerColor = darkGreen,
                contentColor =  white
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }

        },
        containerColor = Color(0xFFF5F5F5)
    ) {
        Column(
            modifier = Modifier
                .padding(it)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            HeaderWithBalanceSection(viewModel, balance)
            Spacer(modifier = Modifier.height(40.dp))
            NotificationSection(
                notifications = alerts.mapNotNull { alert ->
                    when (alert.status) {
                        AlertStatus.OVER_LIMIT -> "⚠️ ${getCategoryNameById(alert.categoryId)} đã vượt hạn mức! (${
                            formatVnd(
                                alert.spent
                            )
                        }/${formatVnd(alert.limit)})"
                        AlertStatus.NEAR_LIMIT -> "🔔 ${getCategoryNameById(alert.categoryId)} sắp chạm hạn mức (${
                            formatVnd(
                                alert.spent
                            )
                        }/${formatVnd(alert.limit)})"
                        AlertStatus.OVER_HALF -> "🔔 ${getCategoryNameById(alert.categoryId)} đã vượt một nửa (${
                            formatVnd(
                                alert.spent
                            )
                        }/${formatVnd(alert.limit)})"
                        AlertStatus.OK -> null // Không cần thông báo khi ổn
                    }
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
            LimitSection(
                limits = budgets.map { budget ->
                    getCategoryNameById(budget.categoryId) to formatVnd(budget.amount)
                },
                onAddClick = {
                    navController.navigate("addBudgets")
                },
                onEditClick = { index ->
                    val budgetId = budgets[index].id
                    navController.navigate("editBudgets/$budgetId")
                },
                onDeleteClick = { index ->
                    val budgetId = budgets[index].id
                    viewModel.deleteBudget(budgetId)
                }
            )
        }
    }
}

@Composable
fun HeaderWithBalanceSection(
    viewModel: DataViewModel,
    balance: Triple<Long, Long, Long>
) {
    val headerHeight = 250.dp
    val curveHeight = 40.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(headerHeight)
    ) {
        // Vẽ nền cong
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(0f, height - curveHeight.toPx())
                quadraticTo(
                    width / 2, height + curveHeight.toPx(),
                    width, height - curveHeight.toPx()
                )
                lineTo(width, 0f)
                close()
            }

            drawPath(path = path, color = Color(0xFF0F645F))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 16.dp, top = 32.dp),
            verticalArrangement = Arrangement.Top
        ) {
            Text("Xin chào,", color = Color.White, fontSize = 14.sp)
            Text("${viewModel.userInfo?.get("username") as? String}", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }

        // Balance Card trồi lên, đặt gần cuối header
        BalanceCard(
            total = formatLargeVnd(balance.third),
            income = formatLargeVnd(balance.first),
            expenses = formatLargeVnd(balance.second),
            totalValue = balance.third, // để đổi màu theo dư
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp)
                .offset(y = 20.dp)
        )
    }
}

@Composable
fun NotificationSection(
    notifications: List<String> // Danh sách thông báo
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Thông báo:",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.Notifications,
                    contentDescription = "Thông báo",
                    tint = Color.Red,
                    modifier = Modifier.size(24.dp) // chỉ để hiển thị
                )
            }

            // Nội dung có animation
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    if (notifications.isEmpty()) {
                        Text(
                            text = "Không có thông báo nào",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    } else {
                        notifications.forEach { msg ->
                            NotificationItemCard(message = msg)
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationItemCard(
    message: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = null,
                tint = Color.Red,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(message, fontSize = 14.sp, color = Color.Black)
        }
    }
}




@Composable
fun BalanceCard(
    total: String,
    income: String,
    expenses: String,
    modifier: Modifier = Modifier,
    totalValue: Long // thêm để kiểm tra âm/dương
) {
    val totalColor = if (totalValue >= 0) Color(0xFF0F645F) else Color.Red // xanh nếu dư, đỏ nếu thiếu

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Color.White), // nền trắng
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Tổng dư:", color = Color.Black, fontWeight = FontWeight.Bold)
            Text(
                text = total,
                color = totalColor,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Text("Thu Nhập:", color = Color.Black,fontWeight = FontWeight.Bold)
                    Text(income, color = Color(0xFF0F645F), fontWeight = FontWeight.Bold) // xanh
                }
                Column {
                    Text("Chi tiêu:", color = Color.Black,fontWeight = FontWeight.Bold)
                    Text(expenses, color = Color.Red, fontWeight = FontWeight.Bold) // đỏ
                }
            }
        }
    }
}



@Composable
fun LimitSection(
    limits: List<Pair<String, String>>, // Pair<Category, Amount>
    onAddClick: () -> Unit,
    onEditClick: (Int) -> Unit,
    onDeleteClick: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Hạn mức của bạn:",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Thêm hạn mức",
                    tint = darkGreen,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable { onAddClick() }
                )
            }

            // Nội dung có animation
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.padding(top = 8.dp)) {
                    if (limits.isEmpty()) {
                        Text(
                            text = "Chưa có hạn mức nào",
                            color = Color.Gray,
                            fontSize = 14.sp
                        )
                    } else {
                        limits.forEachIndexed { index, limit ->
                            LimitItemCard(
                                category = limit.first,
                                amount = limit.second,
                                onEditClick = { onEditClick(index) },
                                onDeleteClick = { onDeleteClick(index) }
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LimitItemCard(
    category: String,
    amount: String,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9F9)),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .padding(12.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(category, fontWeight = FontWeight.SemiBold)
                Text(amount, color = Color.Black, fontSize = 14.sp)
            }
            Row {
                Icon(
                    painter = painterResource(id = R.drawable.outline_auto_fix_normal_24),
                    contentDescription = "Sửa",
                    tint = Color.Blue,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onEditClick() }
                )
                Spacer(Modifier.width(12.dp))
                Icon(
                    painter = painterResource(id = R.drawable.rounded_block_24),
                    contentDescription = "Xóa",
                    tint = Color.Red,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable { onDeleteClick() }
                )
            }
        }
    }
}



