package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.Child
import com.example.data.Task
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AppNavigationWrapper(viewModel: TaskViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()

    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            fadeIn(animationSpec = tween(300)) with fadeOut(animationSpec = tween(300))
        },
        label = "ScreenTransition"
    ) { screen ->
        when (screen) {
            is AppState.ChildSelect -> {
                ChildSelectScreen(
                    viewModel = viewModel,
                    onNavigateToPin = { viewModel.navigateTo(AppState.PinUnlock) },
                    onSelectChild = { child -> viewModel.navigateTo(AppState.ChildDashboard(child)) }
                )
            }
            is AppState.ChildDashboard -> {
                ChildDashboardScreen(
                    child = screen.child,
                    viewModel = viewModel,
                    onNavigateBack = { viewModel.navigateTo(AppState.ChildSelect) }
                )
            }
            is AppState.PinUnlock -> {
                PinUnlockScreen(
                    viewModel = viewModel,
                    onNavigateBack = { viewModel.navigateTo(AppState.ChildSelect) }
                )
            }
            is AppState.ParentPanel -> {
                ParentPanelScreen(
                    viewModel = viewModel,
                    onClosePanel = { viewModel.navigateTo(AppState.ChildSelect) }
                )
            }
        }
    }
}

// ==========================================
// 1. CHILD SELECT SCREEN (MAIN WELCOME SCREEEN)
// ==========================================

