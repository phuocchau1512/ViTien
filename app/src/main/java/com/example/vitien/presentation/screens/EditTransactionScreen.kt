package com.example.vitien.presentation.screens

import android.app.DatePickerDialog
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
import androidx.compose.material3.FilterChip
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.vitien.presentation.theme.black
import com.example.vitien.presentation.theme.darkGreen
import com.example.vitien.presentation.theme.white
import com.example.vitien.presentation.viewmodels.DataViewModel
import com.example.vitien.utils.cateExItems
import com.example.vitien.utils.cateInItems
import com.example.vitien.utils.formatAmount
import com.example.vitien.utils.getCategoryNameById
import com.google.firebase.Timestamp
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter


@Composable
fun EditTransactionScreen(
    navController: NavController,
    viewModel: DataViewModel = viewModel(),
    transactionId: String
) {

    val transactions by viewModel.recentTransactions.observeAsState(emptyList())

    // Lấy transaction theo id
    val selectedTransaction = transactions.find { it.id == transactionId }

    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var type by remember { mutableStateOf("Chi tiêu") }
    var selectedCategory by remember { mutableStateOf("Ăn uống") }
    var note by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }

    val categoryList = if (type == "Chi tiêu") {
        cateExItems
    } else {
        cateInItems
    }
    val types = listOf("Chi tiêu", "Thu nhập")
    val context = LocalContext.current

    val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

    var date by remember { mutableStateOf(LocalDate.now()) }

    val datePickerDialog = remember {
        DatePickerDialog(
            context,
            { _, year, month, day ->
                date = LocalDate.of(year, month + 1, day)
            },
            date.year, date.monthValue - 1, date.dayOfMonth // mặc định ngày hiện tại
        )
    }

    LaunchedEffect(selectedTransaction) {
        selectedTransaction?.let { t ->
            name = t.name
            amount = t.amount.toString()
            type = if (t.type == 1) "Thu nhập" else "Chi tiêu"
            selectedCategory = getCategoryNameById(t.categoryId)
            note = t.note
            date = t.date?.toDate()?.toInstant()?.atZone(ZoneId.systemDefault())?.toLocalDate()
        }
    }

    val isSuccess = viewModel.isSuccess
    val errorMessage = viewModel.errorMessage

    // 🔥 LaunchedEffect xử lý đăng nhập thành công/thất bại
    LaunchedEffect(isSuccess) {
        if (isSuccess == true) {
            isLoading = false
            viewModel.resetState()
            Toast.makeText(context, "Sửa thành công!", Toast.LENGTH_LONG).show()
            navController.navigate("transactions") {
                popUpTo("transactions") { inclusive = false }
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
        // Vẽ nền cong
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

        // Nút back và tiêu đề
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
                text = "Sửa Giao Dịch",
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
            colors = CardDefaults.cardColors(
                containerColor = white
            )
        ) {
            Column(
                modifier = Modifier
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState())
            ) {

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Tên giao dịch:",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = black,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("") } // bỏ hint
                    )
                }


                Spacer(modifier = Modifier.height(12.dp))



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
                            // Chỉ giữ lại số
                            val digitsOnly = newValue.filter { it.isDigit() }
                            amount = formatAmount(digitsOnly)
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }


                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    types.forEach {
                        FilterChip(
                            selected = type == it,
                            onClick = {
                                type = it
                                selectedCategory = if (it == "Chi tiêu") cateExItems.first().name else cateInItems.first().name
                            },
                            label = { Text(it) }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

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
                                text = { Text(it.name)},
                                onClick = {
                                    selectedCategory = it.name
                                    expanded = false
                                }
                            )
                        }
                    }
                }


                Spacer(modifier = Modifier.height(12.dp))

                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Ghi chú:",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = black,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Ghi chú") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                val outlinedColors = OutlinedTextFieldDefaults.colors()
                val borderColor = outlinedColors.unfocusedIndicatorColor


                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Ngày giao dich:",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = black,
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { datePickerDialog.show() }
                            .border(
                                width = 1.dp,
                                color = borderColor,
                                shape = OutlinedTextFieldDefaults.shape
                            )
                            .padding(vertical = 16.dp, horizontal = 12.dp)
                    ) {
                        Text(
                            text = date.format(dateFormatter),
                            color = Color.Black
                        )
                    }
                }




                Spacer(modifier = Modifier.height(24.dp))

                if (isLoading) {
                    CircularProgressIndicator(
                        color = darkGreen,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                } else {
                    Button(
                        onClick = {
                            if (validateInput(name, amount, selectedCategory, context)) {
                                isLoading = true

                                val updatedTransaction = selectedTransaction?.copy(
                                    name = name,
                                    type = if (type == "Thu nhập") 1 else 0,
                                    amount = amount.replace(",", "").toInt(),
                                    categoryId = categoryList.firstOrNull { it.name == selectedCategory }?.id ?: "",
                                    note = note,
                                    date = Timestamp(
                                        date.atStartOfDay(ZoneId.systemDefault())
                                            .toInstant().epochSecond, 0
                                    )
                                )

                                // gọi hàm update trong viewModel
                                if (updatedTransaction != null) {
                                    viewModel.editTransaction(updatedTransaction)
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = darkGreen,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Lưu Giao Dịch")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        Button(
            onClick = {
                selectedTransaction?.let {
                    viewModel.deleteTransaction(it.id)   // gọi hàm xóa trong ViewModel (bạn cần có sẵn)
                    Toast.makeText(context, "Đã xóa giao dịch", Toast.LENGTH_SHORT).show()
                    navController.popBackStack()
                }
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)  // căn giữa dưới
                .padding(bottom = 24.dp)        // cách mép dưới 24dp
                .fillMaxWidth(0.6f),            // rộng 60% màn hình
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Red,
                contentColor = Color.White
            )
        ) {
            Text("Xóa Giao Dịch")
        }
    }
}



private fun validateInput(
    name: String,
    amount: String,
    category: String,
    context: android.content.Context
): Boolean {
    return when {
        name.isBlank() -> {
            Toast.makeText(context, "Vui lòng nhập tên giao dịch", Toast.LENGTH_SHORT).show()
            false
        }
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

