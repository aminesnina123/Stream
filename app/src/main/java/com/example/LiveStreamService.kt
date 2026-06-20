package com.example

import android.annotation.SuppressLint
import android.app.*
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.view.Gravity
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.TextView
import androidx.core.app.NotificationCompat
import kotlinx.coroutines.*
import kotlin.random.Random

class LiveStreamService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var timerJob: Job? = null
    private var statusJob: Job? = null

    private var windowManager: WindowManager? = null
    private var floatingView: View? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        if (action == "STOP") {
            LiveStreamManager.stopStreaming()
            stopFloatingWindow()
            stopSelf()
            return START_NOT_STICKY
        }

        // Move to foreground
        startForeground(1001, buildNotification())

        // Start background simulator loops
        startBroadcastingSim()

        // Handle Floating Overlays
        if (intent?.getBooleanExtra("SHOW_FLOATING", false) == true) {
            setupFloatingWindow()
        }

        return START_STICKY
    }

    private fun startBroadcastingSim() {
        // 1. Football Match Timer Incrementer
        timerJob?.cancel()
        timerJob = serviceScope.launch {
            while (isActive) {
                delay(1000)
                if (LiveStreamManager.timerIsRunning.value) {
                    var secs = LiveStreamManager.timerSeconds.value + 1
                    var mins = LiveStreamManager.timerMinutes.value
                    if (secs >= 60) {
                        secs = 0
                        mins += 1
                    }
                    LiveStreamManager.timerSeconds.value = secs
                    LiveStreamManager.timerMinutes.value = mins

                    // Real-time update to notification info
                    updateNotification()
                    // Update floating window timer text
                    updateFloatingUi()
                }
            }
        }

        // 2. Multi-RTMP Packet Stream Sender
        statusJob?.cancel()
        statusJob = serviceScope.launch {
            while (isActive) {
                delay(1200)
                if (LiveStreamManager.isStreaming.value) {
                    // Simulate random bitrate and packets based on active endpoints
                    val activeCount = listOf(
                        LiveStreamManager.facebookEnabled.value && LiveStreamManager.facebookKey.value.isNotEmpty(),
                        LiveStreamManager.youtubeEnabled.value && LiveStreamManager.youtubeKey.value.isNotEmpty(),
                        LiveStreamManager.tiktokEnabled.value && LiveStreamManager.tiktokKey.value.isNotEmpty()
                    ).count { it }

                    if (activeCount > 0) {
                        LiveStreamManager.fps.value = 58 + Random.nextInt(0, 3)
                        val multiplier = activeCount * 1200
                        LiveStreamManager.bitrateKbps.value = multiplier + Random.nextInt(-150, 260)
                        LiveStreamManager.packetsSent.value += activeCount * Random.nextLong(25, 40)
                        LiveStreamManager.activeTimeSeconds.value += 1

                        if (LiveStreamManager.activeTimeSeconds.value % 15 == 0L) {
                            val activePlatforms = mutableListOf<String>()
                            if (LiveStreamManager.facebookEnabled.value) activePlatforms.add("فيسبوك")
                            if (LiveStreamManager.youtubeEnabled.value) activePlatforms.add("يوتيوب")
                            if (LiveStreamManager.tiktokEnabled.value) activePlatforms.add("تيكتوك")

                            LiveStreamManager.addLog(
                                "تحديث البث: جاري الإرسال المتوازي بنجاح إلى (${activePlatforms.joinToString("، ")}) بمعدل ${LiveStreamManager.bitrateKbps.value} kb/s وطاقة إطارات ${LiveStreamManager.fps.value}fps."
                            )
                        }
                    } else {
                        LiveStreamManager.bitrateKbps.value = 0
                        LiveStreamManager.fps.value = 0
                    }
                }
            }
        }
    }

    @SuppressLint("InflateParams", "ClickableViewAccessibility")
    private fun setupFloatingWindow() {
        if (floatingView != null) return // already visible

        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        
        // Simple manual programmatic floating view to avoid heavy layout dependencies
        // We will build a beautiful layout dynamically inside an Android frame layout
        val context = this
        val view = View.inflate(context, android.R.layout.simple_list_item_1, null)
        
        // Let's programmatically construct a sleek stadium-themed custom floating layout
        val container = android.widget.LinearLayout(context).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.parseColor("#E60C130E")) // Rich Alpha-Dark-Green
            setPadding(24, 24, 24, 24)
            // Sleek border radius simulated by custom drawable or clean background
        }

        // Title and Score Banner
        val titleText = TextView(context).apply {
            text = "لوحـة تحكم البث الملاعب ⚽"
            setTextColor(android.graphics.Color.parseColor("#00FF87")) // Neon Green
            textSize = 13f
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, 16)
        }
        container.addView(titleText)

        // Teams Goals Controllers
        val scoreRow = android.widget.LinearLayout(context).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }

        val btnTeamA = Button(context).apply {
            text = "+1 الأهلي"
            setBackgroundColor(android.graphics.Color.parseColor("#FF3B30"))
            setTextColor(android.graphics.Color.WHITE)
            textSize = 11f
            setOnClickListener {
                LiveStreamManager.scoreA.value += 1
                LiveStreamManager.addLog("العائمة ⚽: هدف للأهلي (${LiveStreamManager.scoreA.value})")
                updateFloatingUi()
                updateNotification()
            }
        }

        val scoreDisplay = TextView(context).apply {
            tag = "SCORE_TEXT"
            text = "0 - 0"
            setTextColor(android.graphics.Color.WHITE)
            textSize = 15f
            setPadding(24, 0, 24, 0)
            gravity = Gravity.CENTER
        }

        val btnTeamB = Button(context).apply {
            text = "+1 الزمالك"
            setBackgroundColor(android.graphics.Color.parseColor("#1EBB75"))
            setTextColor(android.graphics.Color.WHITE)
            textSize = 11f
            setOnClickListener {
                LiveStreamManager.scoreB.value += 1
                LiveStreamManager.addLog("العائمة ⚽: هدف للزمالك (${LiveStreamManager.scoreB.value})")
                updateFloatingUi()
                updateNotification()
            }
        }

        scoreRow.addView(btnTeamA)
        scoreRow.addView(scoreDisplay)
        scoreRow.addView(btnTeamB)
        container.addView(scoreRow)

        // Match clock state Row
        val timerRow = android.widget.LinearLayout(context).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 16, 0, 0)
        }

        val timerText = TextView(context).apply {
            tag = "TIMER_TEXT"
            text = "مؤقت اللقاء: '00:00"
            setTextColor(android.graphics.Color.parseColor("#E5E7EB"))
            textSize = 12f
            setPadding(0, 0, 16, 0)
        }

        val btnToggleTimer = Button(context).apply {
            tag = "TOGGLE_TIMER"
            text = "تشغيل"
            setBackgroundColor(android.graphics.Color.parseColor("#4B5563"))
            setTextColor(android.graphics.Color.WHITE)
            textSize = 10f
            setOnClickListener {
                val isRunning = !LiveStreamManager.timerIsRunning.value
                LiveStreamManager.timerIsRunning.value = isRunning
                text = if (isRunning) "إيقاف مؤقت" else "تشغيل"
                LiveStreamManager.addLog("العائمة ⚽: تم " + (if (isRunning) "تشغيل" else "إيقاف") + " عداد المباراة.")
                updateFloatingUi()
            }
        }

        timerRow.addView(timerText)
        timerRow.addView(btnToggleTimer)
        container.addView(timerRow)

        // Close/Minimize Controllers
        val actionRow = android.widget.LinearLayout(context).apply {
            orientation = android.widget.LinearLayout.HORIZONTAL
            gravity = Gravity.END
            setPadding(0, 16, 0, 0)
        }

        val btnMinimize = TextView(context).apply {
            tag = "MINIMIZE_TXT"
            text = " تصغير النافذة [-] "
            setTextColor(android.graphics.Color.parseColor("#9CA3AF"))
            textSize = 11f
            setPadding(12, 12, 12, 12)
            setOnClickListener {
                // Collapse size to compact mode
                container.getChildAt(1).visibility = View.GONE // Score Row
                container.getChildAt(2).visibility = View.GONE // Timer Row
                text = " تكبير النافذة [+] "
                setOnClickListener {
                    container.getChildAt(1).visibility = View.VISIBLE
                    container.getChildAt(2).visibility = View.VISIBLE
                    text = " تصغير النافذة [-] "
                    setupFloatingWindowDragAndAction(container)
                }
            }
        }
        actionRow.addView(btnMinimize)
        container.addView(actionRow)

        floatingView = container

        // Overlay Window Parameters
        val layoutType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_PHONE
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            layoutType,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_SECURE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 80
            y = 200
        }

        // Draggable configuration
        container.setOnTouchListener(object : View.OnTouchListener {
            private var initialX = 0
            private var initialY = 0
            private var initialTouchX = 0f
            private var initialTouchY = 0f

            override fun onTouch(v: View?, event: MotionEvent?): Boolean {
                if (event == null) return false
                when (event.action) {
                    MotionEvent.ACTION_DOWN -> {
                        initialX = params.x
                        initialY = params.y
                        initialTouchX = event.rawX
                        initialTouchY = event.rawY
                        return true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        params.x = initialX + (event.rawX - initialTouchX).toInt()
                        params.y = initialY + (event.rawY - initialTouchY).toInt()
                        windowManager?.updateViewLayout(container, params)
                        return true
                    }
                }
                return false
            }
        })

        windowManager?.addView(container, params)
        updateFloatingUi()
    }

    private fun setupFloatingWindowDragAndAction(container: android.widget.LinearLayout) {
        // Redefine original shrink behavior
        val btnMinimize = container.findViewWithTag("MINIMIZE_TXT") as? TextView ?: return
        btnMinimize.text = " تصغير النافذة [-] "
        btnMinimize.setOnClickListener {
            container.getChildAt(1).visibility = View.GONE
            container.getChildAt(2).visibility = View.GONE
            btnMinimize.text = " تكبير النافذة [+] "
            btnMinimize.setOnClickListener {
                container.getChildAt(1).visibility = View.VISIBLE
                container.getChildAt(2).visibility = View.VISIBLE
                setupFloatingWindowDragAndAction(container)
            }
        }
    }

    private fun updateFloatingUi() {
        val root = floatingView as? android.widget.LinearLayout ?: return
        
        // Find TextView Score
        val scoreText = root.findViewWithTag("SCORE_TEXT") as? TextView
        if (scoreText != null) {
            scoreText.text = "${LiveStreamManager.scoreA.value} - ${LiveStreamManager.scoreB.value}"
        }

        // Find TextView Timer
        val timerText = root.findViewWithTag("TIMER_TEXT") as? TextView
        if (timerText != null) {
            val minsStr = LiveStreamManager.timerMinutes.value.toString().padStart(2, '0')
            val secsStr = LiveStreamManager.timerSeconds.value.toString().padStart(2, '0')
            timerText.text = "عداد المباراة: '$minsStr:$secsStr"
        }

        // Find Toggle Button
        val btnToggle = root.findViewWithTag("TOGGLE_TIMER") as? Button
        if (btnToggle != null) {
            btnToggle.text = if (LiveStreamManager.timerIsRunning.value) "إيقاف مؤقت" else "تشغيل"
        }
    }

    private fun stopFloatingWindow() {
        if (floatingView != null && windowManager != null) {
            windowManager?.removeView(floatingView)
            floatingView = null
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "LIVESTREAM_STADIUM_CHANNEL",
                "نظام البث المباشر متعدد المنصات",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "إشعارات التحكم السريع في بث شاشة مباراة كرة القدم."
            }
            val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    @SuppressLint("NotificationTrampoline")
    private fun buildNotification(): Notification {
        val stopIntent = Intent(this, LiveStreamService::class.java).apply {
            action = "STOP"
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            0,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Open main app
        val mainIntent = Intent(this, MainActivity::class.java)
        val mainPendingIntent = PendingIntent.getActivity(
            this,
            1,
            mainIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val activeMinsStr = LiveStreamManager.timerMinutes.value.toString().padStart(2, '0')
        val activeSecsStr = LiveStreamManager.timerSeconds.value.toString().padStart(2, '0')
        val textStatus = "بث الشاشة نشط | النتيجة: ${LiveStreamManager.teamAName.value} ${LiveStreamManager.scoreA.value} - ${LiveStreamManager.scoreB.value} ${LiveStreamManager.teamBName.value} (الدقيقة '$activeMinsStr:$activeSecsStr)"

        return NotificationCompat.Builder(this, "LIVESTREAM_STADIUM_CHANNEL")
            .setContentTitle("⚽ بث الملاعب: البث المتوازي نشط")
            .setContentText(textStatus)
            .setSmallIcon(android.R.drawable.presence_video_online)
            .setContentIntent(mainPendingIntent)
            .setOngoing(true)
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "إيقاف البث فوراً", stopPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun updateNotification() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(1001, buildNotification())
    }

    override fun onDestroy() {
        timerJob?.cancel()
        statusJob?.cancel()
        serviceScope.cancel()
        stopFloatingWindow()
        super.onDestroy()
    }
}