@Composable
fun ChildSelectScreen(
    viewModel: TaskViewModel,
    onNavigateToPin: () -> Unit,
    onSelectChild: (Child) -> Unit
) {
    val children by viewModel.children.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFDFBFF))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header Content
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(top = 16.dp)
            ) {
                Text(
                    text = "Görev Dünyası ⭐",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A1C1E),
                    letterSpacing = (-0.5).sp,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Görevlerini tamamla ve başarı rozetlerini topla!",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF44474E),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            // Children Grid / List
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 24.dp),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFEEF0F6).copy(alpha = 0.5f)
                ),
                border = BorderStroke(1.dp, Color(0xFFC4C6CF).copy(alpha = 0.5f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Profilini Seç",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1A1C1E),
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    if (children.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "🎈",
                                fontSize = 48.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Text(
                                text = "Henüz çocuk kaydı eklenmemiş!",
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1A1C1E),
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Giriş şifresi '1234'ü kullanarak Ebeveyn Girişi yapabilir ve ilk profilinizi ekleyebilirsiniz.",
                                color = Color(0xFF44474E),
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(children) { child ->
                                Surface(
                                    onClick = { onSelectChild(child) },
                                    shape = RoundedCornerShape(20.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, Color(0xFFC4C6CF)),
                                    tonalElevation = 0.dp,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("child_profile_item_${child.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(56.dp)
                                                .background(
                                                    Color(0xFFD6E3FF),
                                                    CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = child.avatarEmoji,
                                                fontSize = 28.sp
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(16.dp))
                                        Column {
                                            Text(
                                                text = child.name,
                                                fontSize = 18.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF1A1C1E)
                                            )
                                            Text(
                                                text = "Görevlerimi yapmaya hazırım! 🚀",
                                                fontSize = 12.sp,
                                                color = Color(0xFF44474E)
                                            )
                                        }
                                        Spacer(modifier = Modifier.weight(1f))
                                        Icon(
                                            imageVector = Icons.Default.ArrowForwardIos,
                                            contentDescription = "Giriş yap",
                                            tint = Color(0xFF0061A4).copy(alpha = 0.5f),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Parent Login Button using professional dark accent container
            Button(
                onClick = onNavigateToPin,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF0061A4),
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("parent_login_button")
            ) {
                Text(
                    text = "🔒 Ebeveyn Girişi",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}

// ==========================================
// 2. PIN UNLOCK SCREEN (PARENT KEYPAD ACCESS)
// ==========================================

@Composable
fun PinUnlockScreen(
    viewModel: TaskViewModel,
    onNavigateBack: () -> Unit
) {
    var pinValue by remember { mutableStateOf("") }
    val pinError by viewModel.pinError.collectAsState()
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Start
            ) {
                IconButton(onClick = onNavigateBack) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Geri Dön"
                    )
                }
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Ebeveyn Girişi",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Devam etmek için 4 haneli şifrenizi giriniz.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                // Dots indicator
                Row(
                    modifier = Modifier.padding(top = 24.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    repeat(4) { idx ->
                        val active = idx < pinValue.length
                        val color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                        val sizeMultiplier = if (active) 1.2f else 1.0f
                        Box(
                            modifier = Modifier
                                .size((16.dp * sizeMultiplier))
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    2.dp,
                                    if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                    CircleShape
                                )
                        )
                    }
                }

                // Error message
                if (pinError != null) {
                    Text(
                        text = pinError ?: "",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            }

            // Numeric Keypad
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val keys = listOf(
                    listOf("1", "2", "3"),
                    listOf("4", "5", "6"),
                    listOf("7", "8", "9"),
                    listOf("C", "0", "OK")
                )

                for (row in keys) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        for (key in row) {
                            Button(
                                onClick = {
                                    when (key) {
                                        "C" -> {
                                            if (pinValue.isNotEmpty()) {
                                                pinValue = pinValue.dropLast(1)
                                            }
                                        }
                                        "OK" -> {
                                            if (pinValue.length >= 4) {
                                                viewModel.verifyAndUnlock(pinValue)
                                            }
                                        }
                                        else -> {
                                            if (pinValue.length < 4) {
                                                pinValue += key
                                                // Trigger OK immediately if 4 keys reached
                                                if (pinValue.length == 4) {
                                                    scope.launch {
                                                        delay(100)
                                                        viewModel.verifyAndUnlock(pinValue)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(64.dp)
                                    .testTag("pin_key_$key"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (key == "C" || key == "OK") {
                                        MaterialTheme.colorScheme.surfaceVariant
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
                                    },
                                    contentColor = if (key == "C") {
                                        MaterialTheme.colorScheme.error
                                    } else if (key == "OK") {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                ),
                                shape = RoundedCornerShape(20.dp),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 1.dp)
                            ) {
                                if (key == "C") {
                                    Icon(imageVector = Icons.Default.Backspace, contentDescription = "Sil")
                                } else if (key == "OK") {
                                    Icon(imageVector = Icons.Default.Check, contentDescription = "Giriş")
                                } else {
                                    Text(
                                        text = key,
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. CHILD DASHBOARD (KID'S PANEL)
// ==========================================

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun ChildDashboardScreen(
    child: Child,
    viewModel: TaskViewModel,
    onNavigateBack: () -> Unit
) {
    val allTasks by viewModel.allTasks.collectAsState()
    val childTasks = allTasks.filter { it.assignedChildId == child.id || it.assignedChildId == -1 }

    val pendingTasks = childTasks.filter { !it.isCompleted }
    val completedTasks = childTasks.filter { it.isCompleted }

    var selectedTab by remember { mutableStateOf(0) } // 0 = Aktif, 1 = Yapılanlar
    var rewardDialogTask by remember { mutableStateOf<Task?>(null) }
    var celebrationVisible by remember { mutableStateOf(false) }
    var congratulationText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    // Calculate Completion Rate Progress
    val completionProgress = if (childTasks.isNotEmpty()) {
        completedTasks.size.toFloat() / childTasks.size.toFloat()
    } else {
        0f
    }

    // Celebration Burst Emitting List
    val celebrationStars = remember { mutableStateListOf<OffsetInfo>() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFDFBFF))
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Elegant Top App Bar Header Styled Exactly Like Design HTML
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "Günün Parıldasın ✨",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF44474E),
                        letterSpacing = 0.2.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${child.name} Paneli",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1A1C1E),
                        letterSpacing = (-0.5).sp
                    )
                }
                IconButton(
                    onClick = onNavigateBack,
                    modifier = Modifier
                        .background(Color(0xFFD6E3FF), CircleShape)
                        .size(48.dp)
                ) {
                    Text(
                        text = "🚪",
                        fontSize = 20.sp
                    )
                }
            }

            // Quick Stats Bento Box Grid Map (faithful styling adaptation from design HTML)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Bento item 1: Aktif Görevler
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(104.dp)
                        .background(Color(0xFFEEF0F6), RoundedCornerShape(28.dp))
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "AKTİF GÖREVLER",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF001B3E),
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = pendingTasks.size.toString(),
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0061A4)
                        )
                    }
                }

                // Bento item 2: Bitenler
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(104.dp)
                        .background(Color(0xFFE1E2E8), RoundedCornerShape(28.dp))
                        .padding(16.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "BİTENLER",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF44474E),
                            letterSpacing = 0.8.sp
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = completedTasks.size.toString(),
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1A1C1E)
                            )
                            if (completedTasks.isNotEmpty()) {
                                Text(
                                    text = "↑${completedTasks.size}",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF006A6A),
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Progress Bar Card (styled to match surface container guidelines)
            Card(
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFFC4C6CF).copy(alpha = 0.5f)),
                colors = CardDefaults.cardColors(
                    containerColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Göz Kamaştıran Gelişim Seviyen 🏆",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF1A1C1E)
                        )
                        val pct = (completionProgress * 100).toInt()
                        Text(
                            text = "%$pct Başarı",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp,
                            color = Color(0xFF0061A4)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { completionProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp)),
                        color = Color(0xFF0061A4),
                        trackColor = Color(0xFFEEF0F6)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tamamlanan: ${completedTasks.size} / Toplam: ${childTasks.size}",
                        fontSize = 11.sp,
                        color = Color(0xFF44474E),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Tab bar with modern indicator shape
            TabRow(
                selectedTabIndex = selectedTab,
                modifier = Modifier
                    .clip(RoundedCornerShape(14.dp))
                    .padding(bottom = 12.dp),
                containerColor = Color(0xFFEEF0F6)
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Bekleyenler", fontWeight = FontWeight.Bold)
                            if (pendingTasks.isNotEmpty()) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    modifier = Modifier.padding(start = 6.dp)
                                ) {
                                    Text(
                                        text = pendingTasks.size.toString(),
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Yapılanlar ✅", fontWeight = FontWeight.Bold)
                            if (completedTasks.isNotEmpty()) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    modifier = Modifier.padding(start = 6.dp)
                                ) {
                                    Text(
                                        text = completedTasks.size.toString(),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                )
            }

            // Task List view
            val listToDisplay = if (selectedTab == 0) pendingTasks else completedTasks

            if (listToDisplay.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (selectedTab == 0) "🎉" else "📝",
                            fontSize = 64.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (selectedTab == 0) {
                                "Süper! Herhangi bir bekleyen görevin yok."
                            } else {
                                "Henüz tamamlanan bir görevin yok!"
                            },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (selectedTab == 0) {
                                "Dinlenebilir ya da oyun oynayabilirsin!"
                            } else {
                                "İlk görevini yapıp burayı süsleyebilirsin."
                            },
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(listToDisplay) { task ->
                        val (taskEmoji, badgeBgColor) = remember(task.title) {
                            val t = task.title.lowercase()
                            when {
                                t.contains("ödev") || t.contains("ders") || t.contains("kitap") || t.contains("okuma") -> "📚" to Color(0xFFFFDAD6)
                                t.contains("oda") || t.contains("topla") || t.contains("temiz") || t.contains("çöp") -> "🧹" to Color(0xFFD6E3FF)
                                t.contains("diş") || t.contains("fırça") || t.contains("el") || t.contains("yüz") || t.contains("banyo") -> "🧼" to Color(0xFFF1F8E9)
                                t.contains("yemek") || t.contains("mutfak") || t.contains("tabak") || t.contains("sofra") -> "🍽️" to Color(0xFFFFF9C4)
                                t.contains("spor") || t.contains("koşu") || t.contains("oyun") || t.contains("bahçe") -> "⚽" to Color(0xFFF8BBD0)
                                else -> "✨" to Color(0xFFE1F5FE)
                            }
                        }

                        Card(
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Color(0xFFC4C6CF)),
                            colors = CardDefaults.cardColors(
                                containerColor = if (task.isCompleted) Color(0xFFE8F5E9).copy(alpha = 0.6f) else Color.White
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                            modifier = Modifier.fillMaxWidth().clickable {
                                if (!task.isCompleted) {
                                    rewardDialogTask = task
                                }
                            }
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    // Custom Emoji Badge Block (matching the w-10 h-10 bg-[#FFDAD6] rounded-xl text-xl)
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .background(badgeBgColor, RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = taskEmoji, fontSize = 20.sp)
                                    }

                                    Spacer(modifier = Modifier.width(14.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = task.title,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (task.isCompleted) Color(0xFF2E7D32) else Color(0xFF1A1C1E)
                                        )
                                        if (task.description.isNotEmpty()) {
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = task.description,
                                                fontSize = 12.sp,
                                                color = Color(0xFF44474E)
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(2.dp))
                                        // Time / Info text under
                                        val timeText = if (task.isTimeFree) "Serbest Zaman" else "${task.dueDate ?: ""} • ${task.dueTime ?: ""}"
                                        Text(
                                            text = "${task.assignedChildName ?: "Herkes"} • $timeText",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (task.isCompleted) Color(0xFF2E7D32) else Color(0xFF0061A4)
                                        )
                                    }

                                    Spacer(modifier = Modifier.width(8.dp))

                                    if (!task.isCompleted) {
                                        Button(
                                            onClick = { rewardDialogTask = task },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF0061A4),
                                                contentColor = Color.White
                                            ),
                                            shape = RoundedCornerShape(12.dp),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("done_button_task_${task.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Check,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = "Yaptım!",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    } else {
                                        // Simple elegant success check
                                        Text(
                                            text = "✅",
                                            fontSize = 20.sp,
                                            modifier = Modifier.padding(end = 4.dp)
                                        )
                                    }
                                }

                                if (task.isCompleted && !task.completionNote.isNullOrBlank()) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    HorizontalDivider(color = Color(0xFF81C784).copy(alpha = 0.3f))
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Comment,
                                            contentDescription = null,
                                            tint = Color(0xFF2E7D32),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Notun: \"${task.completionNote}\"",
                                            fontSize = 12.sp,
                                            color = Color(0xFF2E7D32),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Rising Emojis / Confetti animation Overlay
        if (celebrationVisible) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.15f))
                    .clickable(enabled = false) {},
                contentAlignment = Alignment.Center
            ) {
                // Rising stars animation
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Card(
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface
                        ),
                        border = BorderStroke(3.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .padding(24.dp)
                            .shadow(24.dp, RoundedCornerShape(24.dp)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🏆", fontSize = 72.sp)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "Harika İş Çıkardın! ✨",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = congratulationText,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Aferin sana! Diğer görevlerin seni bekliyor. 🎉",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Dialog for adding details to completion
        rewardDialogTask?.let { task ->
            var userNote by remember { mutableStateOf("") }
            val focusManager = LocalFocusManager.current

            Dialog(onDismissRequest = { rewardDialogTask = null }) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Görevi Tamamladın mı? 😍",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                        Text(
                            text = "\"${task.title}\" görevini bitirdin. Ebeveynine nasıl yaptığınla ilgili bir not bırakmak ister misin?",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        OutlinedTextField(
                            value = userNote,
                            onValueChange = { userNote = it },
                            placeholder = { Text("Örn: Kitaplarımı dolaba dizdim!", fontSize = 13.sp) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("completion_note_field"),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TextButton(
                                onClick = { rewardDialogTask = null },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Vazgeç", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }

                            Button(
                                onClick = {
                                    val finalNote = userNote.trim()
                                    viewModel.completeTask(task.id, if (finalNote.isEmpty()) null else finalNote)
                                    rewardDialogTask = null
                                    congratulationText = "\"${task.title}\" tıkır tıkır tamamlandı!"
                                    scope.launch {
                                        celebrationVisible = true
                                        delay(2300)
                                        celebrationVisible = false
                                    }
                                    focusManager.clearFocus()
                                },
                                modifier = Modifier
                                    .weight(1.5f)
                                    .testTag("confirm_completion_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.primary
                                ),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Celebration,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("YAPTIM! 🎉", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Simple layout tracking helper
data class OffsetInfo(val x: Float, val y: Float, val size: Float, val text: String)

// ==========================================
// 4. PARENT PANEL (MANAGEMENT WORKSPACE)
// ==========================================

@Composable
fun ParentPanelScreen(
    viewModel: TaskViewModel,
    onClosePanel: () -> Unit
) {
    val allTasks by viewModel.allTasks.collectAsState()
    val children by viewModel.children.collectAsState()

    var activeTab by remember { mutableStateOf(0) } // 0 = Görevler, 1 = Çocuklar, 2 = Güvenlik
    var showAddTaskDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            @OptIn(ExperimentalMaterial3Api::class)
            TopAppBar(
                title = {
                    Column(modifier = Modifier.padding(start = 6.dp)) {
                        Text(
                            text = "Hoş Geldin, Selin Hanım",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF44474E),
                            letterSpacing = 0.2.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Ebeveyn Paneli",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1A1C1E),
                            letterSpacing = (-0.5).sp
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onClosePanel,
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .size(48.dp)
                            .background(Color(0xFFD6E3FF), CircleShape)
                    ) {
                        Text(
                            text = "🔐",
                            fontSize = 20.sp
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFFFDFBFF)
                )
            )
        },
        bottomBar = {
            NavigationBar(
                modifier = Modifier.clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    icon = { Icon(Icons.Default.FormatListBulleted, contentDescription = null) },
                    label = { Text("Görevler") }
                )
                NavigationBarItem(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    icon = { Icon(Icons.Default.People, contentDescription = null) },
                    label = { Text("Çocuklar") }
                )
                NavigationBarItem(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    icon = { Icon(Icons.Default.Security, contentDescription = null) },
                    label = { Text("Şifre") }
                )
            }
        },
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                0 -> ParentTasksSection(
                    tasks = allTasks,
                    children = children,
                    onClickAddTask = { showAddTaskDialog = true },
                    onDeleteTask = { id -> viewModel.deleteTask(id) }
                )
                1 -> ParentChildrenSection(
                    children = children,
                    onAddChild = { name, avatar -> viewModel.addChild(name, avatar) },
                    onDeleteChild = { id -> viewModel.deleteChild(id) }
                )
                2 -> ParentSecuritySection(
                    viewModel = viewModel
                )
            }
        }
    }

    if (showAddTaskDialog) {
        ParentAddTaskDialog(
            children = children,
            onDismiss = { showAddTaskDialog = false },
            onConfirm = { title, desc, isTimeFree, date, time, childId ->
                viewModel.addTask(title, desc, isTimeFree, date, time, childId)
                showAddTaskDialog = false
            }
        )
    }
}

// ==========================================
// 4a. PARENT TASKS SECTION (TASK MANAGER)
// ==========================================

@Composable
fun ParentTasksSection(
    tasks: List<Task>,
    children: List<Child>,
    onClickAddTask: () -> Unit,
    onDeleteTask: (Int) -> Unit
) {
    var taskFilter by remember { mutableStateOf(0) } // 0 = Hepsi, 1 = Tamamlanan, 2 = Bekleyen

    val filteredList = when (taskFilter) {
        1 -> tasks.filter { it.isCompleted }
        2 -> tasks.filter { !it.isCompleted }
        else -> tasks
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Tanımlı Görevler 📋",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Button(
                onClick = onClickAddTask,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("add_new_task_btn")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Yeni Görev", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Filter chips row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            val filterNames = listOf("Hepsi (${tasks.size})", "Yapılanlar (${tasks.count { it.isCompleted }})", "Bekleyenler (${tasks.count { !it.isCompleted }})")
            filterNames.forEachIndexed { idx, label ->
                FilterChip(
                    selected = taskFilter == idx,
                    onClick = { taskFilter = idx },
                    label = { Text(label, fontSize = 11.sp, fontWeight = FontWeight.Medium) },
                    shape = RoundedCornerShape(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredList.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant,
                        RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    Text("🏜️", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Burada listelenecek hiçbir görev bulunamadı.",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "'Yeni Görev' butonuna dokunarak çocuklarınız için kolaylıkla görev belirleyebilirsiniz.",
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    )
                }
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(filteredList) { task ->
                    val (taskEmoji, badgeBgColor) = remember(task.title) {
                        val t = task.title.lowercase()
                        when {
                            t.contains("ödev") || t.contains("ders") || t.contains("kitap") || t.contains("okuma") -> "📚" to Color(0xFFFFDAD6)
                            t.contains("oda") || t.contains("topla") || t.contains("temiz") || t.contains("çöp") -> "🧹" to Color(0xFFD6E3FF)
                            t.contains("diş") || t.contains("fırça") || t.contains("el") || t.contains("yüz") || t.contains("banyo") -> "🧼" to Color(0xFFF1F8E9)
                            t.contains("yemek") || t.contains("mutfak") || t.contains("tabak") || t.contains("sofra") -> "🍽️" to Color(0xFFFFF9C4)
                            t.contains("spor") || t.contains("koşu") || t.contains("oyun") || t.contains("bahçe") -> "⚽" to Color(0xFFF8BBD0)
                            else -> "✨" to Color(0xFFE1F5FE)
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (task.isCompleted) Color(0xFFE8F5E9).copy(alpha = 0.6f) else Color.White
                        ),
                        border = BorderStroke(1.dp, Color(0xFFC4C6CF)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("parent_task_item_${task.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Custom Emoji Badge Block (matching the w-10 h-10 bg-[#FFDAD6] rounded-xl text-xl)
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(badgeBgColor, RoundedCornerShape(12.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = taskEmoji, fontSize = 20.sp)
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (task.isCompleted) Color(0xFF2E7D32) else Color(0xFF1A1C1E)
                                )
                                if (task.description.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = task.description,
                                        fontSize = 12.sp,
                                        color = Color(0xFF44474E)
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    // Child assignment badge
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .background(
                                                Color(0xFFD6E3FF),
                                                RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = task.assignedChildName ?: "Herkes / Toplu",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF001B3E)
                                        )
                                    }

                                    // Time Badge
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .background(
                                                Color(0xFFEEF0F6),
                                                RoundedCornerShape(6.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(
                                            text = if (task.isTimeFree) "Zaman Serbest"
                                            else "${task.dueDate ?: ""} @ ${task.dueTime ?: ""}",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF44474E)
                                        )
                                    }
                                }

                                // Children completion text
                                if (task.isCompleted) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFE8F5E9)),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.padding(8.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.DoneAll,
                                                    contentDescription = null,
                                                    tint = Color(0xFF2E7D32),
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Yeşil Işık! Çocuğunuz tamamladı. ✅",
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF2E7D32),
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                            if (!task.completionNote.isNullOrBlank()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = "Çocuğun Notu: \"${task.completionNote}\"",
                                                    fontSize = 11.sp,
                                                    color = Color(0xFF1B5E20),
                                                    fontWeight = FontWeight.Medium
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            IconButton(
                                onClick = { onDeleteTask(task.id) },
                                modifier = Modifier.size(28.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Görevi Sil",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4b. PARENT CHILDREN SECTION (MANAGE KIDS)
// ==========================================

@Composable
fun ParentChildrenSection(
    children: List<Child>,
    onAddChild: (String, String) -> Unit,
    onDeleteChild: (Int) -> Unit
) {
    var newChildName by remember { mutableStateOf("") }
    val emojiList = listOf("🐱", "🐶", "🦊", "🐼", "🦁", "🐨", "🦄", "🦖", "🐝", "⚽", "🚀", "🎨")
    var selectedEmoji by remember { mutableStateOf(emojiList[0]) }

    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            "Çocuk Listesi & Yeni Kayıt Ekranı 👩‍👧‍👦",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Add child form card
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)),
            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Text(
                    "Çocuk Ekle",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = newChildName,
                    onValueChange = { newChildName = it },
                    label = { Text("Çocuğun Adı", fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("new_child_name_input"),
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface
                    ),
                    maxLines = 1
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    "Sevimli Avatar Emoji Seç",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(emojiList) { emoji ->
                        val isSelected = selectedEmoji == emoji
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer
                                    else Color.White
                                )
                                .border(
                                    2.dp,
                                    if (isSelected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.outlineVariant,
                                    CircleShape
                                )
                                .clickable {
                                    selectedEmoji = emoji
                                    focusManager.clearFocus()
                                }
                                .testTag("emoji_picker_$emoji"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = emoji, fontSize = 20.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val finalName = newChildName.trim()
                        if (finalName.isNotEmpty()) {
                            onAddChild(finalName, selectedEmoji)
                            newChildName = ""
                            focusManager.clearFocus()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("save_child_button"),
                    enabled = newChildName.isNotBlank(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Deftere Kaydet", fontWeight = FontWeight.Bold)
                }
            }
        }

        // List children
        Text(
            "Kayıtlı Çocuklar",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        if (children.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Henüz çocuk kaydı eklenmemiş. Lütfen yukarıdan form doldurun.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxWidth().weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(children) { child ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = child.avatarEmoji, fontSize = 20.sp)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = child.name,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Kendi görev sınırları tanımlı.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteChild(child.id) }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Sil",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 4c. PARENT SECURITY SECTION (PIN SETTINGS)
// ==========================================

@Composable
fun ParentSecuritySection(
    viewModel: TaskViewModel
) {
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmNewPin by remember { mutableStateOf("") }

    var statusMessage by remember { mutableStateOf<String?>(null) }
    var statusSuccess by remember { mutableStateOf(false) }

    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text(
            "Güvenlik Şifresi Ayarları 🔐",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        Text(
            "Uygulamada çocukların görev listesinden çıkıp ebeveyn ayarlarına girmesini önlemek için 4 haneli şifreyi değiştirebilirsiniz. (Varsayılan: 1234)",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = oldPin,
                    onValueChange = { if (it.length <= 4) oldPin = it },
                    label = { Text("Eski Şifre (PIN)", fontSize = 13.sp) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth().testTag("old_pin_field"),
                    maxLines = 1,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 4) newPin = it },
                    label = { Text("Yeni Şifre (4 Hane)", fontSize = 13.sp) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth().testTag("new_pin_field"),
                    maxLines = 1,
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = confirmNewPin,
                    onValueChange = { if (it.length <= 4) confirmNewPin = it },
                    label = { Text("Yeni Şifre (Yeniden)", fontSize = 13.sp) },
                    visualTransformation = PasswordVisualTransformation(),
                    modifier = Modifier.fillMaxWidth().testTag("confirm_new_pin_field"),
                    maxLines = 1,
                    shape = RoundedCornerShape(12.dp)
                )

                if (statusMessage != null) {
                    Text(
                        text = statusMessage ?: "",
                        color = if (statusSuccess) Color(0xFF2E7D32) else MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                    )
                }

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        if (oldPin.isEmpty() || newPin.isEmpty() || confirmNewPin.isEmpty()) {
                            statusSuccess = false
                            statusMessage = "Tüm alanları doldurmanız gerekmektedir!"
                            return@Button
                        }
                        if (newPin != confirmNewPin) {
                            statusSuccess = false
                            statusMessage = "Girdiğiniz yeni şifreler eşleşmiyor!"
                            return@Button
                        }
                        if (newPin.length < 4) {
                            statusSuccess = false
                            statusMessage = "Yeni şifre en az 4 haneli olmalıdır!"
                            return@Button
                        }

                        val success = viewModel.updateParentPin(oldPin, newPin)
                        if (success) {
                            statusSuccess = true
                            statusMessage = "Şifreniz başarıyla güncellenmiştir! 🎉"
                            oldPin = ""
                            newPin = ""
                            confirmNewPin = ""
                        } else {
                            statusSuccess = false
                            statusMessage = "Eski şifreniz yanlış! Lütfen kontrol edin."
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("change_pin_save_btn"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(imageVector = Icons.Default.LockReset, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Şifreyi Güncelle", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// ==========================================
// PARENT ADD TASK DIALOG
// ==========================================

@Composable
fun ParentAddTaskDialog(
    children: List<Child>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Boolean, String?, String?, Int?) -> Unit // title, desc, isTimeFree, date, time, childId (-1/null is collective)
) {
    var taskTitle by remember { mutableStateOf("") }
    var taskDesc by remember { mutableStateOf("") }
    var isTimeFree by remember { mutableStateOf(true) }

    var taskDate by remember { mutableStateOf("") }
    var taskTime by remember { mutableStateOf("") }

    // -1 represents Everyone (Toplu), other numbers represent selected child
    var selectedChildTargetId by remember { mutableStateOf(-1) }

    val focusManager = LocalFocusManager.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp)
                .verticalScroll(rememberScrollState()),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    "Yeni Görev Tanımla 📝",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 4.dp)
                )

                OutlinedTextField(
                    value = taskTitle,
                    onValueChange = { taskTitle = it },
                    label = { Text("Görev Başlığı", fontSize = 13.sp) },
                    placeholder = { Text("Örn: Dişleri fırçalamak", fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_title_input"),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 1
                )

                OutlinedTextField(
                    value = taskDesc,
                    onValueChange = { taskDesc = it },
                    label = { Text("Açıklama / Detaylar", fontSize = 13.sp) },
                    placeholder = { Text("Örn: Islatmadan 2 dakika boyunca fırçala.", fontSize = 13.sp) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("task_desc_input"),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 2
                )

                // Child Target configuration
                Text(
                    "Kime Atansın?",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Child selector pills
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = selectedChildTargetId == -1,
                            onClick = {
                                selectedChildTargetId = -1
                                focusManager.clearFocus()
                            },
                            label = { Text("Herkes (Toplu)", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                    items(children) { child ->
                        FilterChip(
                            selected = selectedChildTargetId == child.id,
                            onClick = {
                                selectedChildTargetId = child.id
                                focusManager.clearFocus()
                            },
                            label = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(child.avatarEmoji, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(child.name, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            },
                            shape = RoundedCornerShape(8.dp)
                        )
                    }
                }

                // Time specification Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            "Zaman Serbest mi?",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isTimeFree) "Kısıtlama yok, her zaman yapılabilir"
                            else "Tarih ve saat sınırıyla kısıtlanmış",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isTimeFree,
                        onCheckedChange = { isTimeFree = it }
                    )
                }

                // Conditional date-time selection
                AnimatedVisibility(visible = !isTimeFree) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Süre Sınırı Detayları:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = taskDate,
                                onValueChange = { taskDate = it },
                                label = { Text("Tarih", fontSize = 12.sp) },
                                placeholder = { Text("Bugün / 15 Haziran", fontSize = 11.sp) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("task_date_input"),
                                maxLines = 1,
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = taskTime,
                                onValueChange = { taskTime = it },
                                label = { Text("Saat Sınırı", fontSize = 12.sp) },
                                placeholder = { Text("Cuma akşam / 18:00", fontSize = 11.sp) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("task_time_input"),
                                maxLines = 1,
                                shape = RoundedCornerShape(12.dp)
                            )
                        }

                        // Shortcuts row for Date
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            TextButton(
                                onClick = { taskDate = "Bugün" },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Bugün", fontSize = 11.sp)
                            }
                            TextButton(
                                onClick = { taskDate = "Yarın" },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Yarın", fontSize = 11.sp)
                            }
                            TextButton(
                                onClick = { taskTime = "18:00" },
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                            ) {
                                Text("Akşam (18:00)", fontSize = 11.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Vazgeç", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Button(
                        onClick = {
                            if (taskTitle.trim().isNotEmpty()) {
                                onConfirm(
                                    taskTitle.trim(),
                                    taskDesc.trim(),
                                    isTimeFree,
                                    if (isTimeFree) null else taskDate.trim().ifEmpty { "Belirtilmedi" },
                                    if (isTimeFree) null else taskTime.trim().ifEmpty { "Belirtilmedi" },
                                    if (selectedChildTargetId == -1) null else selectedChildTargetId
                                )
                            }
                        },
                        modifier = Modifier
                            .weight(1.5f)
                            .testTag("confirm_add_task_btn"),
                        enabled = taskTitle.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Görevi Ekle", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
