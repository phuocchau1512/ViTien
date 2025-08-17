package com.example.vitien.presentation.screens



import android.widget.Toast
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.vitien.domain.model.Budgets
import com.example.vitien.presentation.theme.black
import com.example.vitien.presentation.theme.darkGreen
import com.example.vitien.presentation.theme.white
import com.example.vitien.presentation.viewmodels.DataViewModel
import com.example.vitien.utils.cateExItems
import com.example.vitien.utils.formatAmount
import com.example.vitien.utils.getCategoryNameById


@Composable
fun EditBudgetsScreen(navController: NavController, viewModel: DataViewModel, budgetId: String) {
    val budgets by viewModel.budgets.observeAsState(emptyList())
    val budgetToEdit = budgets.first { it.id == budgetId }
    var amount by remember { mutableStateOf("${budgetToEdit.amount}") }
    var selectedCategory by remember { mutableStateOf(getCategoryNameById(budgetToEdit.categoryId)) }
    var isLoading by remember { mutableStateOf(false) }

    val categoryList = cateExItems // 🔥 chỉ dùng chi tiêu
    val context = LocalContext.current

    val isSuccess = viewModel.isSuccess
    val errorMessage = viewModel.errorMessage

    LaunchedEffect(isSuccess) {
        if (isSuccess == true) {
            isLoading = false
            Toast.makeText(context, "Sửa thành công!", Toast.LENGTH_LONG).show()
            viewModel.resetState() // 🔹 Reset sau khi xử lý xong
            navController.navigate("home") {
                popUpTo("home") { inclusive = false }
                launchSingleTop = true
            }
        } else if (isSuccess == false && errorMessage != null) {
            isLoading = false
            Toast.makeText(context, "Lỗi: $errorMessage", Toast.LENGTH_LONG).show()
            viewModel.resetState()
        }
    }


    var expanded by remember { mutableStateOf(false) }

    val headerHeight = 220.dp
    val curveHeight = 40.dp

    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = black,
        unfocusedBorderColor = black,
        focusedLabelColor = black,
        unfocusedLabelColor = black,
        cursorColor = black,
        focusedTextColor = black,
        unfocusedTextColor = black
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Nền cong
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight)
        ) {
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

        // Nút back + tiêu đề
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 36.dp, start = 12.dp, end = 12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp) // vùng click to
                    .clickable { navController.popBackStack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp) // icon vẫn nhỏ
                )
            }


            Text(
                text = "Sửa Hạn Mức",
                fontSize = 20.sp,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // Card chứa form
        Card(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .offset(y = headerHeight - 40.dp)
                .fillMaxWidth(),
            elevation = CardDefaults.cardElevation(6.dp),
            colors = CardDefaults.cardColors(containerColor = white)
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Nhập số tiền
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Số tiền:",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = black,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    OutlinedTextField(
                        value = amount,
                        onValueChange = { newValue ->
                            val digitsOnly = newValue.filter { it.isDigit() }
                            amount = formatAmount(digitsOnly)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Dropdown danh mục
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Danh mục",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = 1.dp,
                                color = Color.Gray,
                                shape = OutlinedTextFieldDefaults.shape
                            )
                            .clickable { expanded = true }
                            .padding(vertical = 16.dp, horizontal = 12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedCategory.ifEmpty { "Chọn danh mục" },
                                color = Color.Black,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = if (expanded) Icons.Filled.ArrowDropUp else Icons.Filled.ArrowDropDown,
                                contentDescription = null
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        categoryList.forEach {
                            DropdownMenuItem(
                                text = { Text(it.name) },
                                onClick = {
                                    selectedCategory = it.name
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Nút lưu
                if (isLoading) {
                    CircularProgressIndicator(
                        color = darkGreen,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                } else {
                    Button(
                        onClick = {
                            if (validateInput(amount, selectedCategory, context)) {
                                isLoading = true
                                val budget = Budgets(
                                    categoryId = categoryList.firstOrNull { it.name == selectedCategory }?.id ?: "",
                                    amount = amount.replace(",", "").toLong(),
                                    period = "monthly"
                                )
                                viewModel.editBudget(budgetId,budget.amount,budget.categoryId)
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = darkGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Sửa Hạn Mức")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}



private fun validateInput(
    amount: String,
    category: String,
    context: android.content.Context
): Boolean {
    return when {
        amount.isBlank() -> {
            Toast.makeText(context, "Vui lòng nhập số tiền", Toast.LENGTH_SHORT).show()
            false
        }
        amount.replace(",", "").toLongOrNull() == null || amount.replace(",", "").toLong() <= 0 -> {
            Toast.makeText(context, "Số tiền không hợp lệ", Toast.LENGTH_SHORT).show()
            false
        }
        category.isBlank() -> {
            Toast.makeText(context, "Vui lòng chọn danh mục", Toast.LENGTH_SHORT).show()
            false
        }
        else -> true
    }
}


