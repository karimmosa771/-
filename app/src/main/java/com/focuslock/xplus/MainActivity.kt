package com.focuslock.xplus

import android.Manifest
import android.accessibilityservice.AccessibilityService
import android.annotation.SuppressLint
import android.view.accessibility.AccessibilityEvent
import android.app.Activity
import android.app.AppOpsManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.PixelFormat
import android.graphics.Typeface
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.TrafficStats
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.os.Process
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.WindowInsets
import android.view.WindowManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button as WidgetButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserFactory
import java.io.File
import java.io.StringReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

data class Pal(val bg: Color, val card: Color, val inp: Color, val brd: Color, val grn: Color, val cyn: Color, val amb: Color, val red: Color, val pur: Color, val txt: Color, val dim: Color)
val DarkPal = Pal(Color(0xFF0B1120), Color(0xFF131C31), Color(0xFF1B2742), Color(0xFF2A3A5C), Color(0xFF10B981), Color(0xFF38BDF8), Color(0xFFF59E0B), Color(0xFFF43F5E), Color(0xFFA855F7), Color(0xFFF1F5F9), Color(0xFF94A3B8))
val LightPal = Pal(Color(0xFFEEF2F7), Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFFCBD5E1), Color(0xFF059669), Color(0xFF0284C7), Color(0xFFD97706), Color(0xFFDC2626), Color(0xFF7C3AED), Color(0xFF0F172A), Color(0xFF475569))

data class AlarmItem(val id: String, val label: String, val hour24: Int, val minute: Int, val mode: String, val daysMask: Int, val enabled: Boolean, val lastFired: String = "", val snoozeUntil: Long = 0L)
data class SubjectItem(val name: String, val url: String)
data class AppInfoItem(val pkg: String, val label: String)

val WEEKDAYS = listOf("السبت", "الأحد", "الاثنين", "الثلاثاء", "الأربعاء", "الخميس", "الجمعة")
val BROWSER_CHOICES = listOf("المتصفح الداخلي المقفل" to "", "Google Chrome" to "com.android.chrome", "Microsoft Edge" to "com.microsoft.emmx", "Samsung Internet" to "com.sec.android.app.sbrowser", "Firefox" to "org.mozilla.firefox")
val AI_MAP = linkedMapOf(
    "ChatGPT" to ("https://chatgpt.com" to listOf("chatgpt.com", "openai.com", "oaistatic.com", "oaiusercontent.com")),
    "Gemini" to ("https://gemini.google.com" to listOf("gemini.google.com", "accounts.google.com", "gstatic.com", "googleapis.com")),
    "Claude" to ("https://claude.ai" to listOf("claude.ai", "anthropic.com", "accounts.google.com", "gstatic.com")),
    "Copilot" to ("https://copilot.microsoft.com" to listOf("copilot.microsoft.com", "login.live.com", "login.microsoftonline.com")),
    "DeepSeek" to ("https://chat.deepseek.com" to listOf("deepseek.com")),
    "رابط مخصص" to ("" to emptyList())
)
val VIDEO_HOSTS = listOf("vimeo.com", "vimeocdn.com", "mediadelivery.net", "b-cdn.net", "bunnycdn.com", "bunny.net", "vdocipher.com", "jwplayer.com", "jwpcdn.com", "wistia.com", "cloudflarestream.com", "kinescope.io", "dailymotion.com", "cloudfront.net", "fastly.net", "drive.google.com", "docs.google.com", "accounts.google.com", "challenges.cloudflare.com", "hcaptcha.com", "recaptcha.net")

val SURAHS = listOf("الفاتحة","البقرة","آل عمران","النساء","المائدة","الأنعام","الأعراف","الأنفال","التوبة","يونس","هود","يوسف","الرعد","إبراهيم","الحجر","النحل","الإسراء","الكهف","مريم","طه","الأنبياء","الحج","المؤمنون","النور","الفرقان","الشعراء","النمل","القصص","العنكبوت","الروم","لقمان","السجدة","الأحزاب","سبأ","فاطر","يس","الصافات","ص","الزمر","غافر","فصلت","الشورى","الزخرف","الدخان","الجاثية","الأحقاف","محمد","الفتح","الحجرات","ق","الذاريات","الطور","النجم","القمر","الرحمن","الواقعة","الحديد","المجادلة","الحشر","الممتحنة","الصف","الجمعة","المنافقون","التغابن","الطلاق","التحريم","الملك","القلم","الحاقة","المعارج","نوح","الجن","المزمل","المدثر","القيامة","الإنسان","المرسلات","النبأ","النازعات","عبس","التكوير","الانفطار","المطففين","الانشقاق","البروج","الطارق","الأعلى","الغاشية","الفجر","البلد","الشمس","الليل","الضحى","الشرح","التين","العلق","القدر","البينة","الزلزلة","العاديات","القارعة","التكاثر","العصر","الهمزة","الفيل","قريش","الماعون","الكوثر","الكافرون","النصر","المسد","الإخلاص","الفلق","الناس")
val JUZ_PAGES = listOf(1,22,42,62,82,102,121,142,162,182,201,222,242,262,282,302,322,342,362,382,402,422,442,462,482,502,522,542,562,582)
val TASBEEH_TYPES = listOf("سُبْحَانَ اللَّهِ" to 33, "الْحَمْدُ لِلَّهِ" to 33, "اللَّهُ أَكْبَرُ" to 34, "لَا إِلَهَ إِلَّا اللَّهُ" to 100, "أَسْتَغْفِرُ اللَّهَ" to 100, "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ" to 100, "سُبْحَانَ اللَّهِ الْعَظِيمِ" to 100, "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ" to 100, "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ" to 100)
val AZKAR_SABAH = listOf("آية الكرسي (اللَّهُ لَا إِلَهَ إِلَّا هُوَ...)" to 1, "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ" to 1, "سيد الاستغفار" to 1, "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ" to 100, "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ" to 100, "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ" to 3, "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ" to 7, "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ" to 10)
val AZKAR_MASA = listOf("آية الكرسي (اللَّهُ لَا إِلَهَ إِلَّا هُوَ...)" to 1, "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ" to 1, "سيد الاستغفار" to 1, "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ" to 100, "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ" to 100, "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ" to 3, "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ" to 7, "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ" to 10)
val AZKAR_AFTER = listOf("أَسْتَغْفِرُ اللَّهَ" to 3, "اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ" to 1, "سُبْحَانَ اللَّهِ" to 33, "الْحَمْدُ لِلَّهِ" to 33, "اللَّهُ أَكْبَرُ" to 33, "تمام المائة: لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ..." to 1, "آية الكرسي" to 1, "المعوذات (الإخلاص + الفلق + الناس)" to 3, "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ" to 1)
val SUNNAH_LIST = listOf("سنة الفجر القبلية (2)", "سنة الظهر القبلية (4)", "سنة الظهر البعدية (2)", "سنة العصر القبلية (4)", "سنة المغرب البعدية (2)", "سنة العشاء البعدية (2)", "صلاة الضحى (2-8)", "صلاة الوتر", "قيام الليل")
val HADITHS = listOf("قال ﷺ: «إنما الأعمال بالنيات، وإنما لكل امرئ ما نوى»", "قال ﷺ: «من سلك طريقاً يلتمس فيه علماً سهّل الله له به طريقاً إلى الجنة»", "قال ﷺ: «إن الله يحب إذا عمل أحدكم عملاً أن يتقنه»", "قال ﷺ: «كلمتان خفيفتان على اللسان ثقيلتان في الميزان: سبحان الله وبحمده سبحان الله العظيم»", "قال ﷺ: «ركعتا الفجر خير من الدنيا وما فيها»", "قال ﷺ: «أقرب ما يكون العبد من ربه وهو ساجد»", "قال ﷺ: «خيركم من تعلم القرآن وعلمه»")
val FARD_MAP = listOf("Fajr" to "الفجر", "Dhuhr" to "الظهر", "Asr" to "العصر", "Maghrib" to "المغرب", "Isha" to "العشاء")

private val MEM_MUSHAF = LinkedHashMap<Int, Bitmap>(16, 0.75f, true)
private var ACTIVE_RING: Ringtone? = null

// =====================  حالة الخلفية المشتركة بين الخدمة والواجهة  =====================
object FocusBus {
    val tickFlow = MutableStateFlow(0L)
    val ringingAlarmFlow = MutableStateFlow<AlarmItem?>(null)
    val indTimerDoneFlow = MutableStateFlow(false)
    val warnQuotaFlow = MutableStateFlow(false)
    val pcStatusFlow = MutableStateFlow<JSONObject?>(null)
    val syncStatusText = MutableStateFlow("وضع مستقل (بدون كمبيوتر)")
    val syncConnected = MutableStateFlow(false)
    @Volatile var closeWebTrigger = false
}

// =====================  الخدمة الخلفية المستمرة (لا يتوقف عند الخروج)  =====================
fun hasAccessibilityOn(ctx: Context): Boolean {
    val en = Settings.Secure.getString(ctx.contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES) ?: return false
    return en.split(':').any { it.contains(ctx.packageName) && it.contains("FocusAccess") }
}
fun hostFromBar(raw: String): String? {
    val t = raw.trim().lowercase()
    if (t.isEmpty() || t.contains(' ')) return null
    val host = t.removePrefix("https://").removePrefix("http://").substringBefore('/').substringBefore('?').substringBefore('#').substringBefore(':').removePrefix("www.")
    return if (host.contains('.')) host else null
}
fun isHostAllowed(host: String, allowed: List<String>, blocked: List<String>, hasPlaylist: Boolean): Boolean {
    if (blocked.any { b -> b.isNotBlank() && (host == b || host.endsWith(".$b")) }) return false
    if (host.endsWith("youtube.com") || host == "youtu.be" || host.endsWith("youtube-nocookie.com")) return hasPlaylist
    return allowed.any { d -> d.isNotBlank() && (host == d || host.endsWith(".$d")) }
}

class FocusAccess : AccessibilityService() {
    private var lastBlockAt = 0L
    private val urlIds = mapOf(
        "com.android.chrome" to "com.android.chrome:id/url_bar",
        "com.microsoft.emmx" to "com.microsoft.emmx:id/url_bar"
    )
    override fun onServiceConnected() { super.onServiceConnected(); getSharedPreferences("fl_xplus", Context.MODE_PRIVATE).edit().putBoolean("acc_on", true).apply() }
    override fun onUnbind(intent: Intent?): Boolean { getSharedPreferences("fl_xplus", Context.MODE_PRIVATE).edit().putBoolean("acc_on", false).apply(); return super.onUnbind(intent) }
    override fun onInterrupt() {}
    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        val pkg = e?.packageName?.toString() ?: return
        val id = urlIds[pkg] ?: return
        val p = getSharedPreferences("fl_xplus", Context.MODE_PRIVATE)
        if (!p.getBoolean("locked", false) || p.getBoolean("is_break", false) || !p.getBoolean("strict_blk", true)) return
        val node = (try { rootInActiveWindow?.findAccessibilityNodeInfosByViewId(id)?.firstOrNull() } catch (_: Exception) { null }) ?: return
        val raw = node.text?.toString() ?: return
        val host = hostFromBar(raw) ?: return
        val allowed = parseStringSet(p.getString("allowed_hosts", "[]") ?: "[]").toList()
        val blocked = parseStringSet(p.getString("blocked_hosts", "[]") ?: "[]").toList()
        if (isHostAllowed(host, allowed, blocked, p.getBoolean("has_playlist", false))) return
        val now = System.currentTimeMillis()
        if (now - lastBlockAt < 1500L) return
        lastBlockAt = now
        android.os.Handler(android.os.Looper.getMainLooper()).post { Toast.makeText(applicationContext, "🚫 الموقع ($host) محظور أثناء المذاكرة!", Toast.LENGTH_SHORT).show() }
        performGlobalAction(GLOBAL_ACTION_HOME)
    }
}

