package com.example.vitien.presentation.screens

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.vitien.domain.model.Transaction
import com.example.vitien.presentation.theme.black
import com.example.vitien.presentation.theme.darkGreen
import com.example.vitien.presentation.theme.white
import com.example.vitien.presentation.viewmodels.DataViewModel
import com.example.vitien.utils.getCategoryNameById
import com.example.vitien.utils.navItems
import com.google.firebase.Timestamp
import java.util.Calendar


@Composable
fun TransactionScreen(
    navController: NavController,
    viewModel: DataViewModel = viewModel()
) {
    // LiveData từ ViewModel
    val recentTransactions by viewModel.recentTransactions.observeAsState(emptyList())
    val searchResults by viewModel.searchResults.observeAsState(emptyList())

    // UI state trong màn hình
    var isLoading by remember { mutableStateOf(true) }
    var selectedBottomIndex by remember { mutableIntStateOf(1) }
    var selectedIndex by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var activeQuery by remember { mutableStateOf("") } // chỉ update khi enter

    // Lấy dữ liệu ban đầu
    LaunchedEffect(Unit) {
        isLoading = true
        viewModel.fetchRecentTransactions(limit = 20) {
            isLoading = false
        }
    }

    // Chọn list hiển thị (search hoặc mặc định)
    val baseList = if (activeQuery.isEmpty()) recentTransactions else searchResults
    val filteredItems = when (selectedIndex) {
        1 -> baseList.filter { it.type == 0 }
        2 -> baseList.filter { it.type == 1 }
        else -> baseList
    }

    // Group by month
    val groupedByMonth = filteredItems.groupBy { t ->
        t.date?.toDate()?.let {
            val cal = Calendar.getInstance().apply { time = it }
            "Tháng ${cal.get(Calendar.MONTH) + 1}/${cal.get(Calendar.YEAR)}"
        } ?: "Không rõ thời gian"
    }

    Scaffold(
        containerColor = white,
        bottomBar = {
            NavigationBar(containerColor = white) {
                navItems.forEachIndexed { index, item ->
                    NavigationBarItem(
                        selected = selectedBottomIndex == index,
                        onClick = {
                            when (index) {
                                0 -> navController.navigate("home") {
                                    popUpTo("home") { inclusive = true } // Xóa tất cả, chỉ còn Home
                                    launchSingleTop = true
                                }
                                1 -> {}
                                2 -> navController.navigate("chart") {
                                    popUpTo("home") { inclusive = false }
                                    launchSingleTop = true
                                }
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
                            selectedIconColor = black,
                            unselectedIconColor = black,
                            indicatorColor = darkGreen
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(white)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(darkGreen),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Danh sách thu chi",
                    color = white,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(15.dp))

            // Search box
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Tìm kiếm", color = Color.Gray) },
                    singleLine = true,
                    shape = RoundedCornerShape(20.dp),
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = {
                                searchQuery = ""
                                activeQuery = ""
                                isLoading = true
                                viewModel.fetchRecentTransactions(20) {
                                    isLoading = false
                                }
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Xóa tìm kiếm",
                                    tint = Color.Gray
                                )
                            }
                        }
                    },
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF5F5F5),
                        unfocusedContainerColor = Color(0xFFF5F5F5),
                        cursorColor = darkGreen,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = black,
                        unfocusedTextColor = black
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .padding(16.dp),
                    keyboardOptions = KeyboardOptions.Default.copy(
                        imeAction = androidx.compose.ui.text.input.ImeAction.Search
                    ),
                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                        onSearch = {
                            activeQuery = searchQuery
                            isLoading = true
                            viewModel.searchTransactions(searchQuery) {
                                isLoading = false
                            }
                        }
                    )
                )

                Spacer(modifier = Modifier.width(8.dp))

            }

            // Tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TabChip("Tất cả", selectedIndex == 0) { selectedIndex = 0 }
                    TabChip("Chi tiêu", selectedIndex == 1) { selectedIndex = 1 }
                    TabChip("Thu nhập", selectedIndex == 2) { selectedIndex = 2 }
                }
            }

            DateRangeQuery { start, end ->
                isLoading = true
                viewModel.fetchTransactionsByDateRange(start, end) {
                    isLoading = false
                }
            }


            // Content
            Box(modifier = Modifier.fillMaxSize()) {
                when {
                    isLoading -> {
                        CircularProgressIndicator(
                            color = darkGreen,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    filteredItems.isEmpty() -> {
                        Text(
                            text = "Bạn chưa có giao dịch nào",
                            color = Color.Gray,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }

                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize()
                        ) {
                            groupedByMonth.forEach { (monthYear, transactions) ->
                                item {
                                    Text(
                                        text = monthYear,
                                        color = darkGreen,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                    )
                                }
                                items(transactions) { t ->
                                    TransactionItem(t) { clickedTransaction ->
                                        navController.navigate("editTransaction/${clickedTransaction.id}")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}



@Composable
fun TabChip(text: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .background(
                if (selected) darkGreen else Color(0xFFF5F5F5),
                RoundedCornerShape(20.dp)
            )
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .then(Modifier
                .padding(horizontal = 4.dp)
                .padding(vertical = 2.dp)
                .clickable { onClick() })
    ) {
        Text(
            text = text,
            color = if (selected) white else black,
            fontSize = 14.sp
        )
    }
}





@Composable
fun TransactionItem(
    t: Transaction,
    onClick: (Transaction) -> Unit
) {
    val priceColor = if (t.type == 1) Color(0xFF2E7D32) else Color(0xFFC62828)
    val formattedDate = t.date?.toDate()?.let {
        java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()).format(it)
    } ?: ""
    val categoryName = getCategoryNameById(t.categoryId)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .background(Color.White, RoundedCornerShape(12.dp))
            .border(width = 1.dp, color = black, shape = RoundedCornerShape(12.dp))
            .clickable { onClick(t) }
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = t.name,
                    color = darkGreen,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "$categoryName • $formattedDate",
                    color = black,
                    fontSize = 14.sp
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "%,d đ".format(t.amount),
                    color = priceColor,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Chi tiết",
                    tint = black,
                    modifier = Modifier
                        .size(20.dp)
                        .padding(end = 0.dp)
                )
            }
        }
    }
}

@Composable
fun DateRangeQuery(
    onQuery: (Timestamp, Timestamp) -> Unit
) {
    val context = LocalContext.current
    val sdf = remember { java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault()) }

    var fromDate by remember { mutableStateOf<String?>(null) }
    var toDate by remember { mutableStateOf<String?>(null) }

    val fromDatePicker = remember {
        DatePickerDialog(
            context,
            { _, year, month, day ->
                fromDate = "%02d/%02d/%d".format(day, month + 1, year)
            },
            Calendar.getInstance().get(Calendar.YEAR),
            Calendar.getInstance().get(Calendar.MONTH),
            Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        )
    }

    val toDatePicker = remember {
        DatePickerDialog(
            context,
            { _, year, month, day ->
                toDate = "%02d/%02d/%d".format(day, month + 1, year)
            },
            Calendar.getInstance().get(Calendar.YEAR),
            Calendar.getInstance().get(Calendar.MONTH),
            Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            DateBox(
                label = "Từ ngày",
                date = fromDate ?: "Chọn ngày",
                onClick = { fromDatePicker.show() },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(12.dp))
            DateBox(
                label = "Đến ngày",
                date = toDate ?: "Chọn ngày",
                onClick = { toDatePicker.show() },
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = darkGreen, shape = RoundedCornerShape(8.dp))
                .clickable {
                    if (fromDate != null && toDate != null) {
                        val startDate = sdf.parse(fromDate!!)
                        val endDate = sdf.parse(toDate!!)

                        if (startDate != null && endDate != null) {
                            if (endDate <= startDate) {
                                Toast.makeText(context, "Ngày kết thúc phải lớn hơn ngày bắt đầu", Toast.LENGTH_SHORT).show()
                                return@clickable
                            }

                            val diffDays = (endDate.time - startDate.time) / (1000 * 60 * 60 * 24)
                            if (diffDays > 10) {
                                Toast.makeText(context, "Khoảng ngày không được vượt quá 10 ngày", Toast.LENGTH_SHORT).show()
                                return@clickable
                            }

                            val startTs = Timestamp(startDate)
                            val endTs = Timestamp(endDate)

                            onQuery(startTs, endTs)
                        }
                    } else {
                        Toast.makeText(context, "Vui lòng chọn đủ khoảng ngày", Toast.LENGTH_SHORT).show()
                    }
                }
                .padding(vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Truy vấn", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}


@Composable
fun DateBox(
    label: String,
    date: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .border(1.dp, Color.Gray, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(12.dp)
    ) {
        Text(text = label, color = Color.Gray, fontSize = 12.sp)
        Text(text = date, fontSize = 14.sp, fontWeight = FontWeight.Medium)
    }
}





