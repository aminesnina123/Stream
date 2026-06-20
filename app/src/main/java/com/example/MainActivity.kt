package com.example

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.SleekRedAlert
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val requestNotificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (!isGranted) {
            Toast.makeText(this, "ملاحظة: تحتاج لإذن الإشعارات لمتابعة حالة البث في الخلفية بوضوح.", Toast.LENGTH_LONG).show()
        }
    }

    private val requestAudioPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            Toast.makeText(this, "تم تفعيل إذن الصوت.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Fast request permissions on startup
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        requestAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)

        setContent {
            MyApplicationTheme {
                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("main_scaffold"),
                    containerColor = MaterialTheme.colorScheme.background
                ) { innerPadding ->
                    MainNavigationContainer(
                        modifier = Modifier.padding(innerPadding),
                        activityContext = this
                    )
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        // Synchronously refresh values if changed from floating window
    }
}

enum class ActiveTab(val id: String, val title: String) {
    DASHBOARD("dashboard", "لوحة البث السريع"),
    OVERLAYS("overlays", "تنسيق الملاعب والإضافات"),
    PLATFORMS("platforms", "مفاتيح البث والمنصات")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainNavigationContainer(
    modifier: Modifier = Modifier,
    activityContext: MainActivity
) {
    var activeTab by remember { mutableStateOf(ActiveTab.DASHBOARD) }
    val isStreaming by LiveStreamManager.isStreaming.collectAsStateWithLifecycle()
    val streamStatus by LiveStreamManager.streamingStatus.collectAsStateWithLifecycle()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // High fidelity sports header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_stadium_banner),
                contentDescription = "ملعب البث المفتوح بنبض رقمي",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            // Premium green overlay gradient
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.2f),
                                Color(0xFF0C130E)
                            )
                        )
                    )
            )

            // Dynamic Live Badge Header
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isStreaming) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFF3B30))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "مباشر الآن",
                            color = Color(0xFFFF3B30),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF00FF87))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "جاهز للبث المتعدد",
                            color = Color(0xFF00FF87),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "بث الملاعب المتعدد ⚽",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        // Horizontal navigation tabs
        TabRow(
            selectedTabIndex = activeTab.ordinal,
            containerColor = MaterialTheme.colorScheme.surface,
            contentColor = MaterialTheme.colorScheme.primary
        ) {
            ActiveTab.values().forEach { tab ->
                Tab(
                    selected = activeTab == tab,
                    onClick = { activeTab = tab },
                    text = {
                        Text(
                            text = tab.title,
                            fontSize = 13.sp,
                            fontWeight = if (activeTab == tab) FontWeight.Bold else FontWeight.Normal,
                            fontFamily = FontFamily.SansSerif
                        )
                    },
                    selectedContentColor = MaterialTheme.colorScheme.primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
            }
        }

        // Dynamic view content with quick fade-in/fade-out transitions
        AnimatedContent(
            targetState = activeTab,
            transitionSpec = {
                fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(150))
            },
            modifier = Modifier
                .weight(1.0f)
                .fillMaxWidth(),
            label = "tab_animation"
        ) { targetTab ->
            when (targetTab) {
                ActiveTab.DASHBOARD -> DashboardScreen(activityContext = activityContext)
                ActiveTab.OVERLAYS -> OverlayEditorScreen(activityContext = activityContext)
                ActiveTab.PLATFORMS -> PlatformsScreen()
            }
        }
    }
}

