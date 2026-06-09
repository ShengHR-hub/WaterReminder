package com.example.waterreminder.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.waterreminder.data.repository.WaterRepository
import com.example.waterreminder.ui.theme.*
import kotlinx.coroutines.launch

val avatarOptions = listOf(
    "👤", "🐱", "🐶", "🐼", "🐨", "🦊", "🐰", "🐸", "🐵", "🐯", "🦁", "🐮",
    "🐷", "🐭", "🐹", "🐻", "🐧", "🐦", "🐤", "🦄", "🐙", "🐢", "🐬", "🐳"
)

@Composable
fun ProfileScreen(
    repository: WaterRepository,
    onNavigateToSettings: () -> Unit = {}
) {
    val scope = rememberCoroutineScope()
    val currentUser by repository.currentUser.collectAsState(initial = "")
    val avatar by repository.getAvatar(currentUser).collectAsState(initial = "👤")
    val nickname by repository.getNickname(currentUser).collectAsState(initial = currentUser)
    val themeColorValue by repository.getThemeColor().collectAsState(initial = 0xFF2196F3)

    var showAvatarPicker by remember { mutableStateOf(false) }
    var editingNickname by remember { mutableStateOf(false) }
    var nicknameInput by remember(nickname) { mutableStateOf(nickname) }
    var showResetConfirm by remember { mutableStateOf(false) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "👤 我的",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = Color(themeColorValue)
        )

        Spacer(modifier = Modifier.height(28.dp))

        // ===== Avatar Section =====
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .clip(CircleShape)
                    .background(Color(themeColorValue).copy(alpha = 0.1f))
                    .clickable { showAvatarPicker = !showAvatarPicker },
                contentAlignment = Alignment.Center
            ) {
                Text(avatar, fontSize = 44.sp)
            }
            IconButton(
                onClick = { showAvatarPicker = !showAvatarPicker },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(Color(themeColorValue))
            ) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "更换头像",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ===== Nickname Section =====
        if (editingNickname) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                OutlinedTextField(
                    value = nicknameInput,
                    onValueChange = { nicknameInput = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    label = { Text("昵称") },
                    shape = RoundedCornerShape(12.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(onClick = {
                    if (nicknameInput.isNotBlank()) {
                        scope.launch { repository.setNickname(currentUser, nicknameInput.trim()) }
                    }
                    editingNickname = false
                }) {
                    Icon(Icons.Default.Check, contentDescription = "确认", tint = Color(0xFF4CAF50))
                }
                IconButton(onClick = {
                    nicknameInput = nickname
                    editingNickname = false
                }) {
                    Icon(Icons.Default.Close, contentDescription = "取消", tint = Color.Gray)
                }
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = nickname,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(themeColorValue)
                )
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(
                    onClick = {
                        nicknameInput = nickname
                        editingNickname = true
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "编辑昵称",
                        tint = Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }

        Text("账号: $currentUser", color = Color.Gray, fontSize = 13.sp)

        // Avatar picker grid
        if (showAvatarPicker) {
            Spacer(modifier = Modifier.height(12.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F5F5))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "选择头像",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(8),
                        modifier = Modifier.height(120.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(avatarOptions) { emoji ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (avatar == emoji) Color(themeColorValue).copy(alpha = 0.2f)
                                        else Color.Transparent
                                    )
                                    .border(
                                        width = if (avatar == emoji) 2.dp else 1.dp,
                                        color = if (avatar == emoji) Color(themeColorValue) else Color(0xFFE0E0E0),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        scope.launch { repository.setAvatar(currentUser, emoji) }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(emoji, fontSize = 18.sp)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ===== Theme Color Section =====
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Palette, contentDescription = null, tint = Color(themeColorValue))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("主题颜色", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.height(16.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier.height(170.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(ThemePresets) { preset ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    scope.launch { repository.setThemeColor(preset.colorValue) }
                                }
                                .padding(4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(preset.primary)
                                    .then(
                                        if (themeColorValue == preset.colorValue)
                                            Modifier.border(3.dp, Color.Black.copy(alpha = 0.3f), CircleShape)
                                        else Modifier
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                if (themeColorValue == preset.colorValue) {
                                    Icon(
                                        Icons.Default.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(preset.emoji, fontSize = 14.sp)
                            Text(
                                preset.name,
                                fontSize = 11.sp,
                                color = if (themeColorValue == preset.colorValue) Color(themeColorValue) else Color.Gray
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ===== Settings Entry =====
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onNavigateToSettings() },
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = null,
                        tint = Color(themeColorValue)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("设置", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(
                            "饮水目标、提醒设置",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
                Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ===== Operations =====
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("账户操作", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(modifier = Modifier.height(12.dp))

                ProfileActionItem(
                    icon = Icons.Default.Refresh,
                    title = "重置今日饮水量",
                    subtitle = "将今日饮水记录清零",
                    iconColor = WarningOrange
                ) {
                    showResetConfirm = true
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                ProfileActionItem(
                    icon = Icons.AutoMirrored.Filled.ExitToApp,
                    title = "退出登录",
                    subtitle = "注销当前账号",
                    iconColor = ErrorRed
                ) {
                    showLogoutConfirm = true
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // About
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(themeColorValue).copy(alpha = 0.08f))
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text("关于", fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Text("💧 饮水提醒助手 v1.2", color = Color.Gray, fontSize = 14.sp)
                Text("Jetpack Compose + DataStore + 高德天气 API", color = Color.Gray, fontSize = 12.sp)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }

    // Reset confirmation dialog
    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            title = { Text("重置饮水量") },
            text = { Text("确定要将今日饮水记录清零吗？") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { repository.resetDailyIntake(currentUser) }
                    showResetConfirm = false
                }) { Text("确认", color = WarningOrange) }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("取消") }
            }
        )
    }

    // Logout confirmation dialog
    if (showLogoutConfirm) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirm = false },
            title = { Text("退出登录") },
            text = { Text("确定要退出当前账号吗？") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { repository.logout() }
                    showLogoutConfirm = false
                }) { Text("确认退出", color = ErrorRed) }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutConfirm = false }) { Text("取消") }
            }
        )
    }
}

@Composable
fun ProfileActionItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    iconColor: Color = WaterBlue,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(icon, contentDescription = null, tint = iconColor)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(title, fontWeight = FontWeight.Medium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
        }
        Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
    }
}
