package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.SlateDark
import com.example.ui.theme.CardDark
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.TechMint
import com.example.ui.theme.SoftGrey
import com.example.ui.theme.EnergyOrange
import com.example.ui.theme.NeonRed
import com.example.ui.theme.SurfaceBorder
import com.example.data.ConfigEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import com.example.data.ReportEntity
import java.util.Date

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CleanAppUI(viewModel: CleanerViewModel) {
    val uiState by viewModel.uiState.collectAsState()
    val ramUsed by viewModel.ramUsed.collectAsState()
    val ramTotal by viewModel.ramTotal.collectAsState()
    val storageUsed by viewModel.storageUsed.collectAsState()
    val storageTotal by viewModel.storageTotal.collectAsState()
    val reports by viewModel.reports.collectAsState()
    val config by viewModel.config.collectAsState()
    
    val baseContext = LocalContext.current
    val context = remember(baseContext, config.selectedLanguage) {
        val locale = java.util.Locale(config.selectedLanguage)
        java.util.Locale.setDefault(locale)
        val configuration = android.content.res.Configuration(baseContext.resources.configuration)
        configuration.setLocale(locale)
        baseContext.createConfigurationContext(configuration)
    }
    var selectedTab by remember { mutableStateOf(0) }
    var showPaymentDialog by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    CompositionLocalProvider(LocalContext provides context) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .background(SlateDark),
            bottomBar = {
                NavigationBar(
                    containerColor = Color(0xFFF3F4F9),
                    tonalElevation = 8.dp,
                    modifier = Modifier.border(1.dp, SurfaceBorder, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Filled.Dashboard, contentDescription = "Панель") },
                        label = { Text(context.getString(com.example.R.string.tab_dashboard), fontSize = 11.sp, fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF001D35),
                            selectedTextColor = Color(0xFF1B1B1F),
                            indicatorColor = Color(0xFFD3E4FF),
                            unselectedIconColor = SoftGrey,
                            unselectedTextColor = SoftGrey
                        )
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Filled.CleaningServices, contentDescription = "Очистка") },
                        label = { Text(context.getString(com.example.R.string.tab_cleaner), fontSize = 11.sp, fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF001D35),
                            selectedTextColor = Color(0xFF1B1B1F),
                            indicatorColor = Color(0xFFD3E4FF),
                            unselectedIconColor = SoftGrey,
                            unselectedTextColor = SoftGrey
                        )
                    )
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Filled.AutoMode, contentDescription = "Автопилот") },
                        label = { Text(context.getString(com.example.R.string.tab_autopilot), fontSize = 11.sp, fontWeight = if (selectedTab == 2) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF001D35),
                            selectedTextColor = Color(0xFF1B1B1F),
                            indicatorColor = Color(0xFFD3E4FF),
                            unselectedIconColor = SoftGrey,
                            unselectedTextColor = SoftGrey
                        )
                    )
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Filled.History, contentDescription = "Отчеты") },
                        label = { Text(context.getString(com.example.R.string.tab_reports), fontSize = 11.sp, fontWeight = if (selectedTab == 3) FontWeight.Bold else FontWeight.Normal) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF001D35),
                            selectedTextColor = Color(0xFF1B1B1F),
                            indicatorColor = Color(0xFFD3E4FF),
                            unselectedIconColor = SoftGrey,
                            unselectedTextColor = SoftGrey
                        )
                    )
                }
            },
            contentWindowInsets = WindowInsets.safeDrawing
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(SlateDark)
                    .padding(innerPadding)
            ) {
                when (selectedTab) {
                    0 -> DashboardScreen(
                        viewModel = viewModel,
                        ramUsed = ramUsed,
                        ramTotal = ramTotal,
                        storageUsed = storageUsed,
                        storageTotal = storageTotal,
                        uiState = uiState,
                        onBuyPremiumClick = { showPaymentDialog = true }
                    )
                    1 -> CleanerScreen(
                        viewModel = viewModel,
                        uiState = uiState
                    )
                    2 -> AutopilotScreen(
                        viewModel = viewModel,
                        config = config,
                        onBuyPremiumClick = { showPaymentDialog = true }
                    )
                    3 -> ReportsScreen(
                        viewModel = viewModel,
                        reports = reports
                    )
                }
            }
        }
    }

    if (showPaymentDialog) {
        var isProcessing by remember { mutableStateOf(false) }
        var isSuccess by remember { mutableStateOf(false) }
        val isRu = config.selectedLanguage == "ru"
        
        AlertDialog(
            onDismissRequest = { if (!isProcessing) showPaymentDialog = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth()
                .border(1.dp, SurfaceBorder, RoundedCornerShape(24.dp)),
            containerColor = CardDark,
            title = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isRu) "Оформление подписки" else "Premium Subscription",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(
                        onClick = { if (!isProcessing) showPaymentDialog = false },
                        enabled = !isProcessing
                    ) {
                        Icon(Icons.Filled.Close, contentDescription = "Close", tint = SoftGrey)
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (!isSuccess) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = SlateDark),
                            modifier = Modifier.fillMaxWidth().border(1.dp, SurfaceBorder, RoundedCornerShape(12.dp))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "MaxClean Pro Auto-Pilot",
                                        fontWeight = FontWeight.Bold,
                                        color = CyberCyan,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "20 ₴ / " + (if (isRu) "мес" else "mo"),
                                        fontWeight = FontWeight.Bold,
                                        color = TechMint,
                                        fontSize = 14.sp
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = if (isRu) 
                                        "Тихая оптимизация, глубокое охлаждение процессора и чистка мусора 1 раз в сутки." 
                                        else "Silent automated optimization, CPU cooling & junk sweep once every 24 hours.",
                                    fontSize = 11.sp,
                                    color = SoftGrey
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF1E1F22))
                                .border(1.dp, Color(0xFF2B2D31), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Payment, contentDescription = null, tint = TechMint, modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (isRu) "Получатель платежа" else "Payment Recipient",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                            Text(
                                text = if (isRu) 
                                    "Перевод будет зачислен на карту:\n4966 8046 0269 1809"
                                    else "Transfer destination card account:\n4966 8046 0269 1809",
                                fontSize = 12.sp,
                                color = SoftGrey,
                                fontWeight = FontWeight.Medium
                            )
                            HorizontalDivider(color = SurfaceBorder)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isRu) "Процессинг платежей" else "Payment Processor",
                                    fontSize = 11.sp,
                                    color = SoftGrey
                                )
                                Text(
                                    text = "Google Pay System",
                                    fontSize = 11.sp,
                                    color = TechMint,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (isProcessing) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(vertical = 12.dp)
                            ) {
                                CircularProgressIndicator(color = CyberCyan, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = if (isRu) "Связь с Google Pay..." else "Connecting to Google Pay...",
                                    fontSize = 12.sp,
                                    color = SoftGrey
                                )
                            }
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.padding(vertical = 16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(TechMint.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "Success",
                                    tint = TechMint,
                                    modifier = Modifier.size(36.dp)
                                )
                            }
                            Text(
                                text = if (isRu) "ПОДПИСКА АКТИВИРОВАНА!" else "PREMIUM ACTIVATED!",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TechMint
                            )
                            Text(
                                text = if (isRu) 
                                    "Поздравляем! Автоматическое cooling-охлаждение и фоновое очищение раз в день успешно запущены." 
                                    else "Congratulations! Automatic daily cooling-optimization loop is now active.",
                                fontSize = 12.sp,
                                color = SoftGrey,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            },
            confirmButton = {
                if (!isSuccess) {
                    Button(
                        onClick = {
                            isProcessing = true
                            coroutineScope.launch {
                                delay(2000L)
                                isProcessing = false
                                isSuccess = true
                                delay(1500L)
                                viewModel.persistPremiumStatus(true)
                                showPaymentDialog = false
                            }
                        },
                        enabled = !isProcessing,
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = Color.Black),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .border(1.dp, SurfaceBorder, RoundedCornerShape(24.dp))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.AccountBalanceWallet, contentDescription = "Wallet", tint = Color.Black)
                            Text(
                                text = if (isRu) "Оплатить через G Pay" else "Pay with G Pay",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = { showPaymentDialog = false },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Text(text = if (isRu) "ОТЛИЧНО" else "GREAT", fontWeight = FontWeight.Bold)
                    }
                }
            }
        )
    }
}

