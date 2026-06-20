package com.example

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import android.graphics.Color as AndroidColor

enum class AudioMode(val arabicText: String) {
    INTERNAL_ONLY("صوت النظام الداخلي فقط (كتم المايك)"),
    MUTED("كتم كامل للصوت"),
    MICROPHONE_AND_INTERNAL("المايكروفون + صوت النظام")
}

enum class CropRatio(val arabicText: String, val ratio: Float) {
    FULL_SCREEN("شاشة كاملة (1:1 الأصلي)", 1.0f),
    LANDSCAPE_16_9("أفقي عريض (16:9)", 1.777f),
    PORTRAIT_9_16("عمودي طولي (9:16)", 0.5625f),
    SQUARE_1_1("مربع (1:1)", 1.0f)
}

enum class TeamLogo(val arabicText: String, val symbol: String) {
    SHIELD("درع بطولة", "🛡️"),
    CROWN("تاج ملكي", "👑"),
    EAGLE("نسير كاسر", "🦅"),
    CRESCENT("هلال رياضي", "🌙"),
    STAR("نجمة ذهبية", "⭐"),
    SWORD("سيفين متقاطعين", "⚔️"),
    BALL("كرة قدم كلاسيكية", "⚽")
}

enum class OverlayPosition(val arabicText: String) {
    TOP_LEFT("أعلى اليسار"),
    TOP_RIGHT("أعلى اليمين"),
    TOP_CENTER("وسط الأعلى"),
    BOTTOM_CENTER("وسط الأسفل")
}

object LiveStreamManager {
    // Platform Streaming Details
    val facebookUrl = MutableStateFlow("rtmp://live-api-s.facebook.com:80/rtmp/")
    val facebookKey = MutableStateFlow("")
    val facebookEnabled = MutableStateFlow(true)

    val youtubeUrl = MutableStateFlow("rtmp://a.rtmp.youtube.com/live2")
    val youtubeKey = MutableStateFlow("")
    val youtubeEnabled = MutableStateFlow(false)

    val tiktokUrl = MutableStateFlow("rtmp://live-push.tiktokv.com/stream/")
    val tiktokKey = MutableStateFlow("")
    val tiktokEnabled = MutableStateFlow(false)

    // Audio Settings
    val audioMode = MutableStateFlow(AudioMode.INTERNAL_ONLY)

    // Screen Dimensions/Scaling Customization
    val cropRatio = MutableStateFlow(CropRatio.FULL_SCREEN)
    val cropPercent = MutableStateFlow(100) // 50% to 100% size

    // Sports Scoreboard Overlays
    val teamAName = MutableStateFlow("الأهلي")
    val teamBName = MutableStateFlow("الزمالك")
    val teamAColor = MutableStateFlow(0xFFFF0000) // Red
    val teamBColor = MutableStateFlow(0xFFFFFFFF) // White
    val teamALogo = MutableStateFlow(TeamLogo.EAGLE)
    val teamBLogo = MutableStateFlow(TeamLogo.SHIELD)

    val scoreA = MutableStateFlow(0)
    val scoreB = MutableStateFlow(0)

    // Match Period & Timer State
    val matchPeriod = MutableStateFlow("الشوط الأول")
    val timerMinutes = MutableStateFlow(0)
    val timerSeconds = MutableStateFlow(0)
    val timerIsRunning = MutableStateFlow(false)

    // Layout configuration
    val overlayPosition = MutableStateFlow(OverlayPosition.TOP_CENTER)
    val overlayScale = MutableStateFlow(1.0f)
    val overlayVisible = MutableStateFlow(true)

    // Core Stream Controller
    private val _isStreaming = MutableStateFlow(false)
    val isStreaming = _isStreaming.asStateFlow()

    private val _streamingStatus = MutableStateFlow("جاهز للبث المزدوج")
    val streamingStatus = _streamingStatus.asStateFlow()

    // Metrics for rich UI monitoring
    val bitrateKbps = MutableStateFlow(0)
    val fps = MutableStateFlow(0)
    val packetsSent = MutableStateFlow(0L)
    val activeTimeSeconds = MutableStateFlow(0L)

    private val _logs = MutableStateFlow<List<String>>(
        listOf(
            "تم تشغيل محرك البث بثبات. بانتظار إدخال الروابط وبدء البث...",
            "نظام الصوت مهيأ على: كتم الصوت الخارجي (داخلي فقط)."
        )
    )
    val logs = _logs.asStateFlow()

    fun addLog(message: String) {
        val current = _logs.value.toMutableList()
        if (current.size > 80) current.removeAt(0)
        current.add(message)
        _logs.value = current
    }

    fun clearLogs() {
        _logs.value = listOf("تم مسح السجلات.")
    }

    fun startStreaming() {
        if (_isStreaming.value) return
        _isStreaming.value = true
        _streamingStatus.value = "جاري الاتصال بالسيرفرات المحددة..."
        addLog("تم إطلاق طلب البث المتعدد المشترك...")
    }

    fun stopStreaming() {
        if (!_isStreaming.value) return
        _isStreaming.value = false
        _streamingStatus.value = "جاهز للبث المزدوج"
        timerIsRunning.value = false
        bitrateKbps.value = 0
        fps.value = 0
        addLog("تم إيقاف عملية البث وتصفير الروابط النشطة.")
    }

    fun resetMatch() {
        scoreA.value = 0
        scoreB.value = 0
        timerMinutes.value = 0
        timerSeconds.value = 0
        timerIsRunning.value = false
        addLog("تم تصفير نتيجة اللقاء والعداد الزمني بنجاح.")
    }
}