class FocusService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var wm: WindowManager? = null
    private var overlayView: View? = null
    private var overlayInfoTv: TextView? = null
    private var lastFgPkg: String? = null
    private var lastBlockedAt = 0L
    private var lastWarnMsg = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        wm = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        startFg("جاهز — مراقبة الحصة والمنبه")
        startLoop()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY
    }

    private fun startFg(text: String) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= 26) {
            val ch = NotificationChannel("fl_bg", "FocusLock XPLUS", NotificationManager.IMPORTANCE_LOW)
            nm.createNotificationChannel(ch)
        }
        val pi = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
        }, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notif = NotificationCompat.Builder(this, "fl_bg")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle("FocusLock XPLUS")
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pi)
            .build()
        ServiceCompat.startForeground(this, 1001, notif, if (Build.VERSION.SDK_INT >= 34) ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE else 0)
    }

    private fun updateNotif(text: String) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val pi = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT
        }, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)
        val notif = NotificationCompat.Builder(this, "fl_bg")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle("FocusLock XPLUS")
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setContentIntent(pi)
            .build()
        nm.notify(1001, notif)
    }

    private fun safeSystemPkgs(): Set<String> {
        val s = mutableSetOf(packageName, "com.android.systemui", "com.android.phone", "com.android.server.telecom",
            "com.android.incallui", "com.android.dialer", "com.google.android.dialer", "com.samsung.android.dialer",
            "com.samsung.android.incallui", "com.android.permissioncontroller", "com.google.android.permissioncontroller",
            "com.google.android.packageinstaller", "com.android.packageinstaller", "com.google.android.inputmethod.latin")
        val home = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        packageManager.resolveActivity(home, PackageManager.MATCH_DEFAULT_ONLY)?.activityInfo?.packageName?.let { s.add(it) }
        return s
    }

    private fun currentForegroundPkg(now: Long): String? {
        if (!hasUsagePermission(this)) return null
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager ?: return null
        val evs = usm.queryEvents(now - 5000L, now)
        val ev = UsageEvents.Event()
        while (evs != null && evs.hasNextEvent()) {
            evs.getNextEvent(ev)
            if (ev.eventType == 1) lastFgPkg = ev.packageName
        }
        return lastFgPkg
    }

    private fun showBlockOverlay(blockedPkg: String, remText: String) {
        scope.launch(Dispatchers.Main) {
            try {
                if (overlayView != null) {
                    overlayInfoTv?.text = "🚫 التطبيق ($blockedPkg) مقفول أثناء المذاكرة!\n⏳ باقي: $remText"
                    return@launch
                }
                if (!hasOverlayPermission(this@FocusService)) return@launch
                val layout = LinearLayout(this@FocusService).apply {
                    orientation = LinearLayout.VERTICAL
                    gravity = Gravity.CENTER
                    setBackgroundColor(android.graphics.Color.parseColor("#F50B1120"))
                    setPadding(64, 64, 64, 64)
                }
                val title = TextView(this@FocusService).apply {
                    text = "🔒 وضع المذاكرة مقفول!"
                    setTextColor(android.graphics.Color.parseColor("#10B981"))
                    textSize = 24f; typeface = Typeface.DEFAULT_BOLD; gravity = Gravity.CENTER
                }
                val info = TextView(this@FocusService).apply {
                    text = "🚫 التطبيق ($blockedPkg) مقفول أثناء المذاكرة!\n⏳ باقي: $remText"
                    setTextColor(android.graphics.Color.parseColor("#F1F5F9"))
                    textSize = 16f; gravity = Gravity.CENTER
                    setPadding(0, 32, 0, 48)
                }
                overlayInfoTv = info
                val btn = WidgetButton(this@FocusService).apply {
                    text = "📚 العودة للمذاكرة الآن"
                    setBackgroundColor(android.graphics.Color.parseColor("#10B981"))
                    setTextColor(android.graphics.Color.WHITE)
                    textSize = 17f; setPadding(48, 28, 48, 28)
                    setOnClickListener {
                        removeOverlay()
                        startActivity(Intent(this@FocusService, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP
                        })
                    }
                }
                layout.addView(title); layout.addView(info); layout.addView(btn)
                val type = if (Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY else @Suppress("DEPRECATION") WindowManager.LayoutParams.TYPE_PHONE
                val lp = WindowManager.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT, type,
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN, PixelFormat.TRANSLUCENT)
                overlayView = layout
                wm?.addView(layout, lp)
            } catch (_: Exception) {}
        }
    }

    private fun removeOverlay() {
        scope.launch(Dispatchers.Main) {
            try { overlayView?.let { wm?.removeView(it) } } catch (_: Exception) {}
            overlayView = null; overlayInfoTv = null
        }
    }

    private fun startLoop() {
        val prefs = getSharedPreferences("fl_xplus", Context.MODE_PRIVATE)
        scope.launch {
            var lRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
            var lTx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
            var subTicks = 0
            while (true) {
                delay(700)
                val now = System.currentTimeMillis()
                val rx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
                val tx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
                val dr = if (rx >= lRx) rx - lRx else rx
                val dt = if (tx >= lTx) tx - lTx else tx
                lRx = rx; lTx = tx

                // 1) حصة النت في الخلفية
                val mon = SimpleDateFormat("yyyy-MM", Locale.US).format(Date(now))
                var phoneUsed = prefs.getLong("p_used", 0L)
                if (prefs.getString("p_month", "") != mon) {
                    phoneUsed = 0L; lastWarnMsg = false; prefs.edit().putString("p_month", mon).apply()
                }
                val dir = prefs.getString("p_dir", "both") ?: "both"
                phoneUsed += when (dir) { "down" -> dr; "up" -> dt; else -> dr + dt }
                prefs.edit().putLong("p_used", phoneUsed).apply()
                val lim = (prefs.getString("p_share", "5.0")?.toDoubleOrNull()?.coerceAtLeast(0.1) ?: 5.0)
                val pct = (phoneUsed / 1073741824.0) / lim * 100.0
                val wPct = prefs.getString("p_warn", "80")?.toDoubleOrNull() ?: 80.0
                if (pct >= wPct && !lastWarnMsg) { lastWarnMsg = true; FocusBus.warnQuotaFlow.value = true }
                else if (pct < wPct) { lastWarnMsg = false }

                // 2) مؤقت المذاكرة والقفل بالخلفية (باستخدام phase_end_ms عشان ميرجعش للصفر!)
                val locked = prefs.getBoolean("locked", false)
                val running = prefs.getBoolean("timer_running", false)
                var isBreak = prefs.getBoolean("is_break", false)
                var curCycle = prefs.getInt("cur_cycle", 1)
                val totCycles = (prefs.getString("cyc", "4")?.toIntOrNull() ?: 4).coerceAtLeast(1)
                var phaseEnd = prefs.getLong("phase_end_ms", 0L)
                var remSec = if (running && phaseEnd > 0L) ((phaseEnd - now + 999L) / 1000L).toInt().coerceAtLeast(0) else prefs.getInt("paused_rem", 3000)

                val brkCapMb = prefs.getString("brk_mb", "0")?.toIntOrNull() ?: 0
                if (locked && running && isBreak && brkCapMb > 0) {
                    val bStart = prefs.getLong("brk_start_bytes", rx + tx)
                    val usedMb = ((rx + tx) - bStart).coerceAtLeast(0L) / 1048576f
                    if (usedMb >= brkCapMb) remSec = 0
                }

                if (locked && running && phaseEnd > 0L && remSec <= 0) {
                    withContext(Dispatchers.Main) { playBeep() }
                    FocusBus.closeWebTrigger = true
                    if (!isBreak) {
                        val td = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))
                        val logs = try { JSONObject(prefs.getString("logs", "{}") ?: "{}") } catch (_: Exception) { JSONObject() }
                        logs.put(td, logs.optInt(td, 0) + 1)
                        if (curCycle >= totCycles) {
                            prefs.edit().putBoolean("locked", false).putBoolean("timer_running", false).putBoolean("is_break", false).putString("logs", logs.toString()).apply()
                            removeOverlay()
                        } else {
                            val ev = (prefs.getString("lb_ev", "2")?.toIntOrNull() ?: 2).coerceAtLeast(1)
                            val lg = (curCycle % ev == 0)
                            val min = (prefs.getString(if (lg) "lb_min" else "b_min", if (lg) "30" else "10")?.toIntOrNull() ?: 10).coerceAtLeast(1)
                            isBreak = true; phaseEnd = now + min * 60_000L; remSec = min * 60
                            prefs.edit().putBoolean("is_break", true).putBoolean("is_long_brk", lg).putLong("phase_end_ms", phaseEnd).putLong("brk_start_bytes", rx + tx).putString("logs", logs.toString()).apply()
                            removeOverlay()
                        }
                    } else {
                        curCycle++
                        val sMin = (prefs.getString("s_min", "50")?.toIntOrNull() ?: 50).coerceAtLeast(1)
                        isBreak = false; phaseEnd = now + sMin * 60_000L; remSec = sMin * 60
                        prefs.edit().putInt("cur_cycle", curCycle).putBoolean("is_break", false).putBoolean("is_long_brk", false).putLong("phase_end_ms", phaseEnd).apply()
                    }
                }

                // 3) المؤقت السريع المستقل
                val indRun = prefs.getBoolean("ind_run", false)
                val indEnd = prefs.getLong("ind_end_ms", 0L)
                if (indRun && indEnd > 0L && now >= indEnd) {
                    prefs.edit().putBoolean("ind_run", false).putInt("ind_rem", 0).apply()
                    withContext(Dispatchers.Main) { startAlarmSound(this@FocusService) }
                    FocusBus.indTimerDoneFlow.value = true
                }

                // 4) فحص المنبهات في الخلفية
                if (FocusBus.ringingAlarmFlow.value == null) {
                    val cal = Calendar.getInstance(); val hh = cal.get(Calendar.HOUR_OF_DAY); val mm = cal.get(Calendar.MINUTE)
                    val nowMin = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(cal.time)
                    val ti = todayWeekdayIdx()
                    val alList = parseAlarms(prefs.getString("alarms", "[]") ?: "[]")
                    val hit = alList.firstOrNull { a -> a.enabled && ((a.snoozeUntil > 0L && now >= a.snoozeUntil) || (a.hour24 == hh && a.minute == mm && a.lastFired != nowMin && (a.mode != "Days" || ((a.daysMask and (1 shl ti)) != 0)))) }
                    if (hit != null) {
                        val upd = alList.map { if (it.id == hit.id) it.copy(lastFired = nowMin, snoozeUntil = 0L) else it }
                        prefs.edit().putString("alarms", dumpAlarms(upd)).apply()
                        withContext(Dispatchers.Main) { startAlarmSound(this@FocusService) }
                        FocusBus.ringingAlarmFlow.value = hit
                        try { startActivity(Intent(this@FocusService, MainActivity::class.java).apply { flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT }) } catch (_: Exception) {}
                    }
                }

                // 5) قفل التطبيقات أثناء المذاكرة (App Blocker)
                val appBlockOn = prefs.getBoolean("app_block_on", true)
                if (locked && !isBreak && appBlockOn) {
                    val fg = currentForegroundPkg(now)
                    if (fg != null) {
                        val safe = safeSystemPkgs().toMutableSet()
                        if (prefs.getBoolean("acc_on", false)) safe.addAll(listOf("com.android.chrome", "com.microsoft.emmx"))
                        if (System.currentTimeMillis() < prefs.getLong("ext_ok_until", 0L)) prefs.getString("ext_ok_pkg", "")?.takeIf { it.isNotEmpty() }?.let { safe.add(it) }
                        val mode = prefs.getString("lock_mode", "whitelist") ?: "whitelist"
                        val allowedSet = parseStringSet(prefs.getString("allowed_pkgs", "[]") ?: "[]")
                        val blockedSet = parseStringSet(prefs.getString("blocked_pkgs", "[]") ?: "[]")
                        val blkSettings = prefs.getBoolean("blk_settings", true)
                        val isBlocked = if (fg in safe) {
                            false
                        } else if (fg == "com.android.settings") {
                            blkSettings
                        } else if (mode == "whitelist") {
                            fg !in allowedSet
                        } else {
                            fg in blockedSet
                        }
                        if (isBlocked) {
                            if (now - lastBlockedAt > 2500L) {
                                lastBlockedAt = now
                                val td = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))
                                val dDate = prefs.getString("dist_date", "")
                                val dCnt = if (dDate == td) prefs.getInt("dist_cnt", 0) + 1 else 1
                                prefs.edit().putString("dist_date", td).putInt("dist_cnt", dCnt).apply()
                            }
                            showBlockOverlay(fg, fmtTimer(remSec))
                            try {
                                startActivity(Intent(this@FocusService, MainActivity::class.java).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_REORDER_TO_FRONT or Intent.FLAG_ACTIVITY_SINGLE_TOP
                                })
                            } catch (_: Exception) {}
                        } else if (fg == packageName) {
                            removeOverlay()
                        }
                    }
                } else if (overlayView != null) {
                    removeOverlay()
                }

                subTicks++
                if (subTicks % 2 == 0) {
                    val uGb = phoneUsed / 1073741824.0
                    val nTxt = if (locked) "${if (isBreak) "☕ استراحة" else "🔒 مذاكرة"} • باقي ${fmtTimer(remSec)} | نت: %.2f GB".format(uGb)
                    else "🌐 الحصة: %.2f / %.1f GB (%.0f%%)".format(uGb, lim, pct.coerceAtMost(100.0))
                    updateNotif(nTxt)
                }
                if (subTicks % 7 == 0 && prefs.getBoolean("auto_sync", false)) {
                    val ip = prefs.getString("pc_ip", "") ?: ""; val pt = prefs.getString("pc_port", "47655") ?: "47655"; val pin = prefs.getString("pc_pin", "") ?: ""
                    if (ip.isNotBlank() && pin.length == 6) {
                        val base = "http://${ip.trim()}:${pt.trim()}"
                        val qLim = (lim * 1073741824.0).toLong()
                        httpCall("$base/api/phone_quota", pin, JSONObject().put("device_name", Build.MODEL ?: "Android").put("used_bytes", phoneUsed).put("quota_bytes", qLim))
                        val st = httpCall("$base/api/status", pin)
                        if (st != null && st.optBoolean("ok")) {
                            FocusBus.syncConnected.value = true; FocusBus.syncStatusText.value = "🟢 متصل بالكمبيوتر ($ip)"; FocusBus.pcStatusFlow.value = st
                        } else {
                            FocusBus.syncConnected.value = false; FocusBus.syncStatusText.value = "🔴 تعذّر الاتصال بالكمبيوتر"
                        }
                    }
                }
                FocusBus.tickFlow.value = now
            }
        }
    }

    override fun onDestroy() {
        removeOverlay(); scope.cancel(); super.onDestroy()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try { ContextCompat.startForegroundService(this, Intent(this, FocusService::class.java)) } catch (_: Exception) {}
        setContent { CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { FocusLockApp() } }
    }
}

@Composable
fun CardBox(pal: Pal, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(pal.card).border(1.dp, pal.brd, RoundedCornerShape(12.dp)).padding(12.dp), content = content)
}

fun hasUsagePermission(ctx: Context): Boolean {
    return try {
        val appOps = ctx.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = if (Build.VERSION.SDK_INT >= 29) appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        else @Suppress("DEPRECATION") appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), ctx.packageName)
        mode == AppOpsManager.MODE_ALLOWED
    } catch (_: Exception) { false }
}
fun hasOverlayPermission(ctx: Context): Boolean = Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(ctx)