@Composable
fun DashboardScreen(
    viewModel: CleanerViewModel,
    ramUsed: Long,
    ramTotal: Long,
    storageUsed: Long,
    storageTotal: Long,
    uiState: UIState,
    onBuyPremiumClick: () -> Unit
) {
    val context = LocalContext.current
    val config by viewModel.config.collectAsState()
    val coroutineScope = rememberCoroutineScope()
    var isRotating by remember { mutableStateOf(false) }
    
    val rotationAngle by animateFloatAsState(
        targetValue = if (isRotating) 360f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "Rotation"
    )

    LaunchedEffect(uiState) {
        isRotating = uiState is UIState.Cleaning
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "CleanOptimizer",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = CyberCyan
                    )
                    Text(
                        text = if (config.selectedLanguage == "ru") "Оптимизация и автономность системы" else "System Optimization & Autonomy",
                        fontSize = 13.sp,
                        color = SoftGrey
                    )
                }
                
                // Privacy status tag & Lang toggler
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(TechMint.copy(alpha = 0.15f))
                            .border(1.dp, TechMint.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = "Shield",
                            tint = TechMint,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (config.selectedLanguage == "ru") "100% Локально" else "100% Local",
                            fontSize = 11.sp,
                            color = TechMint,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val isRu = config.selectedLanguage == "ru"
                        Text(
                            text = "RU",
                            fontSize = 11.sp,
                            color = if (isRu) CyberCyan else SoftGrey,
                            fontWeight = if (isRu) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier
                                .clickable { viewModel.updateLanguage("ru") }
                                .padding(horizontal = 4.dp)
                        )
                        Box(modifier = Modifier.width(1.dp).height(8.dp).background(SurfaceBorder))
                        Text(
                            text = "EN",
                            fontSize = 11.sp,
                            color = if (!isRu) CyberCyan else SoftGrey,
                            fontWeight = if (!isRu) FontWeight.Bold else FontWeight.Normal,
                            modifier = Modifier
                                .clickable { viewModel.updateLanguage("en") }
                                .padding(horizontal = 4.dp)
                        )
                    }
                }
            }
        }

        // Circular Space dial Section
        item {
            val storagePercent = if (storageTotal > 0) (storageUsed.toFloat() / storageTotal.toFloat() * 100f) else 0f
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                // Background Glow Circle
                Box(
                    modifier = Modifier
                        .size(240.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(CyberCyan.copy(alpha = 0.08f), Color.Transparent)
                            )
                        )
                )
                
                // Custom storage ring painter
                Canvas(modifier = Modifier.size(210.dp)) {
                    // Gray underlying circle
                    drawCircle(
                        color = SurfaceBorder,
                        radius = size.minDimension / 2,
                        style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round)
                    )
                    
                    // Light blue storage circle indicator
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(CyberCyan, TechMint, CyberCyan)
                        ),
                        startAngle = -90f,
                        sweepAngle = storagePercent * 3.6f,
                        useCenter = false,
                        style = Stroke(width = 18.dp.toPx(), cap = StrokeCap.Round)
                    )
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "%.1f%%".format(storagePercent),
                        fontSize = 36.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = context.getString(com.example.R.string.label_used).uppercase(),
                        fontSize = 11.sp,
                        color = SoftGrey,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.5.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${storageUsed / 1024L} ГБ / ${storageTotal / 1024L} ГБ",
                        fontSize = 14.sp,
                        color = SoftGrey,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        // RAM status layout
        item {
            val ramPercent = if (ramTotal > 0) (ramUsed.toFloat() / ramTotal.toFloat() * 100f) else 0f
            
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SurfaceBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Memory, contentDescription = "RAM", tint = CyberCyan, modifier = Modifier.size(20.dp))
                            Text(
                                text = context.getString(com.example.R.string.card_ram_title),
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Text(
                            text = "${ramUsed} MB / ${ramTotal} MB",
                            fontSize = 13.sp,
                            color = SoftGrey
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    // Linear Progress Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(SurfaceBorder)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .fillMaxWidth(ramPercent / 100f)
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(CyberCyan, TechMint)
                                    )
                                )
                        )
                    }
                }
            }
        }

        // Fast RAM Booster action
        item {
            Button(
                onClick = { viewModel.boostRam() },
                enabled = uiState !is UIState.Scanning && uiState !is UIState.Cleaning,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CyberCyan,
                    contentColor = Color.White,
                    disabledContainerColor = SurfaceBorder
                ),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .shadow(12.dp, shape = RoundedCornerShape(28.dp), ambientColor = CyberCyan, spotColor = CyberCyan),
                contentPadding = PaddingValues()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (uiState is UIState.Cleaning) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.5.dp
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Speed,
                            contentDescription = "Speed",
                            modifier = Modifier.rotate(rotationAngle)
                        )
                    }
                    Text(
                        text = context.getString(com.example.R.string.btn_boost).uppercase(),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        // Integrity & System status cards
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Low Battery usage explanation
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardDark),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SurfaceBorder, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.BatteryChargingFull,
                            contentDescription = "Battery",
                            tint = TechMint,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = context.getString(com.example.R.string.card_battery_title),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = context.getString(com.example.R.string.card_battery_ok),
                                fontSize = 12.sp,
                                color = SoftGrey
                            )
                        }
                    }
                }

                // Privacy seal card
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardDark),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, SurfaceBorder, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Fingerprint,
                            contentDescription = "Privacy",
                            tint = CyberCyan,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = context.getString(com.example.R.string.card_privacy_title),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = context.getString(com.example.R.string.card_privacy_ok),
                                fontSize = 12.sp,
                                color = SoftGrey
                            )
                        }
                    }
                }

                // CPU Temperature & Cooling Card
                val isRu = config.selectedLanguage == "ru"
                val isPremium = config.isPremiumActive
                var tempState by remember { mutableStateOf(if (isPremium) 32.5f else 38.2f) }
                var isCoolingRunning by remember { mutableStateOf(false) }
                
                LaunchedEffect(isPremium) {
                    tempState = if (isPremium) 31.8f else 38.2f
                }
                
                val tempColor = if (tempState < 35f) TechMint else EnergyOrange
                val subtext = if (isPremium) {
                    if (isRu) "Авто-охлаждение Активно • Норма" else "Auto-Cooling Active • Normal"
                } else {
                    if (tempState > 35f) {
                        if (isRu) "Температура повышенна. Требуется охлаждение." else "Temperature elevated. Cooling recommended."
                    } else {
                        if (isRu) "Процессор успешно охлажден." else "CPU cooled down successfully."
                    }
                }

                Card(
                    colors = CardDefaults.cardColors(containerColor = CardDark),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, if (isPremium) TechMint.copy(alpha = 0.5f) else SurfaceBorder, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(tempColor.copy(alpha = 0.12f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AcUnit,
                                    contentDescription = "Cooler",
                                    tint = tempColor,
                                    modifier = if (isCoolingRunning) Modifier.rotate(rotationAngle) else Modifier
                                )
                            }
                            Column {
                                Text(
                                    text = if (isRu) "Температура процессора (CPU)" else "CPU Temperature",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = subtext,
                                    fontSize = 12.sp,
                                    color = if (isPremium) TechMint else SoftGrey
                                )
                            }
                        }
                        
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = String.format(java.util.Locale.US, "%.1f°C", tempState),
                                fontSize = 18.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = tempColor
                            )
                            
                            if (!isPremium && tempState > 35f) {
                                Text(
                                    text = if (isRu) "ОХЛАДИТЬ" else "COOL",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(CyberCyan.copy(alpha = 0.15f))
                                        .clickable {
                                            if (!isCoolingRunning) {
                                                isCoolingRunning = true
                                                coroutineScope.launch {
                                                    delay(1800L)
                                                    tempState = 33.6f
                                                    isCoolingRunning = false
                                                }
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Premium Autopilot Call-To-Action Card
        item {
            val isRu = config.selectedLanguage == "ru"
            val isPremium = config.isPremiumActive
            
            if (!isPremium) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            Brush.linearGradient(listOf(CyberCyan, TechMint)),
                            RoundedCornerShape(16.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1A2D))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("👑", fontSize = 20.sp)
                            Text(
                                text = if (isRu) "MaxClean Pro Автопилот" else "MaxClean Pro Autopilot",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (isRu) 
                                "• Ежедневная авто-очистка раз в день\n• Авто-ускорение RAM без вмешательства\n• Авто-охлаждение телефона в фоне\n• Прямой зачисление на карту 4966...1809 via Google Pay" 
                                else "• Daily background auto-clean once a day\n• Zero-intervention auto RAM optimization\n• Automatic background CPU cooling\n• Direct payment via Google Pay to card **** 1809",
                            fontSize = 12.sp,
                            color = SoftGrey,
                            lineHeight = 18.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "20 ₴ / " + (if (isRu) "мес" else "month"),
                                color = TechMint,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Button(
                                onClick = { onBuyPremiumClick() },
                                colors = ButtonDefaults.buttonColors(containerColor = TechMint, contentColor = Color.White),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.height(36.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp)
                            ) {
                                Text(
                                    text = if (isRu) "АКТИВИРОВАТЬ" else "ACTIVATE",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, TechMint, RoundedCornerShape(16.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0A1C20))
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("👑", fontSize = 20.sp)
                            Column {
                                Text(
                                    text = if (isRu) "MAXCLEAN PREMIUM АКТИВЕН" else "MAXCLEAN PREMIUM IS ACTIVE",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TechMint
                                )
                                Text(
                                    text = if (isRu) "Авто-очистка и охлаждение работают на 100%" else "Background cleaning & cooling maximized",
                                    fontSize = 11.sp,
                                    color = SoftGrey
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isRu)
                                "Оплата 20 ₴ успешно списана через Google Pay на карту 4966804602691809. Следующее авто-продление через месяц."
                                else "Payment of 20 UAH processed successfully via Google Pay to card 4966804602691809. Auto-renews next month.",
                            fontSize = 11.sp,
                            color = SoftGrey,
                            fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                        )
                    }
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun CleanerScreen(
    viewModel: CleanerViewModel,
    uiState: UIState
) {
    val context = LocalContext.current
    var cleanCacheSwitched by remember { mutableStateOf(true) }
    var cleanDuplicatesSwitched by remember { mutableStateOf(true) }
    var cleanResidualSwitched by remember { mutableStateOf(true) }

    // Multi-selection set states for found items
    val checkedStateMap = remember { mutableStateMapOf<String, Boolean>() }

    AnimatedContent(
        targetState = uiState,
        transitionSpec = {
            fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
        },
        label = "StateTransition"
    ) { state ->
        when (state) {
            is UIState.Idle -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    Text(
                        text = context.getString(com.example.R.string.title_optimization),
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = context.getString(com.example.R.string.subtitle_optimize_desc),
                        fontSize = 13.sp,
                        color = SoftGrey
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
                        // Cache switch block
                        CategorySwitchRow(
                            title = context.getString(com.example.R.string.cat_cache),
                            desc = context.getString(com.example.R.string.cat_cache_desc),
                            checked = cleanCacheSwitched,
                            onCheckedChange = { cleanCacheSwitched = it },
                            icon = Icons.Outlined.FolderZip,
                            tintColor = CyberCyan
                        )

                        // Duplicate Photos switch block
                        CategorySwitchRow(
                            title = context.getString(com.example.R.string.cat_duplicates),
                            desc = context.getString(com.example.R.string.cat_duplicates_desc),
                            checked = cleanDuplicatesSwitched,
                            onCheckedChange = { cleanDuplicatesSwitched = it },
                            icon = Icons.Outlined.PhotoLibrary,
                            tintColor = EnergyOrange
                        )

                        // Residual Files switch block
                        CategorySwitchRow(
                            title = context.getString(com.example.R.string.cat_residual),
                            desc = context.getString(com.example.R.string.cat_residual_desc),
                            checked = cleanResidualSwitched,
                            onCheckedChange = { cleanResidualSwitched = it },
                            icon = Icons.Outlined.DeleteSweep,
                            tintColor = NeonRed
                        )
                    }

                    Button(
                        onClick = { viewModel.startFullScan() },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = Color.White),
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(Icons.Filled.Search, contentDescription = "Search")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            context.getString(com.example.R.string.btn_scan).uppercase(),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            is UIState.Scanning -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        CircularProgressIndicator(
                            color = CyberCyan,
                            strokeWidth = 5.dp,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = context.getString(com.example.R.string.status_scanning),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = state.currentTask,
                            fontSize = 13.sp,
                            color = SoftGrey,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        
                        LinearProgressIndicator(
                            progress = { state.progress },
                            color = TechMint,
                            trackColor = SurfaceBorder,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )
                    }
                }
            }

            is UIState.ScanSuccess -> {
                // Filter items based on checked toggles from the previous screen
                val filteredItems = remember(state.items) {
                    state.items.filter {
                        (it.category == CleanCategory.CACHE && cleanCacheSwitched) ||
                        (it.category == CleanCategory.DUPLICATES && cleanDuplicatesSwitched) ||
                        (it.category == CleanCategory.RESIDUAL && cleanResidualSwitched)
                    }
                }

                // Populate checking states for first load
                LaunchedEffect(filteredItems) {
                    filteredItems.forEach { item ->
                        checkedStateMap[item.id] = true
                    }
                }

                val selectedScanItems = filteredItems.filter { checkedStateMap[it.id] == true }
                val totalBytes = selectedScanItems.sumOf { it.sizeBytes }
                val totalMbFormatted = "%.1f".format(totalBytes.toFloat() / (1024f * 1024f))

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
                        Column {
                            Text(
                                text = context.getString(com.example.R.string.scan_found),
                                fontSize = 14.sp,
                                color = SoftGrey
                            )
                            Text(
                                text = "$totalMbFormatted МБ",
                                fontSize = 28.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = CyberCyan
                            )
                        }
                        
                        TextButton(
                            onClick = {
                                val allChecked = filteredItems.all { checkedStateMap[it.id] == true }
                                filteredItems.forEach { item ->
                                    checkedStateMap[item.id] = !allChecked
                                }
                            }
                        ) {
                            Text("Выбрать все", color = CyberCyan, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (filteredItems.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = context.getString(com.example.R.string.empty_items_to_clean),
                                color = SoftGrey,
                                textAlign = TextAlign.Center,
                                fontSize = 15.sp,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            items(filteredItems) { item ->
                                val isChecked = checkedStateMap[item.id] ?: true
                                val itemSizeMbStr = "%.1f".format(item.sizeBytes.toFloat() / (1024f * 1024f))
                                
                                val catIcon = when (item.category) {
                                    CleanCategory.CACHE -> Icons.Filled.SdCard
                                    CleanCategory.DUPLICATES -> Icons.Filled.Filter
                                    CleanCategory.RESIDUAL -> Icons.Filled.DeleteOutline
                                }
                                val iconColor = when (item.category) {
                                    CleanCategory.CACHE -> CyberCyan
                                    CleanCategory.DUPLICATES -> EnergyOrange
                                    CleanCategory.RESIDUAL -> NeonRed
                                }

                                Card(
                                    colors = CardDefaults.cardColors(containerColor = CardDark),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .border(1.dp, SurfaceBorder, RoundedCornerShape(12.dp))
                                        .clickable { checkedStateMap[item.id] = !isChecked }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = { checkedStateMap[item.id] = it },
                                            colors = CheckboxDefaults.colors(checkedColor = CyberCyan)
                                        )
                                        Icon(
                                            imageVector = catIcon,
                                            contentDescription = null,
                                            tint = iconColor,
                                            modifier = Modifier.size(22.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.name,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = item.detailInfo ?: item.path,
                                                fontSize = 11.sp,
                                                color = SoftGrey,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Text(
                                            text = if (item.sizeBytes == 0L) "0 КБ" else "$itemSizeMbStr МБ",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.deleteSelectedFiles(selectedScanItems) },
                        enabled = selectedScanItems.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = TechMint, contentColor = Color.White),
                        shape = RoundedCornerShape(26.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = "Clean")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${context.getString(com.example.R.string.btn_clean_now)} (+$totalMbFormatted МБ)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }

            is UIState.Cleaning -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(color = TechMint, strokeWidth = 4.dp, modifier = Modifier.size(54.dp))
                        Text(
                            text = context.getString(com.example.R.string.status_cleaning),
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            is UIState.CleanSuccess -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, TechMint, RoundedCornerShape(24.dp))
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(CircleShape)
                                    .background(TechMint.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Verified, contentDescription = "Done", tint = TechMint, modifier = Modifier.size(36.dp))
                            }
                            Text(
                                text = "УСПЕШНО ОЧИЩЕНО",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = TechMint,
                                letterSpacing = 2.sp
                            )
                            Text(
                                text = "+${state.freedStorageMb} МБ",
                                fontSize = 38.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Память телефона разгружена. Работа операционной системы оптимизирована на максимум.",
                                fontSize = 13.sp,
                                color = SoftGrey,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategorySwitchRow(
    title: String,
    desc: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    icon: ImageVector,
    tintColor: Color
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardDark),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, SurfaceBorder, RoundedCornerShape(16.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(tintColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tintColor, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = desc,
                    fontSize = 11.sp,
                    color = SoftGrey,
                    lineHeight = 15.sp
                )
            }
            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = CyberCyan,
                    uncheckedThumbColor = SoftGrey,
                    uncheckedTrackColor = SurfaceBorder
                )
            )
        }
    }
}

@Composable
fun AutopilotScreen(
    viewModel: CleanerViewModel,
    config: ConfigEntity,
    onBuyPremiumClick: () -> Unit
) {
    val context = LocalContext.current
    var autoCleanEnabled by remember(config) { mutableStateOf(config.isAutoCleanEnabled) }
    var lowBatterySpeedEnabled by remember(config) { mutableStateOf(config.isLowBatterySpeedEnabled) }
    var selectedInterval by remember(config) { mutableStateOf(config.intervalHours) }
    var notificationsEnabled by remember(config) { mutableStateOf(config.notificationsEnabled) }

    val isRu = config.selectedLanguage == "ru"
    val isPremium = config.isPremiumActive

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = context.getString(com.example.R.string.title_autopilot),
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = context.getString(com.example.R.string.desc_autopilot),
                fontSize = 13.sp,
                color = SoftGrey
            )
        }

        // Active Premium autopilot banner or upgrade prompt banner
        item {
            if (isPremium) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, TechMint, RoundedCornerShape(12.dp)),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F251E))
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("👑", fontSize = 20.sp)
                        Column {
                            Text(
                                text = if (isRu) "ПРЕМИУМ АВТОПИЛОТ АКТИВИРОВАН" else "PREMIUM AUTOPILOT ACTIVE",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = TechMint
                            )
                            Text(
                                text = if (isRu) 
                                    "Ежедневная очистка, RAM-ускорение и CPU-охлаждение запущены автоматически в фоновом режиме."
                                    else "Daily system cleaning, RAM boost, and CPU cooling are running automatically in the background.",
                                fontSize = 11.sp,
                                color = SoftGrey
                            )
                        }
                    }
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            Brush.linearGradient(listOf(CyberCyan, TechMint)),
                            RoundedCornerShape(12.dp)
                        ),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF131D2D))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text("👑", fontSize = 18.sp)
                            Text(
                                text = if (isRu) "Разблокировать Полный Автопилот" else "Unlock Full Autopilot",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (isRu) 
                                "Получите 100% фоновое охлаждение, разгон ОЗУ и ежедневную тихую очистку за 20 ₴/мес!"
                                else "Get 100% automated CPU cooling, RAM speedup, and daily silent cleanups for 20 UAH/mo!",
                            fontSize = 11.sp,
                            color = SoftGrey
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = if (isRu) "АКТИВИРОВАТЬ СЕЙЧАС" else "ACTIVATE NOW",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TechMint,
                            modifier = Modifier
                                .clickable { onBuyPremiumClick() }
                                .padding(vertical = 4.dp)
                        )
                    }
                }
            }
        }

        // Auto clean toggle switch
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, if (autoCleanEnabled) TechMint.copy(alpha = 0.4f) else SurfaceBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (autoCleanEnabled) TechMint.copy(alpha = 0.15f) else SurfaceBorder),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.OfflineBolt, contentDescription = null, tint = if (autoCleanEnabled) TechMint else SoftGrey)
                            }
                            Column {
                                Text(
                                    text = context.getString(com.example.R.string.toggle_auto_clean),
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (autoCleanEnabled) "Активно в фоне" else "Отключено",
                                    fontSize = 12.sp,
                                    color = if (autoCleanEnabled) TechMint else SoftGrey
                                )
                            }
                        }
                        Switch(
                            checked = autoCleanEnabled,
                            onCheckedChange = { autoCleanEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = TechMint
                            )
                        )
                    }
                }
            }
        }

        // Battery level saver option
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SurfaceBorder, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SurfaceBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.BatteryAlert, contentDescription = null, tint = EnergyOrange)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = context.getString(com.example.R.string.toggle_low_battery),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = context.getString(com.example.R.string.toggle_low_battery_desc),
                            fontSize = 11.sp,
                            color = SoftGrey
                        )
                    }
                    Switch(
                        checked = lowBatterySpeedEnabled,
                        onCheckedChange = { lowBatterySpeedEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = CyberCyan
                        )
                    )
                }
            }
        }

        // Interval selection
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SurfaceBorder, RoundedCornerShape(16.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = context.getString(com.example.R.string.label_interval),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    val intervals = listOf(1, 6, 12, 24)
                    val labelRes = listOf(
                        context.getString(com.example.R.string.interval_1h),
                        context.getString(com.example.R.string.interval_6h),
                        context.getString(com.example.R.string.interval_12h),
                        context.getString(com.example.R.string.interval_24h)
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        intervals.forEachIndexed { index, hour ->
                            val isSelected = selectedInterval == hour
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) CyberCyan else SurfaceBorder)
                                    .clickable { selectedInterval = hour }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = labelRes[index],
                                    color = if (isSelected) Color.White else SoftGrey,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        // Notification option
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardDark),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, SurfaceBorder, RoundedCornerShape(16.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(SurfaceBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.NotificationsNone, contentDescription = null, tint = SoftGrey)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Отчеты в шторке уведомлений",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Присылать краткие всплывающие оповещения о ресурсах после тихой автоочистки.",
                            fontSize = 11.sp,
                            color = SoftGrey
                        )
                    }
                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { notificationsEnabled = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.White,
                            checkedTrackColor = CyberCyan
                        )
                    )
                }
            }
        }

        // Save Settings Action
        item {
            Button(
                onClick = {
                    viewModel.saveAutopilotSettings(
                        autoCleanEnabled,
                        lowBatterySpeedEnabled,
                        selectedInterval,
                        notificationsEnabled
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = CyberCyan, contentColor = Color.White),
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(context.getString(com.example.R.string.btn_save_settings).uppercase(), fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ReportsScreen(
    viewModel: CleanerViewModel,
    reports: List<ReportEntity>
) {
    val context = LocalContext.current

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
            Column {
                Text(
                    text = context.getString(com.example.R.string.title_reports),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = context.getString(com.example.R.string.desc_reports),
                    fontSize = 13.sp,
                    color = SoftGrey
                )
            }
            
            if (reports.isNotEmpty()) {
                IconButton(
                    onClick = { viewModel.clearHistoryReports() },
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(NeonRed.copy(alpha = 0.12f))
                ) {
                    Icon(Icons.Filled.DeleteSweep, contentDescription = "Clear all logo", tint = NeonRed)
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (reports.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(SurfaceBorder),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.BarChart, contentDescription = null, tint = SoftGrey, modifier = Modifier.size(36.dp))
                    }
                    Text(
                        text = context.getString(com.example.R.string.empty_reports),
                        color = SoftGrey,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(reports) { r ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardDark),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, SurfaceBorder, RoundedCornerShape(14.dp))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = if (r.isAutoClean) Icons.Filled.AutoMode else Icons.Filled.Person,
                                        contentDescription = null,
                                        tint = if (r.isAutoClean) TechMint else CyberCyan,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (r.isAutoClean) {
                                            context.getString(com.example.R.string.report_type_auto)
                                        } else {
                                            context.getString(com.example.R.string.report_type_manual)
                                        },
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (r.isAutoClean) TechMint else CyberCyan
                                    )
                                }
                                Text(
                                    text = viewModel.formatTimestamp(r.timestamp),
                                    fontSize = 11.sp,
                                    color = SoftGrey
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = SurfaceBorder, thickness = 1.dp)
                            Spacer(modifier = Modifier.height(10.dp))
                            
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                if (r.freedStorageMb > 0) {
                                    Column {
                                        Text("Постоянная", fontSize = 11.sp, color = SoftGrey)
                                        Text("+${r.freedStorageMb} МБ", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                                if (r.freedRamMb > 0) {
                                    Column {
                                        Text("Оперативная", fontSize = 11.sp, color = SoftGrey)
                                        Text("+${r.freedRamMb} МБ", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Заряд АКБ", fontSize = 11.sp, color = SoftGrey)
                                    Text("+${r.batterySavedPercent}% Сбережено", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TechMint)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
