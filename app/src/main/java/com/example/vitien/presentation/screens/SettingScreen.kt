package com.example.vitien.presentation.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.vitien.R
import com.example.vitien.presentation.theme.black
import com.example.vitien.presentation.theme.darkGreen
import com.example.vitien.presentation.theme.white
import com.example.vitien.presentation.viewmodels.AuthViewModel
import com.example.vitien.presentation.viewmodels.DataViewModel
import com.example.vitien.utils.navItems

@Composable
fun SettingScreen(navController: NavController, viewModel: DataViewModel = viewModel()) {
    val authViewModel: AuthViewModel = viewModel()
    var selectedIndex by remember { mutableIntStateOf(3) }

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
                                2 -> navController.navigate("chart") {
                                    popUpTo("home") { inclusive = false }
                                    launchSingleTop = true
                                }
                                3 -> {}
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
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .padding(paddingValues)
                .fillMaxSize()
        ) {
            // AppBar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(Color(0xFF0F645F)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Profile",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            // Header với Canvas + Avatar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            ) {
                val curveHeight = 80.dp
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

                Box(
                    modifier = Modifier
                        .size(150.dp)
                        .align(Alignment.BottomCenter)
                        .offset(y = 75.dp)
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.user),
                        contentDescription = "Avatar",
                        modifier = Modifier
                            .size(140.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }
            }

            Spacer(modifier = Modifier.height(90.dp))

            Text(
                text = viewModel.userInfo?.get("username") as? String ?: "Người dùng",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Danh sách setting option đẹp hơn
            val options = listOf(
                SettingOption("Tài khoản", R.drawable.outline_account_circle_24),
                SettingOption("Bảo mật", R.drawable.outline_bookmark_bag_24),
                SettingOption("Đăng xuất", R.drawable.outline_exit_to_app_24)
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(options) { option ->
                    SettingOptionCard(option = option) {
                        when (option.title) {
                            "Đăng xuất" -> {
                                authViewModel.logout()
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                            else -> {
                                // Navigate to detail
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingOptionCard(option: SettingOption, onClick: () -> Unit) {
    androidx.compose.material3.Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = Color.White,
        shadowElevation = 3.dp,
        shape = androidx.compose.material3.MaterialTheme.shapes.medium
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = option.iconRes),
                contentDescription = option.title,
                tint = Color(0xFF0F645F),
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = option.title,
                fontSize = 18.sp,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )
        }
    }
}


data class SettingOption(val title: String, val iconRes: Int)