fun todayWeekdayIdx(): Int = when (Calendar.getInstance().get(Calendar.DAY_OF_WEEK)) {
    Calendar.SATURDAY -> 0; Calendar.SUNDAY -> 1; Calendar.MONDAY -> 2; Calendar.TUESDAY -> 3
    Calendar.WEDNESDAY -> 4; Calendar.THURSDAY -> 5; else -> 6
}
fun fmt12h(h24: Int, m: Int): String = "%02d:%02d %s".format(if (h24 % 12 == 0) 12 else h24 % 12, m, if (h24 < 12) "ص" else "م")
fun fmtTimer(sec: Int): String = "%02d:%02d:%02d".format(sec / 3600, (sec % 3600) / 60, sec % 60)
fun randCode() = (1..6).map { "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".random() }.joinToString("")
fun playBeep() { try { ToneGenerator(AudioManager.STREAM_ALARM, 90).startTone(ToneGenerator.TONE_PROP_BEEP2, 350) } catch (_: Exception) {} }
fun startAlarmSound(ctx: Context) {
    try {
        ACTIVE_RING?.stop()
        val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        ACTIVE_RING = RingtoneManager.getRingtone(ctx.applicationContext, uri)?.apply { if (Build.VERSION.SDK_INT >= 28) isLooping = true; play() }
    } catch (_: Exception) { playBeep() }
}
fun stopAlarmSound() { try { ACTIVE_RING?.stop(); ACTIVE_RING = null } catch (_: Exception) {} }
fun copyText(ctx: Context, label: String, text: String) {
    (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(ctx, "تم النسخ ✔", Toast.LENGTH_SHORT).show()
}

fun normalizeUrl(raw: String): String { val u = raw.trim(); return if (u.isEmpty()) "" else if (u.startsWith("http://") || u.startsWith("https://")) u else "https://$u" }
fun extractHost(raw: String): String { val u = normalizeUrl(raw); if (u.isEmpty()) return ""; return try { (Uri.parse(u).host ?: "").lowercase().removePrefix("www.") } catch (_: Exception) { "" } }
fun extractPlaylistId(raw: String): String? {
    val s = raw.trim(); if (s.isEmpty()) return null
    Regex("[?&]list=([A-Za-z0-9_-]+)").find(s)?.let { return it.groupValues[1] }
    return if (Regex("^[A-Za-z0-9_-]{10,}$").matches(s)) s else null
}
fun buildPlayerHtml(playlists: List<Pair<String, String>>): String {
    val arr = JSONArray().apply { playlists.forEach { (n, id) -> put(JSONObject().put("n", n).put("id", id)) } }
    return """<!doctype html><html lang="ar" dir="rtl"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1,maximum-scale=1"><style>
html,body{margin:0;height:100%;background:#0b1120;color:#f1f5f9;font-family:sans-serif}
body{display:flex;flex-direction:column}
#bar{display:flex;flex-wrap:wrap;gap:10px;padding:12px;background:#131c31;border-bottom:3px solid #10b981}
#bar button{flex:1 1 40%;min-height:52px;padding:12px 14px;border:2px solid #10b981;border-radius:10px;background:#1b2742;color:#10b981;font-size:17px;font-weight:bold}
#bar button.on{background:#10b981;color:#0b1120}
#note{padding:8px 12px;font-size:14px;color:#fbbf24;background:#1b2742}
#wrap{position:relative;flex:1;min-height:70vh;background:#000}
iframe{position:absolute;top:0;left:0;width:100%;height:100%;border:0}
</style></head><body><div id="bar"></div><div id="note">لو الفيديو مش بيشتغل هنا (مانع التضمين) ارجع واضغط زر "افتح في المتصفح" في التطبيق</div><div id="wrap"></div><script>var PL=$arr;function load(i){PL.forEach(function(_,k){document.getElementById('b'+k).className=(k==i?'on':'')});document.getElementById('wrap').innerHTML='<iframe allow="autoplay; encrypted-media; fullscreen; picture-in-picture" allowfullscreen="true" src="https://www.youtube.com/embed/videoseries?list='+PL[i].id+'&playsinline=1&fs=1&rel=0"></iframe>';}PL.forEach(function(p,i){var b=document.createElement('button');b.id='b'+i;b.textContent=p.n;b.onclick=function(){load(i)};document.getElementById('bar').appendChild(b);});if(PL.length)load(0);</script></body></html>"""
}
fun isUrlAllowedInStudy(urlStr: String, allowedDomains: List<String>, blockedDomains: List<String>, allowedPlaylists: List<String>): Boolean {
    if (urlStr.startsWith("about:") || urlStr.startsWith("data:") || urlStr.startsWith("blob:")) return true
    val uri = try { Uri.parse(urlStr) } catch (_: Exception) { return false }
    val host = (uri.host ?: "").lowercase().removePrefix("www.")
    if (host.isEmpty() || host == "127.0.0.1") return true
    if (blockedDomains.any { b -> b.isNotBlank() && (host == b || host.endsWith(".$b")) }) return false
    if (host.endsWith("youtube.com") || host == "youtu.be" || host.endsWith("youtube-nocookie.com")) {
        val listId = uri.getQueryParameter("list") ?: ""; val path = uri.path ?: ""
        if (path.startsWith("/embed")) return true
        return listId.isNotEmpty() && allowedPlaylists.contains(listId)
    }
    if (host.endsWith("googlevideo.com") || host.endsWith("ytimg.com") || host.endsWith("ggpht.com")) return true
    return allowedDomains.any { d -> d.isNotBlank() && (host == d || host.endsWith(".$d")) }
}

suspend fun fetchPlaylistTitles(pid: String): List<String> = withContext(Dispatchers.IO) {
    val out = mutableListOf<String>()
    try {
        val xml = URL("https://www.youtube.com/feeds/videos.xml?playlist_id=$pid").readText()
        val p = XmlPullParserFactory.newInstance().newPullParser().apply { setInput(StringReader(xml)) }
        var inEntry = false; var tag = ""; var ev = p.eventType
        while (ev != XmlPullParser.END_DOCUMENT) {
            if (ev == XmlPullParser.START_TAG) { tag = p.name; if (tag == "entry") inEntry = true }
            else if (ev == XmlPullParser.TEXT && inEntry && tag == "title") out.add(p.text)
            else if (ev == XmlPullParser.END_TAG && p.name == "entry") inEntry = false
            ev = p.next()
        }
    } catch (_: Exception) {}
    out
}

suspend fun httpCall(urlStr: String, pin: String, body: JSONObject? = null): JSONObject? = withContext(Dispatchers.IO) {
    try {
        val c = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 4000; readTimeout = 6000; setRequestProperty("X-Pin", pin); setRequestProperty("Content-Type", "application/json; charset=utf-8")
            if (body != null) { requestMethod = "POST"; doOutput = true; outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) } }
        }
        if (c.responseCode in 200..299) JSONObject(c.inputStream.bufferedReader().readText()) else null
    } catch (_: Exception) { null }
}

suspend fun fetchSurahPage(ctx: Context, surahNum: Int): Int? = withContext(Dispatchers.IO) {
    val cf = File(ctx.filesDir, "surah_pages.json")
    val cache = try { if (cf.exists()) JSONObject(cf.readText()) else JSONObject() } catch (_: Exception) { JSONObject() }
    if (cache.has(surahNum.toString())) return@withContext cache.getInt(surahNum.toString())
    for (u in listOf("https://api.alquran.cloud/v1/ayah/$surahNum:1", "https://alquran.api.islamic.network/v1/ayah/$surahNum:1")) {
        try { val j = JSONObject(URL(u).readText()); if (j.optInt("code") == 200) { val pg = j.getJSONObject("data").getInt("page"); cache.put(surahNum.toString(), pg); cf.writeText(cache.toString()); return@withContext pg } } catch (_: Exception) {}
    }; null
}

suspend fun fetchPageText(ctx: Context, page: Int): String? = withContext(Dispatchers.IO) {
    val f = File(File(ctx.filesDir, "mushaf_txt").apply { mkdirs() }, "t_%03d.txt".format(page))
    if (f.exists() && f.length() > 20) return@withContext f.readText()
    val ar = "٠١٢٣٤٥٦٧٨٩"
    fun num(n: Int) = n.toString().map { ar[it - '0'] }.joinToString("")
    var out: String? = null
    try {
        val j = JSONObject(URL("https://api.alquran.cloud/v1/page/$page/quran-uthmani").readText())
        if (j.optInt("code") == 200) { val a = j.getJSONObject("data").getJSONArray("ayahs"); out = (0 until a.length()).joinToString(" ") { a.getJSONObject(it).let { o -> o.optString("text") + " ﴿" + num(o.optInt("numberInSurah")) + "﴾" } } }
    } catch (_: Exception) {}
    if (out == null) try {
        val j = JSONObject(URL("https://api.quran.com/api/v4/quran/verses/uthmani?page_number=$page").readText())
        val a = j.getJSONArray("verses"); out = (0 until a.length()).joinToString(" ") { a.getJSONObject(it).let { o -> o.optString("text_uthmani") + " ﴿" + num(o.optString("verse_key").substringAfter(":").toIntOrNull() ?: 0) + "﴾" } }
    } catch (_: Exception) {}
    if (out != null) try { f.writeText(out) } catch (_: Exception) {}
    out
}

suspend fun loadMushafBmp(ctx: Context, page: Int, pcBase: String, pin: String): Bitmap? = withContext(Dispatchers.IO) {
    synchronized(MEM_MUSHAF) { MEM_MUSHAF[page]?.let { return@withContext it } }
    val f = File(File(ctx.filesDir, "mushaf").apply { mkdirs() }, "p_%03d.png".format(page))
    if (f.exists() && f.length() > 2000) BitmapFactory.decodeFile(f.absolutePath)?.let { bmp -> synchronized(MEM_MUSHAF) { MEM_MUSHAF[page] = bmp; if (MEM_MUSHAF.size > 12) MEM_MUSHAF.remove(MEM_MUSHAF.keys.first()) }; return@withContext bmp }
    val urls = buildList {
        add("https://android.quran.com/data/width_1024/page%03d.png".format(page))
        add("https://raw.githubusercontent.com/GovarJabbar/Quran-PNG/master/%03d.png".format(page))
        add("https://cdn.jsdelivr.net/gh/GovarJabbar/Quran-PNG@master/%03d.png".format(page))
        add("https://quran.islam-db.com/data/pages/quranpages_1024/images/page%03d.png".format(page))
        add("https://assets.iqraquran.com/mushaf/v1/classic/page%03d.png".format(page))
        if (pcBase.isNotBlank() && pin.length == 6) add("$pcBase/api/quran/img/$page.png?pin=$pin")
    }
    for (u in urls) {
        try {
            val c = (URL(u).openConnection() as HttpURLConnection).apply { connectTimeout = 5000; readTimeout = 9000; instanceFollowRedirects = true; setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 13) FocusLockAndroid") }
            if (c.responseCode == 200) { val b = c.inputStream.readBytes(); if (b.size > 2000) { f.writeBytes(b); BitmapFactory.decodeByteArray(b, 0, b.size)?.let { bmp -> synchronized(MEM_MUSHAF) { MEM_MUSHAF[page] = bmp; if (MEM_MUSHAF.size > 12) MEM_MUSHAF.remove(MEM_MUSHAF.keys.first()) }; return@withContext bmp } } }
        } catch (_: Exception) {}
    }; null
}