@Composable
fun DashboardScreen(activityContext: MainActivity) {
    val context = LocalContext.current
    val isStreaming by LiveStreamManager.isStreaming.collectAsStateWithLifecycle()
    val streamStatus by LiveStreamManager.streamingStatus.collectAsStateWithLifecycle()
    val audioMode by LiveStreamManager.audioMode.collectAsStateWithLifecycle()
    val cropRatio by LiveStreamManager.cropRatio.collectAsStateWithLifecycle()
    val cropPercent by LiveStreamManager.cropPercent.collectAsStateWithLifecycle()

    // Metrics monitoring
    val bitrate by LiveStreamManager.bitrateKbps.collectAsStateWithLifecycle()
    val fps by LiveStreamManager.fps.collectAsStateWithLifecycle()
    val packets by LiveStreamManager.packetsSent.collectAsStateWithLifecycle()
    val activeSecs by LiveStreamManager.activeTimeSeconds.collectAsStateWithLifecycle()
    val logs by LiveStreamManager.logs.collectAsStateWithLifecycle()

    val fbEnabled by LiveStreamManager.facebookEnabled.collectAsStateWithLifecycle()
    val ytEnabled by LiveStreamManager.youtubeEnabled.collectAsStateWithLifecycle()
    val ttEnabled by LiveStreamManager.tiktokEnabled.collectAsStateWithLifecycle()

    val fbKey by LiveStreamManager.facebookKey.collectAsStateWithLifecycle()
    val ytKey by LiveStreamManager.youtubeKey.collectAsStateWithLifecycle()
    val ttKey by LiveStreamManager.tiktokKey.collectAsStateWithLifecycle()

    var showFloatingPopupWarning by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Stream Status Display Panel
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🚀 حالة البث المتعدد المشترك",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Text(
                            text = streamStatus,
                            color = if (isStreaming) Color(0xFFFF453A) else Color(0xFF00C853),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(
                                    if (isStreaming) Color(0xFFFF453A).copy(alpha = 0.12f)
                                    else Color(0xFF00C853).copy(alpha = 0.12f),
                                    RoundedCornerShape(6.dp)
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Broadcast targets overview (invisible when streaming starts)
                    if (!isStreaming) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PlatformBadge(name = "فيسبوك", active = fbEnabled && fbKey.isNotEmpty())
                            PlatformBadge(name = "يوتيوب", active = ytEnabled && ytKey.isNotEmpty())
                            PlatformBadge(name = "تيكتوك", active = ttEnabled && ttKey.isNotEmpty())
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Simulated streaming metric indicators
                    if (isStreaming) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            MetricItem(label = "معدل البث الإجمالي", value = "$bitrate kb/s", textColor = MaterialTheme.colorScheme.primary)
                            MetricItem(label = "الإطارات النشطة", value = "$fps fps", textColor = MaterialTheme.colorScheme.primary)
                            MetricItem(label = "الحزم المرسلة", value = "$packets", textColor = MaterialTheme.colorScheme.onSurface)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            val hours = activeSecs / 3600
                            val mins = (activeSecs % 3600) / 60
                            val secs = activeSecs % 60
                            val timeStr = String.format("%02d:%02d:%02d", hours, mins, secs)

                            MetricItem(label = "مدة البث المباشر المزدوج", value = timeStr, textColor = MaterialTheme.colorScheme.primary)
                            MetricItem(label = "مستوى التغطية الرقمية", value = "${cropPercent}% (${cropRatio.arabicText})", textColor = MaterialTheme.colorScheme.onSurface)
                        }
                    } else {
                        // Empty metrics state with useful arabic guide
                        Text(
                            text = "البث مغلق حالياً. حدد منصات البث وأدخل مفاتيح البث المزدوج لتنشيط محاكاة التدفق والارتباط المتوازن للشبكة.",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                            fontSize = 12.sp,
                            textAlign = TextAlign.Start,
                            lineHeight = 18.sp
                        )
                    }
                }
            }
        }

        // Action controls for Broadcast
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "⚙️ التحكم وإدارة أجهزة البث",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    if (!isStreaming) {
                        // Launch Stream Button
                        Button(
                            onClick = {
                                // Confirm at least one platform is active & configured
                                val anyPlatformActive = (fbEnabled && fbKey.isNotEmpty()) ||
                                                        (ytEnabled && ytKey.isNotEmpty()) ||
                                                        (ttEnabled && ttKey.isNotEmpty())

                                if (!anyPlatformActive) {
                                    Toast.makeText(
                                        context,
                                        "يرجى تمكين منصة بث واحدة على الأقل وإدخال مفتاح البث الخاص بها من تبويب المنصات!",
                                        Toast.LENGTH_LONG
                                    ).show()
                                } else {
                                    LiveStreamManager.startStreaming()
                                    LiveStreamManager.addLog("تم إطلاق البث المتعدد المشترك بنجاح 🚀")

                                    // Launch Service
                                    val intent = Intent(context, LiveStreamService::class.java).apply {
                                        putExtra("SHOW_FLOATING", true) // requesting floating overlay
                                    }

                                    // If overlay permission is missing, show a beautiful in-app guidance warning
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
                                        showFloatingPopupWarning = true
                                    }

                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                        context.startForegroundService(intent)
                                    } else {
                                        context.startService(intent)
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SleekRedAlert, contentColor = Color.White),
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("start_stream_button")
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "بدء البث المتعدد وشاشة الهاتف 🚀",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    } else {
                        // Stop Stream Button
                        Button(
                            onClick = {
                                LiveStreamManager.stopStreaming()
                                val intent = Intent(context, LiveStreamService::class.java).apply {
                                    action = "STOP"
                                }
                                context.startService(intent)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF555555), contentColor = Color.White),
                            shape = CircleShape,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("stop_stream_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "إيقاف البث فوراً ⏹️",
                                color = Color.White,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Reset preset match
                    TextButton(
                        onClick = { LiveStreamManager.resetMatch() },
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .testTag("reset_match_data")
                    ) {
                        Text(
                            text = "🧹 تصفير بيانات اللقاء والمؤقت",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Screen orientation controller card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "🔄 اتجاه وعرض الشاشة (Portrait / Landscape)",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "يتيح لك التطبيق تدوير الشاشة أفقياً لمراقبة البث بملء الشاشة أو رأسياً للتحكم السريع في اللوحة والمفاتيح.",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val currentOrientation = activityContext.requestedOrientation

                        // Option 1: Portrait Row Item
                        val isPortrait = currentOrientation == ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isPortrait) MaterialTheme.colorScheme.primary 
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                                )
                                .clickable {
                                    activityContext.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
                                    LiveStreamManager.addLog("الشاشة 🔄: تم تحويل التطبيق للوضع الرأسي (عمودي).")
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "📱 رأسي",
                                color = if (isPortrait) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Option 2: Landscape Row Item
                        val isLandscape = currentOrientation == ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isLandscape) MaterialTheme.colorScheme.primary 
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                                )
                                .clickable {
                                    activityContext.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                                    LiveStreamManager.addLog("الشاشة 🔄: تم تحويل التطبيق للوضع الأفقي (عرضي).")
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "📺 أفقي",
                                color = if (isLandscape) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Option 3: Auto
                        val isAuto = currentOrientation != ActivityInfo.SCREEN_ORIENTATION_PORTRAIT && currentOrientation != ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isAuto) MaterialTheme.colorScheme.primary 
                                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                                )
                                .clickable {
                                    activityContext.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                    LiveStreamManager.addLog("الشاشة 🔄: الوضع التلقائي.")
                                }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "🔄 تلقائي",
                                color = if (isAuto) Color.White else MaterialTheme.colorScheme.onSurface,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // External Audio Settings (Mute external voice requirement)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🔊 إعدادات الصوت ومصدر البث",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "يتيح لك التطبيق كتم المايكروفون لمنع التقاط الضوضاء الأصوات الخارجية وتوجيه صوت الهاتف الداخلي فقط.",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    AudioMode.values().forEach { mode ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    LiveStreamManager.audioMode.value = mode
                                    LiveStreamManager.addLog("تغيير الصوت 🔊: تم التبديل إلى ${mode.arabicText}.")
                                }
                                .padding(vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = audioMode == mode,
                                onClick = {
                                    LiveStreamManager.audioMode.value = mode
                                    LiveStreamManager.addLog("تغيير الصوت 🔊: تم التبديل إلى ${mode.arabicText}.")
                                },
                                colors = RadioButtonDefaults.colors(
                                    selectedColor = MaterialTheme.colorScheme.primary,
                                    unselectedColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                )
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = mode.arabicText,
                                color = if (audioMode == mode) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                fontSize = 13.sp,
                                fontWeight = if (audioMode == mode) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                    }
                }
            }
        }

        // Live Log Board (Arabic Logs)
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "📜 سجل العمليات وتدفق الاتصال",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { LiveStreamManager.clearLogs() }) {
                            Text(text = "مسح", color = SleekRedAlert, fontSize = 11.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .weight(1f),
                        color = Color(0xFF1E1E24),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF2D2D37))
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(10.dp),
                            reverseLayout = true
                        ) {
                            items(logs.reversed()) { log ->
                                Text(
                                    text = log,
                                    color = if (log.contains("هدف") || log.contains("نجاح")) Color(0xFF00FF87)
                                            else if (log.contains("تحديث") || log.contains("تغيير")) Color(0xFF4CAF50)
                                            else Color(0xFFE2E8F0),
                                    fontSize = 10.1.sp,
                                    fontFamily = FontFamily.Monospace,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    lineHeight = 15.sp,
                                    textAlign = TextAlign.Start
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Permission Alert Window Overlay explanation dialog
    if (showFloatingPopupWarning) {
        AlertDialog(
            onDismissRequest = { showFloatingPopupWarning = false },
            title = {
                Text(
                    text = "تفعيل إذن اللوحة العائمة 💻",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = "لمتابعة وتعديل أهداف المباراة والعد التنازلي التبادلي أثناء لعب ألعاب كرة القدم أو تصفح الهاتف دون غلق البث المباشر، يرجى تمكين إذن 'الظهور فوق التطبيقات'.",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showFloatingPopupWarning = false
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            val intent = Intent(
                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                Uri.parse("package:${activityContext.packageName}")
                            )
                            activityContext.startActivity(intent)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("انتقل للهاتف وفعل الإذن", color = MaterialTheme.colorScheme.onPrimary)
                }
            },
            dismissButton = {
                TextButton(onClick = { showFloatingPopupWarning = false }) {
                    Text("تابع بدون اللوحة العائمة", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }
}

@Composable
fun OverlayEditorScreen(activityContext: MainActivity) {
    val context = LocalContext.current
    var isEditingLayout by remember { mutableStateOf(false) }

    // Live variables for real-time soccer preview mapping
    val teamAName by LiveStreamManager.teamAName.collectAsStateWithLifecycle()
    val teamBName by LiveStreamManager.teamBName.collectAsStateWithLifecycle()
    val teamALogo by LiveStreamManager.teamALogo.collectAsStateWithLifecycle()
    val teamBLogo by LiveStreamManager.teamBLogo.collectAsStateWithLifecycle()
    val teamAColor by LiveStreamManager.teamAColor.collectAsStateWithLifecycle()
    val teamBColor by LiveStreamManager.teamBColor.collectAsStateWithLifecycle()

    val scoreA by LiveStreamManager.scoreA.collectAsStateWithLifecycle()
    val scoreB by LiveStreamManager.scoreB.collectAsStateWithLifecycle()

    val matchPeriod by LiveStreamManager.matchPeriod.collectAsStateWithLifecycle()
    val timerMins by LiveStreamManager.timerMinutes.collectAsStateWithLifecycle()
    val timerSecs by LiveStreamManager.timerSeconds.collectAsStateWithLifecycle()
    val timerIsRunning by LiveStreamManager.timerIsRunning.collectAsStateWithLifecycle()

    val overlayPosition by LiveStreamManager.overlayPosition.collectAsStateWithLifecycle()
    val overlayScale by LiveStreamManager.overlayScale.collectAsStateWithLifecycle()
    val overlayVisible by LiveStreamManager.overlayVisible.collectAsStateWithLifecycle()

    val cropRatio by LiveStreamManager.cropRatio.collectAsStateWithLifecycle()
    val cropPercent by LiveStreamManager.cropPercent.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // High fidelity soccer overlay visual simulator
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "📺 معاينة البث وشاشة الهاتف (حجم وتعديل العرض) Live",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(bottom = 10.dp)
                    )

                    // Virtual phone canvas showing dynamic green tactical football pitch
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(Color(0xFF2E7D32), Color(0xFF1B5E20)),
                                    radius = 350f
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                    ) {
                        // Tactical pitch white lines
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawCircle(
                                color = Color.White.copy(alpha = 0.11f),
                                radius = size.height / 3.5f,
                                center = center,
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx())
                            )
                            drawLine(
                                color = Color.White.copy(alpha = 0.11f),
                                start = androidx.compose.ui.geometry.Offset(0f, size.height / 2),
                                end = androidx.compose.ui.geometry.Offset(size.width, size.height / 2),
                                strokeWidth = 2.dp.toPx()
                            )
                        }

                        // Simulated crop box based on selected cropPercent/cropRatio
                        val croppedBorderColor = Color(0xFF00FF87).copy(alpha = 0.5f)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(
                                    horizontal = ((100 - cropPercent) * 0.8f).dp,
                                    vertical = ((100 - cropPercent) * 0.4f).dp
                                )
                                .border(2.dp, croppedBorderColor, RoundedCornerShape(6.dp))
                        ) {
                            if (cropPercent < 100) {
                                Text(
                                    text = "منطقة العرض النشطة المحددة (${cropRatio.arabicText})",
                                    color = Color(0xFF00FF87),
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .background(Color.Black.copy(alpha = 0.6f))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                )
                            }
                        }

                        // Floating dynamic score overlays based on User positioning
                        if (overlayVisible) {
                            val alignment = when (overlayPosition) {
                                OverlayPosition.TOP_LEFT -> Alignment.TopStart
                                OverlayPosition.TOP_RIGHT -> Alignment.TopEnd
                                OverlayPosition.TOP_CENTER -> Alignment.TopCenter
                                OverlayPosition.BOTTOM_CENTER -> Alignment.BottomCenter
                            }

                            // Dynamic styled Scoreboard matching exact user customization variables!
                            Column(
                                modifier = Modifier
                                    .align(alignment)
                                    .padding(8.dp)
                                    .shadow(elevation = 6.dp, RoundedCornerShape(12.dp))
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(Color.Black.copy(alpha = 0.82f))
                                    .border(1.dp, Color(0xFF00FF87).copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = (10 * overlayScale).dp, vertical = (4 * overlayScale).dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    // Team A Shield Shape
                                    TeamBadgeMini(logo = teamALogo, teamColor = Color(teamAColor), scale = overlayScale)
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text(
                                        text = teamAName,
                                        color = Color.White,
                                        fontSize = (11 * overlayScale).sp,
                                        fontWeight = FontWeight.Bold
                                    )

                                    // Score counter Capsule
                                    Row(
                                        modifier = Modifier
                                            .padding(horizontal = 6.dp)
                                            .background(
                                                Color(0xFF1E293B),
                                                RoundedCornerShape(4.dp)
                                            )
                                            .padding(horizontal = 6.dp, vertical = 1.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "$scoreA",
                                            color = Color(0xFF00FF87),
                                            fontSize = (12 * overlayScale).sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = " - ",
                                            color = Color.White,
                                            fontSize = (12 * overlayScale).sp
                                        )
                                        Text(
                                            text = "$scoreB",
                                            color = Color(0xFF00FF87),
                                            fontSize = (12 * overlayScale).sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }

                                    Text(
                                        text = teamBName,
                                        color = Color.White,
                                        fontSize = (11 * overlayScale).sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(2.dp))
                                    // Team B Shield Shape
                                    TeamBadgeMini(logo = teamBLogo, teamColor = Color(teamBColor), scale = overlayScale)
                                }

                                // Clock line inside the simulated overlay
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(if (timerIsRunning) Color(0xFF00FF87) else Color(0xFFFF5252))
                                    )
                                    val formattedTime = String.format("%02d:%02d", timerMins, timerSecs)
                                    Text(
                                        text = "$matchPeriod | $formattedTime",
                                        color = Color.LightGray,
                                        fontSize = (10 * overlayScale).sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Clock Ticker fast operations card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "⏱️ إعدادات عداد توقيت اللقاء والنتيجة",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Play/Pause timer
                        Button(
                            onClick = {
                                val state = !timerIsRunning
                                LiveStreamManager.timerIsRunning.value = state
                                LiveStreamManager.addLog("المؤقت ⏱️: تم " + (if (state) "بدء سريان" else "إيقاف") + " العداد الزمني.")
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (timerIsRunning) Color(0xFFFF9500) else MaterialTheme.colorScheme.primary,
                                contentColor = if (timerIsRunning) Color.Black else Color.White
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(44.dp)
                        ) {
                            if (timerIsRunning) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 4.dp)
                                ) {
                                    Box(Modifier.size(width = 3.dp, height = 12.dp).background(Color.Black))
                                    Box(Modifier.size(width = 3.dp, height = 12.dp).background(Color.Black))
                                }
                            } else {
                                Icon(
                                    Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (timerIsRunning) "إيقاف مؤقت للعداد" else "بدء عداد المباراة",
                                color = if (timerIsRunning) Color.Black else Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        // Edit current minutes directly
                        OutlinedButton(
                            onClick = {
                                // Fast increment minutes shortcut
                                val offsetMins = (timerMins + 5)
                                LiveStreamManager.timerMinutes.value = if (offsetMins > 120) 0 else offsetMins
                                LiveStreamManager.addLog("العداد ⏱️: تم قفز المؤقت +5 دقائق.")
                            },
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text("+5 دقائق", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Period customizer Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "شوط اللقاء:",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp,
                            modifier = Modifier.width(90.dp)
                        )

                        listOf("الشوط الأول", "الشوط الثاني", "أشواط إضافية").forEach { period ->
                            val selected = matchPeriod == period
                            Box(
                                modifier = Modifier
                                    .padding(end = 6.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary 
                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                                    )
                                    .clickable {
                                        LiveStreamManager.matchPeriod.value = period
                                        LiveStreamManager.addLog("عداد المباريات ⚽: تم تغيير رمز الشوط إلى $period.")
                                    }
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = period,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Teams Info Customizer Form
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "🛡️ تكوين وتصميم أندية اللقاء والشعار",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Team A Setup Form
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "الفريق الأول (المضيف):", color = SleekRedAlert, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = teamAName,
                            onValueChange = { LiveStreamManager.teamAName.value = it },
                            placeholder = { Text("مثال: الأهلي", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        )

                        // Goal Controls Team A
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "أهداف ${teamAName}:", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            Button(
                                onClick = { if (scoreA > 0) LiveStreamManager.scoreA.value -= 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                                modifier = Modifier.size(38.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) { Text("-", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold) }
                            Text(text = "$scoreA", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(horizontal = 6.dp))
                            Button(
                                onClick = { LiveStreamManager.scoreA.value += 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.size(38.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) { Text("+", color = Color.White, fontWeight = FontWeight.ExtraBold) }
                        }

                        // Logo Selectors Team A
                        Text(text = "شعار النادي:", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f), fontSize = 11.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TeamLogo.values().forEach { logo ->
                                val active = teamALogo == logo
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (active) MaterialTheme.colorScheme.primary 
                                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                                        )
                                        .clickable { LiveStreamManager.teamALogo.value = logo }
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = "${logo.symbol} ${logo.arabicText}",
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                    // Team B Setup Form
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "الفريق الثاني (الضيف):", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        OutlinedTextField(
                            value = teamBName,
                            onValueChange = { LiveStreamManager.teamBName.value = it },
                            placeholder = { Text("مثال: الزمالك", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                            ),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                        )

                        // Goal Controls Team B
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "أهداف ${teamBName}:", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp, modifier = Modifier.weight(1f))
                            Button(
                                onClick = { if (scoreB > 0) LiveStreamManager.scoreB.value -= 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f)),
                                modifier = Modifier.size(38.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) { Text("-", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.ExtraBold) }
                            Text(text = "$scoreB", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.padding(horizontal = 6.dp))
                            Button(
                                onClick = { LiveStreamManager.scoreB.value += 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                modifier = Modifier.size(38.dp),
                                contentPadding = PaddingValues(0.dp)
                            ) { Text("+", color = Color.White, fontWeight = FontWeight.ExtraBold) }
                        }

                        // Logo Selectors Team B
                        Text(text = "شعار النادي:", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f), fontSize = 11.sp)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            TeamLogo.values().forEach { logo ->
                                val active = teamBLogo == logo
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (active) MaterialTheme.colorScheme.primary 
                                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                                        )
                                        .clickable { LiveStreamManager.teamBLogo.value = logo }
                                        .padding(8.dp)
                                ) {
                                    Text(
                                        text = "${logo.symbol} ${logo.arabicText}",
                                        color = if (active) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Overlay Position configurations
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "📍 تموضع وحجم لوحة Scoreboard على البث",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    // Toggle overlay visibility
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "عرض النتيجة الإضافية على الشاشة المفرزنة:", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                        Switch(
                            checked = overlayVisible,
                            onCheckedChange = { LiveStreamManager.overlayVisible.value = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = MaterialTheme.colorScheme.primary,
                                checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                            )
                        )
                    }

                    // Positioning selection row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "موقع اللوحة:",
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp,
                            modifier = Modifier.width(80.dp)
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OverlayPosition.values().forEach { pos ->
                                val selected = overlayPosition == pos
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(
                                            if (selected) MaterialTheme.colorScheme.primary 
                                            else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                                        )
                                        .clickable { LiveStreamManager.overlayPosition.value = pos }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = pos.arabicText,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    // Scoreboard Scaling Slider
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "حجم ومقياس اللوحة:", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                            Text(text = String.format("%.1fx", overlayScale), color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = overlayScale,
                            onValueChange = { LiveStreamManager.overlayScale.value = it },
                            valueRange = 0.5f..1.5f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                            )
                        )
                    }
                }
            }
        }

        // Adjustable Screen Broadcaster Crop sizes
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "📐 تعديل مساحة وقص شاشة البث (حجم الشاشة)",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = "تستطيع تحديد نسبة الأبعاد وبث جزء محدد من شاشة الهاتف بدقة للتخلص من المناطق الزائدة وإخفاء التنبيهات الخاصة بك.",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                    )

                    // Crop Ratio grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        CropRatio.values().forEach { ratio ->
                            val selected = cropRatio == ratio
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (selected) MaterialTheme.colorScheme.primary 
                                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
                                    )
                                    .clickable {
                                        LiveStreamManager.cropRatio.value = ratio
                                        LiveStreamManager.addLog("أبعاد البث 📐: تغيير الأبعاد المستهدفة إلى ${ratio.arabicText}")
                                    }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = ratio.arabicText,
                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Crop Sizing slider (zoom level)
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "حجم المساحة الملتقطة (التكبير والقص):", color = MaterialTheme.colorScheme.onSurface, fontSize = 12.sp)
                            Text(text = "$cropPercent %", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = cropPercent.toFloat(),
                            onValueChange = { LiveStreamManager.cropPercent.value = it.toInt() },
                            valueRange = 50f..100f,
                            colors = SliderDefaults.colors(
                                thumbColor = MaterialTheme.colorScheme.primary,
                                activeTrackColor = MaterialTheme.colorScheme.primary,
                                inactiveTrackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                            )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlatformsScreen() {
    val context = LocalContext.current

    val fbEnabled by LiveStreamManager.facebookEnabled.collectAsStateWithLifecycle()
    val fbUrl by LiveStreamManager.facebookUrl.collectAsStateWithLifecycle()
    val fbKey by LiveStreamManager.facebookKey.collectAsStateWithLifecycle()

    val ytEnabled by LiveStreamManager.youtubeEnabled.collectAsStateWithLifecycle()
    val ytUrl by LiveStreamManager.youtubeUrl.collectAsStateWithLifecycle()
    val ytKey by LiveStreamManager.youtubeKey.collectAsStateWithLifecycle()

    val ttEnabled by LiveStreamManager.tiktokEnabled.collectAsStateWithLifecycle()
    val ttUrl by LiveStreamManager.tiktokUrl.collectAsStateWithLifecycle()
    val ttKey by LiveStreamManager.tiktokKey.collectAsStateWithLifecycle()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "🌐 إرشادات التوصيل المزدوج المتزامن",
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "لبدء البث، فعل المنصات المطلوبة وأدخل مفاتيح البث (Stream Key) الخاصة بك. سيقوم التطبيق بتجميعها وبث الشاشة إليها في آن واحد بدقة متكاملة ودون تأخير وبحماية فائقة.",
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                        fontSize = 11.5.sp,
                        lineHeight = 17.sp
                    )
                }
            }
        }

        // Facebook Setup Platform Card
        item {
            PlatformInputCard(
                platformName = "فيسبوك لايف (Facebook Live)",
                colorIcon = Color(0xFF1877F2),
                isEnabled = fbEnabled,
                onEnabledChange = { LiveStreamManager.facebookEnabled.value = it },
                serverUrl = fbUrl,
                onServerUrlChange = { LiveStreamManager.facebookUrl.value = it },
                streamKey = fbKey,
                onStreamKeyChange = { LiveStreamManager.facebookKey.value = it },
                guideText = "انتقل إلى Facebook Live Producer من المتصفح وانسخ مفتاح البث المستمر وضعه بالأسفل."
            )
        }

        // YouTube Setup Platform Card
        item {
            PlatformInputCard(
                platformName = "يوتيوب لايف (YouTube Live)",
                colorIcon = Color(0xFFFF0000),
                isEnabled = ytEnabled,
                onEnabledChange = { LiveStreamManager.youtubeEnabled.value = it },
                serverUrl = ytUrl,
                onServerUrlChange = { LiveStreamManager.youtubeUrl.value = it },
                streamKey = ytKey,
                onStreamKeyChange = { LiveStreamManager.youtubeKey.value = it },
                guideText = "افتح استوديو منشئي محتوى يوتيوب -> بث مباشر، وانسخ مفتاح البث الافتراضي وضعه بالأسفل."
            )
        }

        // TikTok Setup Platform Card
        item {
            PlatformInputCard(
                platformName = "تيك توك لايف (TikTok Live)",
                colorIcon = Color(0xFF000000),
                borderColor = Color.White.copy(alpha = 0.2f),
                isEnabled = ttEnabled,
                onEnabledChange = { LiveStreamManager.tiktokEnabled.value = it },
                serverUrl = ttUrl,
                onServerUrlChange = { LiveStreamManager.tiktokUrl.value = it },
                streamKey = ttKey,
                onStreamKeyChange = { LiveStreamManager.tiktokKey.value = it },
                guideText = "يمكن العثور على مفاتيح البث عبر TikTok Creator Center إذا كان حسابك مؤهلاً لخاصية Mobile Gaming Live."
            )
        }
    }
}

@Composable
fun PlatformInputCard(
    platformName: String,
    colorIcon: Color,
    borderColor: Color = Color.Transparent,
    isEnabled: Boolean,
    onEnabledChange: (Boolean) -> Unit,
    serverUrl: String,
    onServerUrlChange: (String) -> Unit,
    streamKey: String,
    onStreamKeyChange: (String) -> Unit,
    guideText: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header configuration
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(colorIcon)
                            .border(1.dp, borderColor, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = platformName,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Switch(
                    checked = isEnabled,
                    onCheckedChange = onEnabledChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = MaterialTheme.colorScheme.primary,
                        checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (isEnabled) {
                Text(
                    text = guideText,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                    fontSize = 11.sp,
                    lineHeight = 15.sp,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // RTMP Server URL Input
                Text(text = "رابط خادم البث (RTMP Server):", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f), fontSize = 11.sp)
                Spacer(modifier = Modifier.height(3.dp))
                OutlinedTextField(
                    value = serverUrl,
                    onValueChange = onServerUrlChange,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Stream Key Input
                Text(text = "مفتاح البث (Stream Key):", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f), fontSize = 11.sp)
                Spacer(modifier = Modifier.height(3.dp))
                OutlinedTextField(
                    value = streamKey,
                    onValueChange = onStreamKeyChange,
                    placeholder = { Text("أدخل مفتاح البث السري هنا...", color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = MaterialTheme.colorScheme.onSurface,
                        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                )
            } else {
                Text(
                    text = "المنصة معطلة حالياً عن التدفق.",
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                    fontSize = 11.sp
                )
            }
        }
    }
}

@Composable
fun PlatformBadge(name: String, active: Boolean) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) 
                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)
            )
            .border(
                1.dp,
                if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.4f) 
                else MaterialTheme.colorScheme.outline.copy(alpha = 0.15f),
                RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(
                        if (active) MaterialTheme.colorScheme.primary 
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)
                    )
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$name: " + (if (active) "نشط" else "غير مجهز"),
                color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun MetricItem(label: String, value: String, textColor: Color) {
    Column {
        Text(text = label, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), fontSize = 10.5.sp)
        Text(
            text = value,
            color = if (textColor == Color.White) MaterialTheme.colorScheme.onSurface else textColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace
        )
    }
}

@Composable
fun TeamBadgeMini(logo: TeamLogo, teamColor: Color, scale: Float) {
    Box(
        modifier = Modifier
            .size((20 * scale).dp)
            .clip(CircleShape)
            .background(teamColor)
            .border(0.5.dp, Color.LightGray, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = logo.symbol,
            fontSize = (11 * scale).sp,
            textAlign = TextAlign.Center
        )
    }
}