fun parseSubjects(raw: String): List<SubjectItem> = try { val a = JSONArray(raw); (0 until a.length()).map { a.getJSONObject(it).let { o -> SubjectItem(o.optString("n"), o.optString("u")) } } } catch (_: Exception) { emptyList() }
fun dumpSubjects(list: List<SubjectItem>) = JSONArray().apply { list.forEach { put(JSONObject().put("n", it.name).put("u", it.url)) } }.toString()
fun parseSchedule(raw: String): List<Pair<String, String>> = try { val a = JSONArray(raw); (0..6).map { i -> if (i < a.length()) a.getJSONObject(i).let { it.optString("s1") to it.optString("s2") } else "" to "" } } catch (_: Exception) { List(7) { "" to "" } }
fun dumpSchedule(list: List<Pair<String, String>>) = JSONArray().apply { list.forEach { (a, b) -> put(JSONObject().put("s1", a).put("s2", b)) } }.toString()
fun parseAlarms(raw: String): List<AlarmItem> = try { val a = JSONArray(raw); (0 until a.length()).map { a.getJSONObject(it).let { o -> AlarmItem(o.optString("id"), o.optString("lbl"), o.optInt("h"), o.optInt("m"), o.optString("md", "Daily"), o.optInt("dm"), o.optBoolean("en", true), o.optString("lf"), o.optLong("snz")) } } } catch (_: Exception) { emptyList() }
fun dumpAlarms(list: List<AlarmItem>) = JSONArray().apply { list.forEach { put(JSONObject().put("id", it.id).put("lbl", it.label).put("h", it.hour24).put("m", it.minute).put("md", it.mode).put("dm", it.daysMask).put("en", it.enabled).put("lf", it.lastFired).put("snz", it.snoozeUntil)) } }.toString()
fun parseStringSet(raw: String): Set<String> = try { val a = JSONArray(raw); (0 until a.length()).map { a.getString(it) }.toSet() } catch (_: Exception) { emptySet() }
fun dumpStringSet(set: Set<String>) = JSONArray().apply { set.forEach { put(it) } }.toString()

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun FocusLockApp() {
    val ctx = LocalContext.current; val prefs = remember { ctx.getSharedPreferences("fl_xplus", Context.MODE_PRIVATE) }; val scope = rememberCoroutineScope()
    val tickNow by FocusBus.tickFlow.collectAsState()
    val ringingAlarm by FocusBus.ringingAlarmFlow.collectAsState()
    val indTimerDoneDlg by FocusBus.indTimerDoneFlow.collectAsState()
    val warnQuotaHit by FocusBus.warnQuotaFlow.collectAsState()
    val syncConnected by FocusBus.syncConnected.collectAsState()
    val syncStatus by FocusBus.syncStatusText.collectAsState()
    val pcSt by FocusBus.pcStatusFlow.collectAsState()

    // طلب إذن الإشعارات على أندرويد 13+
    val notifLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(ctx, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    var isDark by remember { mutableStateOf(prefs.getBoolean("dark", true)) }; val pal = if (isDark) DarkPal else LightPal
    var tab by remember { mutableIntStateOf(0) }

    // إعدادات الجلسة والحظر والتطبيقات
    var studyMin by remember { mutableStateOf(prefs.getString("s_min", "50") ?: "50") }
    var breakMin by remember { mutableStateOf(prefs.getString("b_min", "10") ?: "10") }
    var longBreakMin by remember { mutableStateOf(prefs.getString("lb_min", "30") ?: "30") }
    var longBreakEvery by remember { mutableStateOf(prefs.getString("lb_ev", "2") ?: "2") }
    var cyclesTotal by remember { mutableStateOf(prefs.getString("cyc", "4") ?: "4") }
    var dailyGoal by remember { mutableStateOf(prefs.getString("goal", "6") ?: "6") }
    var breakDataMb by remember { mutableStateOf(prefs.getString("brk_mb", "0") ?: "0") }
    var browserChoice by remember { mutableStateOf(prefs.getString("browser", BROWSER_CHOICES[0].first) ?: BROWSER_CHOICES[0].first) }
    var studyUrl by remember { mutableStateOf(prefs.getString("study_url", "") ?: "") }
    var aiChoice by remember { mutableStateOf(prefs.getString("ai_ch", "ChatGPT") ?: "ChatGPT") }
    var aiCustomUrl by remember { mutableStateOf(prefs.getString("ai_cust", "") ?: "") }
    var extraSites by remember { mutableStateOf(prefs.getString("extra_sites", "") ?: "") }
    var blockedSites by remember { mutableStateOf(prefs.getString("blk_sites", "facebook.com, tiktok.com, instagram.com, x.com") ?: "facebook.com, tiktok.com, instagram.com, x.com") }
    var strictBlock by remember { mutableStateOf(prefs.getBoolean("strict_blk", true)) }
    var lockBackBtn by remember { mutableStateOf(prefs.getBoolean("lock_back", true)) }
    var appBlockOn by remember { mutableStateOf(prefs.getBoolean("app_block_on", true)) }
    var lockMode by remember { mutableStateOf(prefs.getString("lock_mode", "whitelist") ?: "whitelist") }
    var blkSettings by remember { mutableStateOf(prefs.getBoolean("blk_settings", true)) }
    var allowedPkgs by remember { mutableStateOf(parseStringSet(prefs.getString("allowed_pkgs", "[]") ?: "[]")) }
    var blockedPkgs by remember { mutableStateOf(parseStringSet(prefs.getString("blocked_pkgs", "[]") ?: "[]")) }
    var showAppsPicker by remember { mutableStateOf(false) }

    var subjects by remember { mutableStateOf(parseSubjects(prefs.getString("subjects", "[]") ?: "[]")) }
    var schedule by remember { mutableStateOf(parseSchedule(prefs.getString("schedule", "[]") ?: "[]")) }
    val todayIdx = remember { todayWeekdayIdx() }
    var selSub1 by remember { mutableStateOf(prefs.getString("sel_s1", schedule[todayIdx].first) ?: schedule[todayIdx].first) }
    var selSub2 by remember { mutableStateOf(prefs.getString("sel_s2", schedule[todayIdx].second) ?: schedule[todayIdx].second) }

    // قراءة حالة الجلسة الحية من SharedPreferences (عشان لو خرجت ورجعت تفضل شغالة!)
    val locked = remember(tickNow) { prefs.getBoolean("locked", false) }
    val timerRunning = remember(tickNow) { prefs.getBoolean("timer_running", false) }
    val isBreak = remember(tickNow) { prefs.getBoolean("is_break", false) }
    val isLongBrk = remember(tickNow) { prefs.getBoolean("is_long_brk", false) }
    val curCycle = remember(tickNow) { prefs.getInt("cur_cycle", 1) }
    val phaseEndMs = remember(tickNow) { prefs.getLong("phase_end_ms", 0L) }
    val timerSec = remember(tickNow, studyMin) {
        if (locked && timerRunning && phaseEndMs > 0L) ((phaseEndMs - System.currentTimeMillis() + 999L) / 1000L).toInt().coerceAtLeast(0)
        else (studyMin.toIntOrNull() ?: 50) * 60
    }
    val todayDist = remember(tickNow) {
        val td = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        if (prefs.getString("dist_date", "") == td) prefs.getInt("dist_cnt", 0) else 0
    }
    val studyLogs = remember(tickNow) { try { JSONObject(prefs.getString("logs", "{}") ?: "{}") } catch (_: Exception) { JSONObject() } }

    var showUnlock by remember { mutableStateOf(false) }; var unlockCode by remember { mutableStateOf("") }
    var unlockIn by remember { mutableStateOf("") }; var unlockStep by remember { mutableIntStateOf(1) }; var unlockLeft by remember { mutableIntStateOf(10) }

    // متصفح المذاكرة الداخلي + دعم Fullscreen
    var browserTitle by remember { mutableStateOf("") }
    var browserLoadUrl by remember { mutableStateOf<String?>(null) }
    var browserHtml by remember { mutableStateOf<String?>(null) }
    var customFsView by remember { mutableStateOf<View?>(null) }
    var customFsCb by remember { mutableStateOf<WebChromeClient.CustomViewCallback?>(null) }

    LaunchedEffect(tickNow) {
        if (FocusBus.closeWebTrigger) { FocusBus.closeWebTrigger = false; browserLoadUrl = null; browserHtml = null; customFsView = null }
    }

    // المنبه والمؤقت المستقل
    var alarms by remember { mutableStateOf(parseAlarms(prefs.getString("alarms", "[]") ?: "[]")) }
    val indTimerRun = remember(tickNow) { prefs.getBoolean("ind_run", false) }
    val indTimerEnd = remember(tickNow) { prefs.getLong("ind_end_ms", 0L) }
    var indTimerTotal by remember { mutableIntStateOf(prefs.getInt("ind_tot", 25 * 60)) }
    val indTimerRem = remember(tickNow, indTimerTotal) {
        if (indTimerRun && indTimerEnd > 0L) ((indTimerEnd - System.currentTimeMillis() + 999L) / 1000L).toInt().coerceAtLeast(0)
        else prefs.getInt("ind_rem", indTimerTotal)
    }

    var tasks by remember { mutableStateOf(listOf<Pair<String, Boolean>>()) }; var newTask by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf(prefs.getString("notes", "") ?: "") }

    // ربط الكمبيوتر وحصة النت
    var pcIp by remember { mutableStateOf(prefs.getString("pc_ip", "192.168.1.") ?: "192.168.1.") }
    var pcPort by remember { mutableStateOf(prefs.getString("pc_port", "47655") ?: "47655") }
    var pcPin by remember { mutableStateOf(prefs.getString("pc_pin", "") ?: "") }
    var autoSync by remember { mutableStateOf(prefs.getBoolean("auto_sync", false)) }
    val pcBase = remember(pcIp, pcPort) { if (pcIp.isNotBlank()) "http://${pcIp.trim()}:${pcPort.trim()}" else "" }
    val phoneUsed = remember(tickNow) { prefs.getLong("p_used", 0L) }
    var phoneShareGb by remember { mutableStateOf(prefs.getString("p_share", "5.0") ?: "5.0") }
    var phoneWarnPct by remember { mutableStateOf(prefs.getString("p_warn", "80") ?: "80") }
    var phoneDir by remember { mutableStateOf(prefs.getString("p_dir", "both") ?: "both") }
    var pcShareIn by remember { mutableStateOf("10") }

    // المصحف والدين
    var qPage by remember { mutableIntStateOf(prefs.getInt("q_page", 1)) }; var qBm by remember { mutableIntStateOf(prefs.getInt("q_bm", 1)) }
    var qPageIn by remember { mutableStateOf(qPage.toString()) }; var qZoom by remember { mutableFloatStateOf(1f) }
    var qBmp by remember { mutableStateOf<Bitmap?>(null) }; var qLoading by remember { mutableStateOf(false) }; var qReload by remember { mutableIntStateOf(0) }; var qText by remember { mutableStateOf<String?>(null) }
    var dinSubTab by remember { mutableIntStateOf(0) }; var prayerTimes by remember { mutableStateOf(mapOf<String, String>()) }
    var fardDone by remember { mutableStateOf(mapOf<String, Boolean>()) }; var sunnahDone by remember { mutableStateOf(setOf<String>()) }
    var azkarDone by remember { mutableStateOf(mapOf<String, Int>()) }
    var tasIdx by remember { mutableIntStateOf(prefs.getInt("tas_idx", 0)) }; var tasCnt by remember { mutableIntStateOf(prefs.getInt("tas_cnt", 0)) }
    var tasTot by remember { mutableIntStateOf(prefs.getInt("tas_tot", 0)) }; var tasRounds by remember { mutableIntStateOf(prefs.getInt("tas_rnd", 0)) }
    var hadithIdx by remember { mutableIntStateOf(0) }

    val pcQuotaJson = pcSt?.optJSONObject("quota")
    val pcTasbeehInfo = pcSt?.optJSONObject("tasbeeh")?.let { ts -> "💻 سبحة الكمبيوتر (للعرض فقط): ${ts.optString("text")} (${ts.optInt("count")}/${ts.optInt("target")} • الإجمالي ${ts.optInt("total")})" } ?: ""

    LaunchedEffect(pcSt) {
        pcSt?.let { st ->
            st.optJSONObject("quran")?.let { q ->
                val pg = q.optInt("page", qPage); val bm = q.optInt("bookmark", qBm)
                if (pg in 1..604 && pg != qPage) { qPage = pg; qPageIn = pg.toString() }; if (bm in 1..604) qBm = bm
            }
            st.optJSONObject("prayer")?.let { pr ->
                pr.optJSONObject("timings")?.let { tm -> prayerTimes = FARD_MAP.associate { (k, _) -> k to tm.optString(k, "--:--") } }
                pr.optJSONObject("fard_done")?.let { fd -> fardDone = FARD_MAP.associate { (k, _) -> k to fd.optBoolean(k, false) } }
            }
            st.optJSONArray("tasks")?.let { arr -> tasks = (0 until arr.length()).map { arr.getJSONObject(it).let { o -> o.optString("Text") to o.optBoolean("Done") } } }
            if (notes.isBlank()) notes = st.optString("notes", "")
        }
    }

    LaunchedEffect(warnQuotaHit) {
        if (warnQuotaHit) { FocusBus.warnQuotaFlow.value = false; Toast.makeText(ctx, "⚠ اقتربت من حد حصة الإنترنت على الموبايل!", Toast.LENGTH_LONG).show() }
    }

    fun savePrefs() {
        prefs.edit().putBoolean("dark", isDark).putString("s_min", studyMin).putString("b_min", breakMin)
            .putString("lb_min", longBreakMin).putString("lb_ev", longBreakEvery).putString("cyc", cyclesTotal).putString("goal", dailyGoal)
            .putString("brk_mb", breakDataMb).putString("browser", browserChoice).putString("study_url", studyUrl)
            .putString("ai_ch", aiChoice).putString("ai_cust", aiCustomUrl).putString("extra_sites", extraSites)
            .putString("blk_sites", blockedSites).putBoolean("strict_blk", strictBlock).putBoolean("lock_back", lockBackBtn)
            .putBoolean("app_block_on", appBlockOn).putString("lock_mode", lockMode).putBoolean("blk_settings", blkSettings)
            .putString("allowed_pkgs", dumpStringSet(allowedPkgs)).putString("blocked_pkgs", dumpStringSet(blockedPkgs))
            .putString("subjects", dumpSubjects(subjects)).putString("schedule", dumpSchedule(schedule)).putString("alarms", dumpAlarms(alarms))
            .putString("sel_s1", selSub1).putString("sel_s2", selSub2)
            .putString("pc_ip", pcIp).putString("pc_port", pcPort).putString("pc_pin", pcPin)
            .putBoolean("auto_sync", autoSync).putString("p_share", phoneShareGb).putString("p_warn", phoneWarnPct)
            .putString("p_dir", phoneDir).putInt("q_page", qPage).putInt("q_bm", qBm).putInt("tas_idx", tasIdx)
            .putInt("tas_cnt", tasCnt).putInt("tas_tot", tasTot).putInt("tas_rnd", tasRounds).putString("notes", notes).apply()
    }

    fun openStudyLink(title: String, url: String?, html: String? = null) {
        val pkg = ""
        if (pkg.isNotEmpty() && url != null) {
            try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).setPackage(pkg)); return }
            catch (_: Exception) { Toast.makeText(ctx, "المتصفح مش مثبت — هيتفتح بالمتصفح الداخلي المقفل", Toast.LENGTH_SHORT).show() }
        }
        browserTitle = title; browserLoadUrl = url; browserHtml = html
    }

    fun openPlaylistExternal(listId: String) {
        val url = "https://www.youtube.com/playlist?list=$listId"
        val chosen = BROWSER_CHOICES.firstOrNull { it.first == browserChoice }?.second ?: ""
        val pm = ctx.packageManager
        val candidates = listOf(chosen, "com.android.chrome", "com.sec.android.app.sbrowser", "com.microsoft.emmx", "org.mozilla.firefox").filter { it.isNotEmpty() }
        for (pk in candidates) {
            try {
                pm.getPackageInfo(pk, 0)
                prefs.edit().putString("ext_ok_pkg", pk).putLong("ext_ok_until", System.currentTimeMillis() + 4 * 3600_000L).apply()
                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).setPackage(pk).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)); return
            } catch (_: Exception) {}
        }
        try { ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
        catch (_: Exception) { Toast.makeText(ctx, "مفيش متصفح مثبت", Toast.LENGTH_SHORT).show() }
    }

    fun todayCyclesCount(): Int = studyLogs.optInt(SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date()), 0)
    fun calcStreak(): Int {
        val g = dailyGoal.toIntOrNull()?.coerceAtLeast(1) ?: 1; var st = 0
        val cal = Calendar.getInstance(); val fmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        for (i in 0..365) { if (studyLogs.optInt(fmt.format(cal.time), 0) >= g) st++ else if (i > 0) break; cal.add(Calendar.DAY_OF_YEAR, -1) }
        return st
    }

    suspend fun syncWithPc() {
        if (pcBase.isBlank() || pcPin.length != 6) return
        val qLim = ((phoneShareGb.toDoubleOrNull() ?: 5.0) * 1073741824.0).toLong()
        httpCall("$pcBase/api/phone_quota", pcPin, JSONObject().put("device_name", Build.MODEL ?: "Android").put("used_bytes", phoneUsed).put("quota_bytes", qLim))
        val st = httpCall("$pcBase/api/status", pcPin)
        if (st != null && st.optBoolean("ok")) {
            FocusBus.syncConnected.value = true; FocusBus.syncStatusText.value = "🟢 متصل بالكمبيوتر ($pcIp)"; FocusBus.pcStatusFlow.value = st
        } else { FocusBus.syncConnected.value = false; FocusBus.syncStatusText.value = "🔴 تعذّر الاتصال بالكمبيوتر" }
    }

    LaunchedEffect(showUnlock, unlockStep) {
        if (showUnlock) {
            unlockLeft = 10
            while (unlockLeft > 0 && showUnlock) { delay(1000); unlockLeft-- }
            if (showUnlock && unlockLeft <= 0) { showUnlock = false; Toast.makeText(ctx, "انتهى وقت الكود!", Toast.LENGTH_SHORT).show() }
        }
    }

    LaunchedEffect(Unit) {
        if (prayerTimes.isEmpty()) withContext(Dispatchers.IO) {
            try {
                val dt = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())
                val tm = JSONObject(URL("http://api.aladhan.com/v1/timingsByCity/$dt?city=Cairo&country=Egypt&method=5").readText()).getJSONObject("data").getJSONObject("timings")
                prayerTimes = FARD_MAP.associate { (k, _) -> k to tm.optString(k, "--").take(5) }
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(qPage, qReload, pcBase, pcPin) {
        qLoading = true; qBmp = loadMushafBmp(ctx, qPage, if (syncConnected) pcBase else "", pcPin); qText = if (qBmp == null) fetchPageText(ctx, qPage) else null; qLoading = false; savePrefs()
        listOf(qPage + 1, qPage - 1, qPage + 2).filter { it in 1..604 }.forEach { pg -> scope.launch { loadMushafBmp(ctx, pg, if (syncConnected) pcBase else "", pcPin) } }
    }

    BackHandler(enabled = locked && lockBackBtn && browserLoadUrl == null && browserHtml == null) {
        Toast.makeText(ctx, "🔒 وضع التركيز مقفول! استخدم كودين الإلغاء.", Toast.LENGTH_SHORT).show()
    }

    val activeSubs = subjects.filter { it.name == selSub1 || it.name == selSub2 }
    val activePlaylists = activeSubs.mapNotNull { s -> extractPlaylistId(s.url)?.let { s.name to it } }
    val activeAiUrl = if (aiChoice == "رابط مخصص") normalizeUrl(aiCustomUrl) else (AI_MAP[aiChoice]?.first ?: "")
    val allowedDomains = buildList {
        extractHost(studyUrl).takeIf { it.isNotEmpty() }?.let { add(it); addAll(VIDEO_HOSTS) }
        if (aiChoice == "رابط مخصص") extractHost(aiCustomUrl).takeIf { it.isNotEmpty() }?.let { add(it) }
        else AI_MAP[aiChoice]?.second?.let { addAll(it) }
        extraSites.split(',', '،', ' ').map { extractHost(it) }.filter { it.isNotEmpty() }.forEach { add(it) }
        activeSubs.filter { extractPlaylistId(it.url) == null }.forEach { extractHost(it.url).takeIf { h -> h.isNotEmpty() }?.let { h -> add(h) } }
    }
    val blockedList = blockedSites.split(',', '،', ' ').map { extractHost(it).ifEmpty { it.trim().lowercase() } }.filter { it.isNotEmpty() }
    LaunchedEffect(allowedDomains, blockedList, activePlaylists) {
        prefs.edit().putString("allowed_hosts", dumpStringSet(allowedDomains.toSet())).putString("blocked_hosts", dumpStringSet(blockedList.toSet())).putBoolean("has_playlist", activePlaylists.isNotEmpty()).apply()
    }

    val scheme = if (isDark) darkColorScheme(
        primary = pal.txt, onPrimary = pal.bg, secondary = pal.grn, onSecondary = Color.White,
        background = pal.bg, onBackground = pal.txt, surface = pal.card, onSurface = pal.txt,
        surfaceVariant = pal.inp, onSurfaceVariant = pal.txt, outline = pal.brd, outlineVariant = pal.brd,
        surfaceContainerLowest = pal.card, surfaceContainerLow = pal.card, surfaceContainer = pal.card,
        surfaceContainerHigh = pal.card, surfaceContainerHighest = pal.inp, error = pal.red, onError = Color.White
    ) else lightColorScheme(
        primary = pal.txt, onPrimary = pal.bg, secondary = pal.grn, onSecondary = Color.White,
        background = pal.bg, onBackground = pal.txt, surface = pal.card, onSurface = pal.txt,
        surfaceVariant = pal.inp, onSurfaceVariant = pal.txt, outline = pal.brd, outlineVariant = pal.brd,
        surfaceContainerLowest = pal.card, surfaceContainerLow = pal.card, surfaceContainer = pal.card,
        surfaceContainerHigh = pal.card, surfaceContainerHighest = pal.inp, error = pal.red, onError = Color.White
    )
    MaterialTheme(colorScheme = scheme) {
    CompositionLocalProvider(LocalContentColor provides pal.txt) {
        Surface(Modifier.fillMaxSize(), color = pal.bg) {
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth().background(pal.card).padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("FOCUS LOCK XPLUS", color = pal.grn, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(if (syncConnected) "🟢 متصل بالكمبيوتر" else "📱 شغال بالخلفية 24/7", color = pal.dim, fontSize = 11.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (locked) Text("🔒 مقفول", color = pal.red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        OutlinedButton(onClick = { isDark = !isDark; savePrefs() }, border = BorderStroke(1.dp, pal.amb), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text(if (isDark) "☀️" else "🌙", fontSize = 16.sp) }
                    }
                }
                Box(Modifier.fillMaxWidth().height(2.dp).background(pal.grn))

                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (tab) {
                        0 -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            // تنبيه الصلاحيات المطلوبة لقفل التطبيقات في الخلفية
                            val hasUsage = hasUsagePermission(ctx); val hasOverlay = hasOverlayPermission(ctx)
                            if (appBlockOn && (!hasUsage || !hasOverlay)) {
                                CardBox(pal) {
                                    Text("⚠ فعّل الصلاحيات دي لقفل التطبيقات في الخلفية:", color = pal.amb, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        if (!hasUsage) Button(onClick = { ctx.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = pal.amb)) { Text("1. مراقبة التطبيقات", color = Color.White, fontSize = 11.sp) }
                                        if (!hasOverlay) Button(onClick = { ctx.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${ctx.packageName}"))) }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = pal.cyn)) { Text("2. الظهور فوق التطبيقات", color = Color.White, fontSize = 11.sp) }
                                    }
                                }
                            }
                            if (appBlockOn && !hasAccessibilityOn(ctx)) {
                                CardBox(pal) {
                                    Text("⚠ لفلترة المواقع داخل Chrome فعّل خدمة الوصول:", color = pal.amb, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Spacer(Modifier.height(4.dp))
                                    Button(onClick = { ctx.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = pal.pur)) { Text("3. تفعيل خدمة الوصول (FocusLock)", color = Color.White, fontSize = 12.sp) }
                                }
                            }

                            CardBox(pal) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("📅 اليوم: ${WEEKDAYS[todayIdx]}", color = pal.cyn, fontWeight = FontWeight.Bold)
                                    Text("🔥 ${calcStreak()} يوم | ${todayCyclesCount()}/$dailyGoal | تشتت $todayDist", color = pal.grn, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                                Text(if (isBreak) (if (isLongBrk) "🌴 استراحة طويلة" else "☕ استراحة") else "🎯 مذاكرة (دورة $curCycle / $cyclesTotal)", color = if (isBreak) pal.amb else pal.grn, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                                Text(fmtTimer(timerSec), color = pal.txt, fontSize = 40.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                                if (!locked) {
                                    var m1 by remember { mutableStateOf(false) }; var m2 by remember { mutableStateOf(false) }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Box(Modifier.weight(1f)) {
                                            OutlinedButton(onClick = { m1 = true }, modifier = Modifier.fillMaxWidth()) { Text(selSub1.ifBlank { "المادة 1" }, fontSize = 12.sp) }
                                            DropdownMenu(m1, { m1 = false }) { DropdownMenuItem(text = { Text("- بدون -") }, onClick = { selSub1 = ""; savePrefs(); m1 = false }); subjects.forEach { s -> DropdownMenuItem(text = { Text(s.name) }, onClick = { selSub1 = s.name; savePrefs(); m1 = false }) } }
                                        }
                                        Box(Modifier.weight(1f)) {
                                            OutlinedButton(onClick = { m2 = true }, modifier = Modifier.fillMaxWidth()) { Text(selSub2.ifBlank { "المادة 2" }, fontSize = 12.sp) }
                                            DropdownMenu(m2, { m2 = false }) { DropdownMenuItem(text = { Text("- بدون -") }, onClick = { selSub2 = ""; savePrefs(); m2 = false }); subjects.forEach { s -> DropdownMenuItem(text = { Text(s.name) }, onClick = { selSub2 = s.name; savePrefs(); m2 = false }) } }
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Button(onClick = {
                                        if (studyUrl.isBlank() && activeSubs.isEmpty()) Toast.makeText(ctx, "أضف رابط المنصة أو مادة من الإعدادات أولاً", Toast.LENGTH_SHORT).show()
                                        else {
                                            val sMin = (studyMin.toIntOrNull() ?: 50).coerceAtLeast(1)
                                            prefs.edit().putBoolean("locked", true).putBoolean("timer_running", true)
                                                .putBoolean("is_break", false).putBoolean("is_long_brk", false)
                                                .putInt("cur_cycle", 1).putLong("phase_end_ms", System.currentTimeMillis() + sMin * 60_000L).apply()
                                            try { ContextCompat.startForegroundService(ctx, Intent(ctx, FocusService::class.java)) } catch (_: Exception) {}
                                            FocusBus.tickFlow.value = System.currentTimeMillis()
                                        }
                                    }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("▶ ابدأ المذاكرة والقفل", color = Color.White) }
                                } else {
                                    Text(listOf(selSub1, selSub2).filter { it.isNotBlank() }.joinToString(" + ").ifBlank { "مذاكرة حرة" }, color = pal.cyn, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                                    Spacer(Modifier.height(6.dp))
                                    if (!isBreak) {
                                        if (studyUrl.isNotBlank()) Button(onClick = { openStudyLink("المنصة التعليمية", normalizeUrl(studyUrl)) }, modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp), colors = ButtonDefaults.buttonColors(containerColor = pal.cyn)) { Text("🌐 افتح المنصة", color = Color.White) }
                                        activePlaylists.forEach { pl -> Button(onClick = { openPlaylistExternal(pl.second) }, modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp), colors = ButtonDefaults.buttonColors(containerColor = pal.red)) { Text("▶ افتح ${pl.first} في المتصفح", color = Color.White, fontWeight = FontWeight.Bold) } }
                                        if (activePlaylists.isNotEmpty()) Button(onClick = { openStudyLink("مشغّل البلاي ليست", null, buildPlayerHtml(activePlaylists)) }, modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp), colors = ButtonDefaults.buttonColors(containerColor = pal.pur)) { Text("📺 افتح مشغّل البلاي ليست (${activePlaylists.size})", color = Color.White) }
                                        activeSubs.filter { extractPlaylistId(it.url) == null && it.url.isNotBlank() }.forEach { s -> Button(onClick = { openStudyLink(s.name, normalizeUrl(s.url)) }, modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp), colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("📚 افتح ${s.name}", color = Color.White) } }
                                        if (activeAiUrl.isNotBlank()) OutlinedButton(onClick = { openStudyLink(aiChoice, activeAiUrl) }, modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp), border = BorderStroke(1.dp, pal.pur)) { Text("🤖 افتح $aiChoice", color = pal.pur) }
                                    }
                                    OutlinedButton(onClick = { unlockStep = 1; unlockIn = ""; unlockCode = randCode(); showUnlock = true }, modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, pal.red)) { Text("🔓 إلغاء القفل (كودين)", color = pal.red) }
                                }
                            }
                            CardBox(pal) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("📚 الجدول الدراسي الأسبوعي", color = pal.cyn, fontWeight = FontWeight.Bold)
                                    OutlinedButton(onClick = { tab = 5 }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) { Text("✏ تعديل", fontSize = 11.sp) }
                                }
                                Spacer(Modifier.height(6.dp))
                                WEEKDAYS.forEachIndexed { i, day ->
                                    val (s1, s2) = schedule[i]; val td = i == todayIdx
                                    Row(Modifier.fillMaxWidth().background(if (td) pal.grn.copy(alpha = 0.16f) else Color.Transparent, RoundedCornerShape(6.dp)).padding(horizontal = 6.dp, vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(if (td) "◀ $day" else day, color = if (td) pal.grn else pal.txt, fontWeight = if (td) FontWeight.Bold else FontWeight.Normal, modifier = Modifier.weight(1f))
                                        Text(s1.ifBlank { "—" }, color = if (s1.isBlank()) pal.dim else pal.cyn, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                                        Text(s2.ifBlank { "—" }, color = if (s2.isBlank()) pal.dim else pal.pur, modifier = Modifier.weight(1f), textAlign = TextAlign.End)
                                    }
                                }
                            }
                            CardBox(pal) {
                                Text("✅ المهام", color = pal.cyn, fontWeight = FontWeight.Bold)
                                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(newTask, { newTask = it }, placeholder = { Text("مهمة...") }, modifier = Modifier.weight(1f), singleLine = true)
                                    Button(onClick = { val t = newTask.trim(); if (t.isNotEmpty()) { tasks = tasks + (t to false); newTask = ""; if (syncConnected) scope.launch { httpCall("$pcBase/api/app", pcPin, JSONObject().put("action", "add_task").put("text", t)) } } }, colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("+", color = Color.White) }
                                }
                                tasks.forEachIndexed { idx, (txt, done) ->
                                    Row(Modifier.fillMaxWidth().clickable { tasks = tasks.toMutableList().also { it[idx] = txt to !done }; if (syncConnected) scope.launch { httpCall("$pcBase/api/app", pcPin, JSONObject().put("action", "toggle_task").put("index", idx)) } }.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(done, { tasks = tasks.toMutableList().also { it[idx] = txt to !done } })
                                        Text(txt, color = if (done) pal.dim else pal.txt, textDecoration = if (done) TextDecoration.LineThrough else null)
                                    }
                                }
                            }
                            CardBox(pal) {
                                Text("📝 ملاحظات", color = pal.pur, fontWeight = FontWeight.Bold)
                                OutlinedTextField(notes, { notes = it }, modifier = Modifier.fillMaxWidth().height(80.dp))
                                Spacer(Modifier.height(6.dp))
                                Button(onClick = { savePrefs(); if (syncConnected) scope.launch { httpCall("$pcBase/api/app", pcPin, JSONObject().put("action", "save_notes").put("notes", notes)) }; Toast.makeText(ctx, "تم الحفظ ✔", Toast.LENGTH_SHORT).show() }, colors = ButtonDefaults.buttonColors(containerColor = pal.cyn)) { Text("💾 حفظ", color = Color.White) }
                            }
                        }

                        1 -> {
                            var aH by remember { mutableStateOf("7") }; var aM by remember { mutableStateOf("0") }
                            var aAp by remember { mutableStateOf("ص") }; var aLbl by remember { mutableStateOf("منبه المذاكرة") }
                            var aMode by remember { mutableStateOf("يوميًا") }; var aDaysMask by remember { mutableIntStateOf(0) }
                            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                CardBox(pal) {
                                    Text("⏱ المؤقت السريع (شغال بالخلفية)", color = pal.cyn, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(fmtTimer(indTimerRem), color = pal.grn, fontSize = 38.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf(5, 15, 25, 45, 60).forEach { m ->
                                            OutlinedButton(onClick = {
                                                indTimerTotal = m * 60
                                                prefs.edit().putBoolean("ind_run", false).putInt("ind_tot", m * 60).putInt("ind_rem", m * 60).apply()
                                                FocusBus.tickFlow.value = System.currentTimeMillis()
                                            }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp)) { Text("${m}د", fontSize = 12.sp) }
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(onClick = {
                                            if (indTimerRun) prefs.edit().putBoolean("ind_run", false).putInt("ind_rem", indTimerRem).apply()
                                            else {
                                                val r = if (indTimerRem <= 0) indTimerTotal else indTimerRem
                                                prefs.edit().putBoolean("ind_run", true).putLong("ind_end_ms", System.currentTimeMillis() + r * 1000L).apply()
                                            }
                                            FocusBus.tickFlow.value = System.currentTimeMillis()
                                        }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (indTimerRun) pal.amb else pal.grn)) { Text(if (indTimerRun) "⏸ إيقاف" else "▶ ابدأ", color = Color.White) }
                                        OutlinedButton(onClick = {
                                            prefs.edit().putBoolean("ind_run", false).putInt("ind_rem", indTimerTotal).apply()
                                            FocusBus.tickFlow.value = System.currentTimeMillis()
                                        }, modifier = Modifier.weight(1f)) { Text("↺ إعادة", color = pal.red) }
                                    }
                                }
                                CardBox(pal) {
                                    Text("⏰ المنبهات (12 ساعة ص/م)", color = pal.amb, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Spacer(Modifier.height(6.dp))
                                    alarms.forEach { a ->
                                        val mdTxt = when (a.mode) { "Once" -> "مرة واحدة"; "Days" -> WEEKDAYS.filterIndexed { i, _ -> (a.daysMask and (1 shl i)) != 0 }.joinToString("،"); else -> "يوميًا" }
                                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f)) { Text("${fmt12h(a.hour24, a.minute)} — ${a.label}", color = if (a.enabled) pal.txt else pal.dim, fontWeight = FontWeight.Bold); Text(mdTxt, color = pal.dim, fontSize = 11.sp) }
                                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                OutlinedButton(onClick = { alarms = alarms.map { if (it.id == a.id) it.copy(enabled = !it.enabled, snoozeUntil = 0L) else it }; savePrefs() }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) { Text(if (a.enabled) "مفعّل" else "موقوف", color = if (a.enabled) pal.grn else pal.dim, fontSize = 11.sp) }
                                                OutlinedButton(onClick = { alarms = alarms.filter { it.id != a.id }; savePrefs() }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) { Text("🗑", color = pal.red, fontSize = 12.sp) }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(aH, { aH = it }, label = { Text("س (1-12)") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(aM, { aM = it }, label = { Text("د (0-59)") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedButton(onClick = { aAp = if (aAp == "ص") "م" else "ص" }) { Text(aAp, color = pal.cyn, fontWeight = FontWeight.Bold) }
                                    }
                                    Spacer(Modifier.height(6.dp)); OutlinedTextField(aLbl, { aLbl = it }, label = { Text("عنوان المنبه") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Spacer(Modifier.height(6.dp)); Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("يوميًا", "مرة واحدة", "أيام محددة").forEach { m -> OutlinedButton(onClick = { aMode = m }, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, if (aMode == m) pal.amb else pal.brd), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp)) { Text(m, color = if (aMode == m) pal.amb else pal.dim, fontSize = 11.sp) } }
                                    }
                                    if (aMode == "أيام محددة") Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        WEEKDAYS.forEachIndexed { i, nm -> val on = (aDaysMask and (1 shl i)) != 0; OutlinedButton(onClick = { aDaysMask = aDaysMask xor (1 shl i) }, border = BorderStroke(1.dp, if (on) pal.grn else pal.brd), contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) { Text(nm, color = if (on) pal.grn else pal.dim, fontSize = 11.sp) } }
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Button(onClick = {
                                        val h12 = (aH.toIntOrNull() ?: 7).coerceIn(1, 12); val m = (aM.toIntOrNull() ?: 0).coerceIn(0, 59)
                                        val h24 = if (aAp == "ص") (if (h12 == 12) 0 else h12) else (if (h12 == 12) 12 else h12 + 12)
                                        alarms = alarms + AlarmItem(UUID.randomUUID().toString(), aLbl.ifBlank { "منبه" }, h24, m, when (aMode) { "مرة واحدة" -> "Once"; "أيام محددة" -> "Days"; else -> "Daily" }, aDaysMask, true)
                                        savePrefs(); Toast.makeText(ctx, "✔ تمت إضافة المنبه", Toast.LENGTH_SHORT).show()
                                    }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = pal.amb)) { Text("+ إضافة منبه", color = Color.White) }
                                }
                            }
                        }

                        2 -> {
                            val lim = phoneShareGb.toDoubleOrNull()?.coerceAtLeast(0.1) ?: 5.0; val uGb = phoneUsed / 1073741824.0
                            val pct = (uGb / lim * 100.0).coerceAtMost(100.0); val wPct = phoneWarnPct.toDoubleOrNull() ?: 80.0
                            val col = if (pct >= 100.0) pal.red else if (pct >= wPct) pal.amb else pal.grn
                            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                CardBox(pal) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("📱 حصة الموبايل", color = pal.grn, fontWeight = FontWeight.Bold); Text("%.1f%%".format(pct), color = col, fontWeight = FontWeight.Bold) }
                                    Spacer(Modifier.height(8.dp)); LinearProgressIndicator(progress = { (pct / 100.0).toFloat() }, modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(99.dp)), color = col, trackColor = pal.inp)
                                    Spacer(Modifier.height(8.dp)); Text("استهلك: %.3f من %.2f GB • متبقي %.3f GB".format(uGb, lim, (lim - uGb).coerceAtLeast(0.0)), fontSize = 13.sp)
                                    Spacer(Modifier.height(8.dp)); Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(phoneShareGb, { phoneShareGb = it; savePrefs() }, label = { Text("الحصة GB") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(phoneWarnPct, { phoneWarnPct = it; savePrefs() }, label = { Text("تنبيه %") }, modifier = Modifier.weight(1f), singleLine = true)
                                    }
                                    Spacer(Modifier.height(6.dp)); Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("both" to "الكل", "down" to "تنزيل", "up" to "رفع").forEach { (k, l) -> OutlinedButton(onClick = { phoneDir = k; savePrefs() }, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, if (phoneDir == k) pal.grn else pal.brd)) { Text(l, color = if (phoneDir == k) pal.grn else pal.dim) } }
                                    }
                                    Spacer(Modifier.height(6.dp)); Button(onClick = { prefs.edit().putLong("p_used", 0L).apply(); FocusBus.tickFlow.value = System.currentTimeMillis() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = pal.amb)) { Text("🔄 تصفير استهلاك الموبايل", color = Color.White) }
                                }
                                CardBox(pal) {
                                    Text("💻 حصة الكمبيوتر (تحكم عن بُعد)", color = pal.cyn, fontWeight = FontWeight.Bold)
                                    val pq = pcQuotaJson
                                    if (pq == null) Text("لو عايز تتحكم في الكمبيوتر، وصّل من تبويب '⚙ الإعدادات'.", color = pal.dim, fontSize = 13.sp)
                                    else {
                                        val pPct = pq.optDouble("pct", 0.0); val blk = pq.optBoolean("blocked", false)
                                        Text((if (blk) "🔴 النت مقطوع" else "🟢 النت شغال") + " • %.1f%%".format(pPct), color = if (blk) pal.red else pal.grn, fontWeight = FontWeight.Bold)
                                        LinearProgressIndicator(progress = { (pPct / 100.0).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(10.dp).padding(vertical = 2.dp), color = if (blk) pal.red else pal.cyn, trackColor = pal.inp)
                                        Text("PC: ${pq.optDouble("used_gb")} / ${pq.optDouble("quota_gb")} GB | الإجمالي: ${pq.optDouble("combined_used_gb")} GB", fontSize = 13.sp)
                                        Spacer(Modifier.height(8.dp)); Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Button(onClick = { scope.launch { httpCall("$pcBase/api/quota", pcPin, JSONObject().put("action", "enable_net")); syncWithPc() } }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("⚡ تشغيل", color = Color.White) }
                                            Button(onClick = { scope.launch { httpCall("$pcBase/api/quota", pcPin, JSONObject().put("action", "disable_net")); syncWithPc() } }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = pal.red)) { Text("⛔ قطع", color = Color.White) }
                                            OutlinedButton(onClick = { scope.launch { httpCall("$pcBase/api/quota", pcPin, JSONObject().put("action", "reset")); syncWithPc() } }, modifier = Modifier.weight(1f)) { Text("🔄 تصفير", color = pal.amb) }
                                        }
                                        Spacer(Modifier.height(6.dp)); Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            OutlinedTextField(pcShareIn, { pcShareIn = it }, label = { Text("حصة PC") }, modifier = Modifier.weight(1f), singleLine = true)
                                            Button(onClick = { scope.launch { httpCall("$pcBase/api/quota", pcPin, JSONObject().put("share", pcShareIn.toDoubleOrNull() ?: 10.0)); syncWithPc() } }, colors = ButtonDefaults.buttonColors(containerColor = pal.cyn)) { Text("حفظ", color = Color.White) }
                                        }
                                    }
                                }
                            }
                        }

                        3 -> {
                            var showS by remember { mutableStateOf(false) }; var showJ by remember { mutableStateOf(false) }
                            fun goM(pg: Int) { val p = pg.coerceIn(1, 604); qPage = p; qPageIn = p.toString(); if (syncConnected) scope.launch { httpCall("$pcBase/api/quran/sync", pcPin, JSONObject().put("page", p)) } }
                            Column(Modifier.fillMaxSize().padding(8.dp)) {
                                CardBox(pal) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedButton(onClick = { goM(qPage - 1) }) { Text("▶ السابقة", color = pal.cyn) }
                                        Text("صفحة $qPage / 604", color = pal.grn, fontWeight = FontWeight.Bold)
                                        OutlinedButton(onClick = { goM(qPage + 1) }) { Text("التالية ◀", color = pal.cyn) }
                                    }
                                    Spacer(Modifier.height(6.dp)); Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(qPageIn, { qPageIn = it }, modifier = Modifier.width(72.dp), singleLine = true)
                                        Button(onClick = { goM(qPageIn.toIntOrNull() ?: qPage) }, colors = ButtonDefaults.buttonColors(containerColor = pal.grn), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) { Text("انتقال", color = Color.White, fontSize = 12.sp) }
                                        Box { OutlinedButton(onClick = { showS = true }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) { Text("السورة", fontSize = 12.sp) }; DropdownMenu(showS, { showS = false }, modifier = Modifier.heightIn(max = 320.dp)) { SURAHS.forEachIndexed { idx, nm -> DropdownMenuItem(text = { Text("${idx + 1}. $nm") }, onClick = { showS = false; scope.launch { fetchSurahPage(ctx, idx + 1)?.let { goM(it) } } }) } } }
                                        Box { OutlinedButton(onClick = { showJ = true }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) { Text("الجزء", fontSize = 12.sp) }; DropdownMenu(showJ, { showJ = false }, modifier = Modifier.heightIn(max = 320.dp)) { JUZ_PAGES.forEachIndexed { idx, pg -> DropdownMenuItem(text = { Text("الجزء ${idx + 1}") }, onClick = { showJ = false; goM(pg) }) } } }
                                    }
                                    Spacer(Modifier.height(4.dp)); Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        OutlinedButton(onClick = { qZoom = (qZoom + 0.3f).coerceAtMost(2.5f) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) { Text("🔍+", fontSize = 12.sp) }
                                        OutlinedButton(onClick = { qZoom = (qZoom - 0.3f).coerceAtLeast(1f) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) { Text("🔍-", fontSize = 12.sp) }
                                        OutlinedButton(onClick = { qBm = qPage; savePrefs(); if (syncConnected) scope.launch { httpCall("$pcBase/api/quran/sync", pcPin, JSONObject().put("bookmark", qPage)) }; Toast.makeText(ctx, "حُفظت ص$qBm", Toast.LENGTH_SHORT).show() }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) { Text("🔖 حفظ", color = pal.amb, fontSize = 12.sp) }
                                        OutlinedButton(onClick = { goM(qBm) }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)) { Text("📖 ($qBm)", color = pal.cyn, fontSize = 12.sp) }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFFFAF3E0)).border(2.dp, pal.grn, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                                    val b = qBmp
                                    if (qLoading) CircularProgressIndicator(color = pal.grn)
                                    else if (b != null) {
                                        val ratio = b.width.toFloat() / b.height.coerceAtLeast(1).toFloat()
                                        Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).horizontalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
                                            Image(b.asImageBitmap(), "صفحة $qPage", modifier = (if (qZoom <= 1.05f) Modifier.fillMaxWidth() else Modifier.width((360f * qZoom).dp)).aspectRatio(ratio), contentScale = ContentScale.FillWidth)
                                        }
                                    } else if (qText != null) {
                                        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(qText!!, color = Color(0xFF1A1A1A), fontSize = (22f * qZoom.coerceAtLeast(1f)).sp, lineHeight = (42f * qZoom.coerceAtLeast(1f)).sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                                            Spacer(Modifier.height(10.dp))
                                            Text("(عرض نصي — صفحة $qPage)", color = Color(0xFF6B6B6B), fontSize = 11.sp)
                                        }
                                    } else Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("⚠ تعذّر تحميل الصفحة — تأكد من الإنترنت ثم أعد المحاولة (مش محتاج الكمبيوتر)", color = pal.red); Button(onClick = { qReload++ }) { Text("إعادة المحاولة") } }
                                }
                            }
                        }

                        4 -> Column(Modifier.fillMaxSize().padding(10.dp)) {
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("🕌 الصلاة", "🌙 السنن", "📿 الأذكار", "🤲 بعد الصلاة", "🔢 السبحة", "📜 حديث").forEachIndexed { idx, t ->
                                    Button(onClick = { dinSubTab = idx }, colors = ButtonDefaults.buttonColors(containerColor = if (dinSubTab == idx) pal.grn else pal.inp)) { Text(t, color = if (dinSubTab == idx) Color.White else pal.txt, fontSize = 12.sp) }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                when (dinSubTab) {
                                    0 -> CardBox(pal) {
                                        Text("🕌 مواقيت الصلاة ومتابعة الفروض", color = pal.grn, fontWeight = FontWeight.Bold)
                                        FARD_MAP.forEach { (k, nm) ->
                                            val ok = fardDone[k] == true
                                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text("$nm (${prayerTimes[k] ?: "--:--"})", fontWeight = FontWeight.Bold)
                                                Button(onClick = { fardDone = fardDone.toMutableMap().also { it[k] = !ok }; if (syncConnected) scope.launch { httpCall("$pcBase/api/islamic", pcPin, JSONObject().put("action", "toggle_fard").put("key", k)) } }, colors = ButtonDefaults.buttonColors(containerColor = if (ok) pal.grn else pal.inp)) { Text(if (ok) "✅ صليت" else "⬜ لم أصلِّ", color = if (ok) Color.White else pal.dim) }
                                            }
                                        }
                                    }
                                    1 -> CardBox(pal) {
                                        Text("🌙 السنن والنوافل", color = pal.pur, fontWeight = FontWeight.Bold)
                                        SUNNAH_LIST.forEach { s -> val ok = sunnahDone.contains(s); Row(Modifier.fillMaxWidth().clickable { sunnahDone = if (ok) sunnahDone - s else sunnahDone + s }.padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) { Text(s); Text(if (ok) "✅" else "⬜") } }
                                    }
                                    2, 3 -> {
                                        val secs = if (dinSubTab == 3) listOf("after" to ("🤲 أذكار بعد الصلاة" to AZKAR_AFTER)) else listOf("sabah" to ("🌅 الصباح" to AZKAR_SABAH), "masa" to ("🌙 المساء" to AZKAR_MASA))
                                        secs.forEach { (pre, pair) ->
                                            CardBox(pal) {
                                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text(pair.first, color = pal.grn, fontWeight = FontWeight.Bold); OutlinedButton(onClick = { azkarDone = azkarDone.filterKeys { !it.startsWith(pre) } }) { Text("↺ تصفير", color = pal.amb, fontSize = 11.sp) } }
                                                pair.second.forEachIndexed { i, (txt, tg) ->
                                                    val k = "${pre}_$i"; val c = azkarDone[k] ?: 0
                                                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                        Text(txt, modifier = Modifier.weight(1f).padding(end = 8.dp), fontSize = 14.sp)
                                                        Button(onClick = { azkarDone = azkarDone.toMutableMap().also { it[k] = c + 1 } }, colors = ButtonDefaults.buttonColors(containerColor = if (c >= tg) pal.grn else pal.inp)) { Text("$c/$tg", color = if (c >= tg) Color.White else pal.cyn) }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    4 -> {
                                        val (tTxt, tTg) = TASBEEH_TYPES[tasIdx % TASBEEH_TYPES.size]; var sm by remember { mutableStateOf(false) }
                                        CardBox(pal) {
                                            if (pcTasbeehInfo.isNotBlank()) { Text(pcTasbeehInfo, color = pal.amb, fontSize = 12.sp, fontWeight = FontWeight.Bold); Spacer(Modifier.height(6.dp)) }
                                            Box { OutlinedButton(onClick = { sm = true }, modifier = Modifier.fillMaxWidth()) { Text("سبحة الموبايل: $tTxt (×$tTg)") }; DropdownMenu(sm, { sm = false }) { TASBEEH_TYPES.forEachIndexed { idx, (nm, tg) -> DropdownMenuItem(text = { Text("$nm (×$tg)") }, onClick = { tasIdx = idx; tasCnt = 0; sm = false; savePrefs() }) } } }
                                            Spacer(Modifier.height(10.dp)); Text(tTxt, color = pal.grn, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                                            Text("$tasCnt / $tTg", color = pal.cyn, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                                            Spacer(Modifier.height(8.dp)); LinearProgressIndicator(progress = { (tasCnt.toFloat() / tTg).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(99.dp)), color = pal.grn, trackColor = pal.inp)
                                            Spacer(Modifier.height(12.dp)); Button(onClick = { tasCnt++; tasTot++; if (tasCnt >= tTg) { tasCnt = 0; tasRounds++; tasIdx = (tasIdx + 1) % TASBEEH_TYPES.size }; savePrefs() }, modifier = Modifier.fillMaxWidth().height(110.dp), colors = ButtonDefaults.buttonColors(containerColor = pal.grn), shape = RoundedCornerShape(14.dp)) { Text("اضغط للتسبيح\n$tasCnt / $tTg", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center) }
                                            Spacer(Modifier.height(8.dp)); Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) { Text("الإجمالي: $tasTot • الحلقات: $tasRounds", color = pal.dim); OutlinedButton(onClick = { tasCnt = 0; savePrefs() }) { Text("↺ الحلقة", color = pal.amb) } }
                                        }
                                    }
                                    5 -> CardBox(pal) {
                                        val h = HADITHS[hadithIdx % HADITHS.size]; Text("📖 حديث اليوم", color = pal.grn, fontWeight = FontWeight.Bold)
                                        Spacer(Modifier.height(10.dp)); Text(h, fontSize = 18.sp, lineHeight = 28.sp); Spacer(Modifier.height(12.dp))
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(onClick = { hadithIdx++ }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("حديث جديد", color = Color.White) }
                                            OutlinedButton(onClick = { copyText(ctx, "hadith", h) }, modifier = Modifier.weight(1f)) { Text("📋 نسخ", color = pal.cyn) }
                                        }
                                    }
                                }
                            }
                        }

                        5 -> {
                            var subName by remember { mutableStateOf("") }; var subUrl by remember { mutableStateOf("") }
                            var testInfo by remember { mutableStateOf("") }; var testVids by remember { mutableStateOf(listOf<String>()) }
                            var showBrMenu by remember { mutableStateOf(false) }; var showAiMenu by remember { mutableStateOf(false) }

                            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                CardBox(pal) {
                                    Text("⚙ إعدادات الجلسة", color = pal.cyn, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Spacer(Modifier.height(6.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(studyMin, { studyMin = it; savePrefs() }, label = { Text("مذاكرة (د)") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(breakMin, { breakMin = it; savePrefs() }, label = { Text("بريك قصير") }, modifier = Modifier.weight(1f), singleLine = true)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(longBreakMin, { longBreakMin = it; savePrefs() }, label = { Text("بريك طويل") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(longBreakEvery, { longBreakEvery = it; savePrefs() }, label = { Text("كل كام دورة") }, modifier = Modifier.weight(1f), singleLine = true)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(cyclesTotal, { cyclesTotal = it; savePrefs() }, label = { Text("عدد الدورات") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(dailyGoal, { dailyGoal = it; savePrefs() }, label = { Text("هدف اليوم") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(breakDataMb, { breakDataMb = it; savePrefs() }, label = { Text("نت البريك MB") }, modifier = Modifier.weight(1f), singleLine = true)
                                    }
                                }

                                CardBox(pal) {
                                    Text("🔒 قفل التطبيقات والمواقع (زي الكمبيوتر)", color = pal.red, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(appBlockOn, { appBlockOn = it; savePrefs() }); Text("تفعيل قفل التطبيقات أثناء المذاكرة") }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedButton(onClick = { lockMode = "whitelist"; savePrefs() }, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, if (lockMode == "whitelist") pal.grn else pal.brd)) { Text("قفل الكل ما عدا المسموح", color = if (lockMode == "whitelist") pal.grn else pal.dim, fontSize = 11.sp) }
                                        OutlinedButton(onClick = { lockMode = "blacklist"; savePrefs() }, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, if (lockMode == "blacklist") pal.red else pal.brd)) { Text("حظر المحددة فقط", color = if (lockMode == "blacklist") pal.red else pal.dim, fontSize = 11.sp) }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(blkSettings, { blkSettings = it; savePrefs() }); Text("حظر إعدادات الهاتف أثناء الجلسة") }
                                    Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(strictBlock, { strictBlock = it; savePrefs() }); Text("حظر المواقع الخارجية في المتصفح") }
                                    Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(lockBackBtn, { lockBackBtn = it; savePrefs() }); Text("قفل زر الرجوع أثناء الجلسة") }
                                    Spacer(Modifier.height(4.dp))
                                    Button(onClick = { showAppsPicker = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = pal.pur)) {
                                        Text(if (lockMode == "whitelist") "📱 اختيار التطبيقات المسموحة (${allowedPkgs.size})" else "🚫 اختيار التطبيقات المحظورة (${blockedPkgs.size})", color = Color.White)
                                    }
                                }

                                CardBox(pal) {
                                    Text("🌐 المتصفح والمنصة والذكاء الاصطناعي", color = pal.grn, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Spacer(Modifier.height(6.dp))
                                    Box {
                                        OutlinedButton(onClick = { showBrMenu = true }, modifier = Modifier.fillMaxWidth()) { Text("المتصفح: $browserChoice", color = pal.cyn) }
                                        DropdownMenu(showBrMenu, { showBrMenu = false }) { BROWSER_CHOICES.forEach { (nm, _) -> DropdownMenuItem(text = { Text(nm) }, onClick = { browserChoice = nm; showBrMenu = false; savePrefs() }) } }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    OutlinedTextField(studyUrl, { studyUrl = it; savePrefs() }, label = { Text("رابط المنصة التعليمية") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Spacer(Modifier.height(6.dp))
                                    Box {
                                        OutlinedButton(onClick = { showAiMenu = true }, modifier = Modifier.fillMaxWidth()) { Text("الذكاء الاصطناعي: $aiChoice", color = pal.pur) }
                                        DropdownMenu(showAiMenu, { showAiMenu = false }) { AI_MAP.keys.forEach { nm -> DropdownMenuItem(text = { Text(nm) }, onClick = { aiChoice = nm; showAiMenu = false; savePrefs() }) } }
                                    }
                                    if (aiChoice == "رابط مخصص") { Spacer(Modifier.height(6.dp)); OutlinedTextField(aiCustomUrl, { aiCustomUrl = it; savePrefs() }, label = { Text("رابط AI") }, modifier = Modifier.fillMaxWidth(), singleLine = true) }
                                    Spacer(Modifier.height(6.dp)); OutlinedTextField(extraSites, { extraSites = it; savePrefs() }, label = { Text("مواقع إضافية مسموحة (بفاصلة)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Spacer(Modifier.height(6.dp)); OutlinedTextField(blockedSites, { blockedSites = it; savePrefs() }, label = { Text("مواقع محظورة (بفاصلة)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                }

                                CardBox(pal) {
                                    Text("📚 المواد وبلاي ليست اليوتيوب", color = pal.grn, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(6.dp)); OutlinedTextField(subName, { subName = it }, label = { Text("اسم المادة") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Spacer(Modifier.height(6.dp)); OutlinedTextField(subUrl, { subUrl = it }, label = { Text("رابط البلاي ليست (YouTube) أو المنصة") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Spacer(Modifier.height(6.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(onClick = {
                                            val nm = subName.trim(); val ur = subUrl.trim()
                                            if (nm.isEmpty() || ur.isEmpty()) Toast.makeText(ctx, "اكتب اسم المادة والرابط", Toast.LENGTH_SHORT).show()
                                            else { subjects = subjects.filter { it.name != nm } + SubjectItem(nm, ur); subName = ""; subUrl = ""; testInfo = ""; testVids = emptyList(); savePrefs(); Toast.makeText(ctx, "✔ تمت إضافة $nm", Toast.LENGTH_SHORT).show() }
                                        }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("+ حفظ المادة", color = Color.White) }
                                        OutlinedButton(onClick = {
                                            val pid = extractPlaylistId(subUrl)
                                            if (pid == null) testInfo = "⚠ ده مش رابط بلاي ليست يوتيوب"
                                            else { testInfo = "جاري فحص ($pid)..."; scope.launch { val vids = fetchPlaylistTitles(pid); testVids = vids; testInfo = if (vids.isNotEmpty()) "✔ لقيت ${vids.size} فيديو" else "⚠ مقدرتش أجيب الفيديوهات" } }
                                        }, modifier = Modifier.weight(1f)) { Text("🔍 اختبار", color = pal.cyn) }
                                    }
                                    if (testInfo.isNotBlank()) Text(testInfo, color = pal.amb, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                                    testVids.take(5).forEachIndexed { idx, vt -> Text("${idx + 1}. $vt", color = pal.dim, fontSize = 11.sp) }
                                    Spacer(Modifier.height(6.dp))
                                    subjects.forEach { s ->
                                        val isPl = extractPlaylistId(s.url) != null
                                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f).clickable { subName = s.name; subUrl = s.url }) {
                                                Text("${if (isPl) "📺" else "🌐"} ${s.name}", color = pal.cyn, fontWeight = FontWeight.Bold); Text(s.url.take(45), color = pal.dim, fontSize = 10.sp)
                                            }
                                            OutlinedButton(onClick = { subjects = subjects.filter { it.name != s.name }; savePrefs() }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) { Text("حذف", color = pal.red, fontSize = 11.sp) }
                                        }
                                    }
                                }

                                CardBox(pal) {
                                    Text("📅 تعديل الجدول الأسبوعي", color = pal.pur, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    WEEKDAYS.forEachIndexed { idx, nm ->
                                        var d1 by remember { mutableStateOf(false) }; var d2 by remember { mutableStateOf(false) }; val (s1, s2) = schedule[idx]
                                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Text(nm, modifier = Modifier.width(64.dp), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                            Box(Modifier.weight(1f)) {
                                                OutlinedButton(onClick = { d1 = true }, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)) { Text(s1.ifBlank { "م1" }, fontSize = 11.sp) }
                                                DropdownMenu(d1, { d1 = false }) { DropdownMenuItem(text = { Text("- بدون -") }, onClick = { schedule = schedule.toMutableList().also { it[idx] = "" to s2 }; d1 = false; savePrefs() }); subjects.forEach { sb -> DropdownMenuItem(text = { Text(sb.name) }, onClick = { schedule = schedule.toMutableList().also { it[idx] = sb.name to s2 }; if (idx == todayIdx) selSub1 = sb.name; d1 = false; savePrefs() }) } }
                                            }
                                            Box(Modifier.weight(1f)) {
                                                OutlinedButton(onClick = { d2 = true }, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)) { Text(s2.ifBlank { "م2" }, fontSize = 11.sp) }
                                                DropdownMenu(d2, { d2 = false }) { DropdownMenuItem(text = { Text("- بدون -") }, onClick = { schedule = schedule.toMutableList().also { it[idx] = s1 to "" }; d2 = false; savePrefs() }); subjects.forEach { sb -> DropdownMenuItem(text = { Text(sb.name) }, onClick = { schedule = schedule.toMutableList().also { it[idx] = s1 to sb.name }; if (idx == todayIdx) selSub2 = sb.name; d2 = false; savePrefs() }) } }
                                            }
                                        }
                                    }
                                }

                                CardBox(pal) {
                                    Text("📱 ربط الكمبيوتر (اختياري)", color = pal.amb, fontWeight = FontWeight.Bold)
                                    Text(syncStatus, color = if (syncConnected) pal.grn else pal.dim, fontSize = 12.sp)
                                    Spacer(Modifier.height(6.dp)); OutlinedTextField(pcIp, { pcIp = it; savePrefs() }, label = { Text("IP الكمبيوتر") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Spacer(Modifier.height(6.dp)); Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(pcPort, { pcPort = it; savePrefs() }, label = { Text("البورت") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(pcPin, { pcPin = it.take(6); savePrefs() }, label = { Text("PIN") }, modifier = Modifier.weight(1f), singleLine = true)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(autoSync, { autoSync = it; savePrefs() }); Text("مزامنة تلقائية كل 5 ثواني") }
                                    Button(onClick = { savePrefs(); scope.launch { syncWithPc() } }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("🔗 اتصال بالكمبيوتر الآن", color = Color.White) }
                                }
                            }
                        }
                    }
                }

                Box(Modifier.fillMaxWidth().height(1.dp).background(pal.brd))
                Row(Modifier.fillMaxWidth().background(pal.card).padding(vertical = 4.dp)) {
                    listOf("🎯\nالمذاكرة", "⏰\nالمنبه", "🌐\nالحصة", "📖\nالمصحف", "🕌\nالدين", "⚙\nالإعدادات").forEachIndexed { idx, l ->
                        val sel = tab == idx
                        Column(Modifier.weight(1f).clickable { if (!locked || idx == 0) tab = idx else Toast.makeText(ctx, "اقفل التركيز أولاً!", Toast.LENGTH_SHORT).show() }.padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(l, color = if (sel) pal.grn else pal.dim, fontSize = 10.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal, textAlign = TextAlign.Center, lineHeight = 13.sp)
                        }
                    }
                }
            }

            // المتصفح الداخلي المقفل + دعم تكبير الفيديو (Fullscreen)
            if (browserLoadUrl != null || browserHtml != null) {
                var wvRef by remember { mutableStateOf<WebView?>(null) }
                LaunchedEffect(customFsView) {
                    val act = ctx as? Activity ?: return@LaunchedEffect
                    if (Build.VERSION.SDK_INT >= 30) {
                        if (customFsView != null) act.window.insetsController?.hide(WindowInsets.Type.systemBars())
                        else act.window.insetsController?.show(WindowInsets.Type.systemBars())
                    }
                }
                BackHandler {
                    if (customFsView != null) {
                        customFsCb?.onCustomViewHidden(); customFsView = null; customFsCb = null
                        (ctx as? Activity)?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                    } else {
                        val w = wvRef
                        if (w != null && w.canGoBack()) w.goBack() else { browserLoadUrl = null; browserHtml = null }
                    }
                }
                Surface(Modifier.fillMaxSize(), color = pal.bg) {
                    Box(Modifier.fillMaxSize()) {
                        Column(Modifier.fillMaxSize()) {
                            Row(Modifier.fillMaxWidth().background(pal.card).padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("🔒 $browserTitle", color = pal.grn, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = { wvRef?.reload() }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) { Text("🔄", fontSize = 13.sp) }
                                    Button(onClick = { browserLoadUrl = null; browserHtml = null; customFsView = null }, colors = ButtonDefaults.buttonColors(containerColor = pal.red), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) { Text("إغلاق", color = Color.White, fontSize = 12.sp) }
                                }
                            }
                            AndroidView(
                                modifier = Modifier.weight(1f).fillMaxWidth(),
                                factory = { c ->
                                    WebView(c).apply {
                                        wvRef = this
                                        settings.javaScriptEnabled = true
                                        settings.domStorageEnabled = true
                                        settings.mediaPlaybackRequiresUserGesture = false
                                        settings.useWideViewPort = true
                                        settings.loadWithOverviewMode = true
                                        webChromeClient = object : WebChromeClient() {
                                            override fun onShowCustomView(view: View?, callback: CustomViewCallback?) {
                                                if (view == null) return
                                                customFsCb?.onCustomViewHidden()
                                                customFsView = view; customFsCb = callback
                                                (c as? Activity)?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                            }
                                            override fun onHideCustomView() {
                                                customFsView = null; customFsCb?.onCustomViewHidden(); customFsCb = null
                                                (c as? Activity)?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
                                            }
                                        }
                                        webViewClient = object : WebViewClient() {
                                            override fun shouldInterceptRequest(view: WebView?, request: WebResourceRequest?): android.webkit.WebResourceResponse? {
                                                val r = request ?: return null
                                                if (!r.isForMainFrame) return null
                                                val ok = isUrlAllowedInStudy(r.url.toString(), allowedDomains, blockedList, activePlaylists.map { it.second })
                                                return if (ok) null else android.webkit.WebResourceResponse("text/html", "utf-8", java.io.ByteArrayInputStream("<html dir='rtl'><body style='background:#0b1120;color:#f1f5f9;font-family:sans-serif;text-align:center;padding-top:30%'><h2>🚫 الموقع ده محظور أثناء المذاكرة</h2></body></html>".toByteArray(Charsets.UTF_8)))
                                            }
                                            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                                val u = request?.url?.toString() ?: return false
                                                val ok = isUrlAllowedInStudy(u, allowedDomains, blockedList, activePlaylists.map { it.second })
                                                if (!ok) Toast.makeText(c, "🚫 الموقع ده محظور أثناء المذاكرة!", Toast.LENGTH_SHORT).show()
                                                return !ok
                                            }
                                        }
                                        val h = browserHtml; val u = browserLoadUrl
                                        if (h != null) loadDataWithBaseURL("http://127.0.0.1/", h, "text/html", "utf-8", null)
                                        else if (u != null) loadUrl(u)
                                    }
                                }
                            )
                        }
                        customFsView?.let { fs ->
                            Box(Modifier.fillMaxSize().background(Color.Black)) {
                                AndroidView(modifier = Modifier.fillMaxSize(), factory = {
                                    (fs.parent as? ViewGroup)?.removeView(fs); fs
                                })
                            }
                        }
                    }
                }
            }

            // نافذة اختيار التطبيقات المسموحة / المحظورة
            if (showAppsPicker) {
                var searchApp by remember { mutableStateOf("") }
                val installed = remember {
                    val pm = ctx.packageManager
                    pm.getInstalledApplications(PackageManager.GET_META_DATA)
                        .filter { it.packageName != ctx.packageName && pm.getLaunchIntentForPackage(it.packageName) != null }
                        .map { AppInfoItem(it.packageName, it.loadLabel(pm).toString()) }
                        .sortedBy { it.label.lowercase() }
                }
                val filtered = installed.filter { searchApp.isBlank() || it.label.contains(searchApp, true) || it.pkg.contains(searchApp, true) }
                AlertDialog(
                    onDismissRequest = { showAppsPicker = false }, containerColor = pal.card,
                    title = { Text(if (lockMode == "whitelist") "📱 التطبيقات المسموحة أثناء القفل" else "🚫 التطبيقات المحظورة", color = pal.cyn, fontWeight = FontWeight.Bold, fontSize = 15.sp) },
                    text = {
                        Column(Modifier.fillMaxWidth().heightIn(max = 380.dp)) {
                            OutlinedTextField(searchApp, { searchApp = it }, placeholder = { Text("ابحث عن تطبيق...") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                            Spacer(Modifier.height(6.dp))
                            Column(Modifier.verticalScroll(rememberScrollState())) {
                                filtered.forEach { app ->
                                    val curSet = if (lockMode == "whitelist") allowedPkgs else blockedPkgs
                                    val checked = app.pkg in curSet
                                    Row(Modifier.fillMaxWidth().clickable {
                                        if (lockMode == "whitelist") allowedPkgs = if (checked) allowedPkgs - app.pkg else allowedPkgs + app.pkg
                                        else blockedPkgs = if (checked) blockedPkgs - app.pkg else blockedPkgs + app.pkg
                                        savePrefs()
                                    }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked, {
                                            if (lockMode == "whitelist") allowedPkgs = if (checked) allowedPkgs - app.pkg else allowedPkgs + app.pkg
                                            else blockedPkgs = if (checked) blockedPkgs - app.pkg else blockedPkgs + app.pkg
                                            savePrefs()
                                        })
                                        Column { Text(app.label, fontSize = 13.sp, fontWeight = FontWeight.Bold); Text(app.pkg, fontSize = 10.sp, color = pal.dim) }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = { Button(onClick = { showAppsPicker = false }, colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("تم", color = Color.White) } }
                )
            }

            if (showUnlock) AlertDialog(
                onDismissRequest = {}, containerColor = pal.card,
                title = { Text("🔓 كود الإلغاء $unlockStep من 2", color = pal.red, fontWeight = FontWeight.Bold) },
                text = { Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) { Text(unlockCode, color = pal.red, fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp); Text("باقي $unlockLeft ثانية", color = pal.amb); Spacer(Modifier.height(8.dp)); OutlinedTextField(unlockIn, { unlockIn = it.uppercase() }, placeholder = { Text("اكتب الكود") }, singleLine = true) } },
                confirmButton = {
                    Button(onClick = {
                        if (unlockIn.trim().equals(unlockCode, true)) {
                            if (unlockStep == 1) { unlockStep = 2; unlockIn = ""; unlockCode = randCode() }
                            else {
                                showUnlock = false; browserLoadUrl = null; browserHtml = null; customFsView = null
                                prefs.edit().putBoolean("locked", false).putBoolean("timer_running", false).putBoolean("is_break", false).apply()
                                FocusBus.tickFlow.value = System.currentTimeMillis()
                            }
                        } else { showUnlock = false; Toast.makeText(ctx, "كود غلط!", Toast.LENGTH_SHORT).show() }
                    }, colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("تحقق", color = Color.White) }
                },
                dismissButton = { OutlinedButton(onClick = { showUnlock = false }) { Text("إلغاء") } }
            )

            ringingAlarm?.let { al ->
                AlertDialog(
                    onDismissRequest = {}, containerColor = pal.card,
                    title = { Text("⏰ المنبه بيرن!", color = pal.red, fontWeight = FontWeight.Bold) },
                    text = { Text("${fmt12h(al.hour24, al.minute)}\n${al.label}", fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                    confirmButton = { Button(onClick = { stopAlarmSound(); if (al.mode == "Once") { alarms = alarms.map { if (it.id == al.id) it.copy(enabled = false) else it }; savePrefs() }; FocusBus.ringingAlarmFlow.value = null }, colors = ButtonDefaults.buttonColors(containerColor = pal.red)) { Text("🔕 إيقاف", color = Color.White) } },
                    dismissButton = { Button(onClick = { stopAlarmSound(); val snz = System.currentTimeMillis() + 5 * 60_000L; alarms = alarms.map { if (it.id == al.id) it.copy(snoozeUntil = snz) else it }; savePrefs(); FocusBus.ringingAlarmFlow.value = null; Toast.makeText(ctx, "غفوة 5 دقائق", Toast.LENGTH_SHORT).show() }, colors = ButtonDefaults.buttonColors(containerColor = pal.amb)) { Text("😴 غفوة 5د", color = Color.White) } }
                )
            }

            if (indTimerDoneDlg) AlertDialog(
                onDismissRequest = {}, containerColor = pal.card,
                title = { Text("⏱ انتهى المؤقت!", color = pal.cyn, fontWeight = FontWeight.Bold) },
                text = { Text("00:00:00", fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                confirmButton = { Button(onClick = { stopAlarmSound(); FocusBus.indTimerDoneFlow.value = false; prefs.edit().putInt("ind_rem", indTimerTotal).apply(); FocusBus.tickFlow.value = System.currentTimeMillis() }, colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("🔕 إيقاف الصوت", color = Color.White) } }
            )
        }
    }
    }
}
