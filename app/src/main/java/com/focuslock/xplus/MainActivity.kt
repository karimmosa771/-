<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">
    <uses-permission android:name="android.permission.INTERNET" />
    <uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
    <uses-permission android:name="android.permission.ACCESS_WIFI_STATE" />

    <application
        android:allowBackup="true"
        android:label="FocusLock XPLUS"
        android:supportsRtl="true"
        android:usesCleartextTraffic="true"
        android:theme="@android:style/Theme.Material.Light.NoActionBar">
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>

4.  افتح ملف app/src/main/java/com/focuslock/xplus/MainActivity.kt واحذف كل اللي
    فيه وحط الكود ده بالكامل:

package com.focuslock.xplus

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioManager
import android.media.ToneGenerator
import android.net.TrafficStats
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import kotlinx.coroutines.*
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.*

data class Pal(
    val bg: Color, val card: Color, val inp: Color, val brd: Color,
    val grn: Color, val cyn: Color, val amb: Color, val red: Color,
    val pur: Color, val txt: Color, val dim: Color
)
val DarkPal = Pal(Color(0xFF0B1120), Color(0xFF131C31), Color(0xFF1B2742), Color(0xFF2A3A5C), Color(0xFF10B981), Color(0xFF38BDF8), Color(0xFFF59E0B), Color(0xFFF43F5E), Color(0xFFA855F7), Color(0xFFF1F5F9), Color(0xFF94A3B8))
val LightPal = Pal(Color(0xFFEEF2F7), Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFFCBD5E1), Color(0xFF059669), Color(0xFF0284C7), Color(0xFFD97706), Color(0xFFDC2626), Color(0xFF7C3AED), Color(0xFF0F172A), Color(0xFF475569))

val SURAHS = listOf("الفاتحة","البقرة","آل عمران","النساء","المائدة","الأنعام","الأعراف","الأنفال","التوبة","يونس","هود","يوسف","الرعد","إبراهيم","الحجر","النحل","الإسراء","الكهف","مريم","طه","الأنبياء","الحج","المؤمنون","النور","الفرقان","الشعراء","النمل","القصص","العنكبوت","الروم","لقمان","السجدة","الأحزاب","سبأ","فاطر","يس","الصافات","ص","الزمر","غافر","فصلت","الشورى","الزخرف","الدخان","الجاثية","الأحقاف","محمد","الفتح","الحجرات","ق","الذاريات","الطور","النجم","القمر","الرحمن","الواقعة","الحديد","المجادلة","الحشر","الممتحنة","الصف","الجمعة","المنافقون","التغابن","الطلاق","التحريم","الملك","القلم","الحاقة","المعارج","نوح","الجن","المزمل","المدثر","القيامة","الإنسان","المرسلات","النبأ","النازعات","عبس","التكوير","الانفطار","المطففين","الانشقاق","البروج","الطارق","الأعلى","الغاشية","الفجر","البلد","الشمس","الليل","الضحى","الشرح","التين","العلق","القدر","البينة","الزلزلة","العاديات","القارعة","التكاثر","العصر","الهمزة","الفيل","قريش","الماعون","الكوثر","الكافرون","النصر","المسد","الإخلاص","الفلق","الناس")
val JUZ_PAGES = listOf(1,22,42,62,82,102,121,142,162,182,201,222,242,262,282,302,322,342,362,382,402,422,442,462,482,502,522,542,562,582)
val TASBEEH_TYPES = listOf("سُبْحَانَ اللَّهِ" to 33, "الْحَمْدُ لِلَّهِ" to 33, "اللَّهُ أَكْبَرُ" to 34, "لَا إِلَهَ إِلَّا اللَّهُ" to 100, "أَسْتَغْفِرُ اللَّهَ" to 100, "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ" to 100, "سُبْحَانَ اللَّهِ الْعَظِيمِ" to 100, "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ" to 100, "لَا حَوْلَ وَلَا قُوَّةَ إِلَّا بِاللَّهِ" to 100)
val AZKAR_SABAH = listOf("آية الكرسي (اللَّهُ لَا إِلَهَ إِلَّا هُوَ...)" to 1, "أَصْبَحْنَا وَأَصْبَحَ الْمُلْكُ لِلَّهِ" to 1, "سيد الاستغفار" to 1, "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ" to 100, "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ" to 100, "بِسْمِ اللَّهِ الَّذِي لَا يَضُرُّ مَعَ اسْمِهِ شَيْءٌ" to 3, "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ" to 7, "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ" to 10)
val AZKAR_MASA = listOf("آية الكرسي (اللَّهُ لَا إِلَهَ إِلَّا هُوَ...)" to 1, "أَمْسَيْنَا وَأَمْسَى الْمُلْكُ لِلَّهِ" to 1, "سيد الاستغفار" to 1, "سُبْحَانَ اللَّهِ وَبِحَمْدِهِ" to 100, "أَسْتَغْفِرُ اللَّهَ وَأَتُوبُ إِلَيْهِ" to 100, "أَعُوذُ بِكَلِمَاتِ اللَّهِ التَّامَّاتِ مِنْ شَرِّ مَا خَلَقَ" to 3, "حَسْبِيَ اللَّهُ لَا إِلَهَ إِلَّا هُوَ" to 7, "اللَّهُمَّ صَلِّ وَسَلِّمْ عَلَى نَبِيِّنَا مُحَمَّدٍ" to 10)
val AZKAR_AFTER = listOf("أَسْتَغْفِرُ اللَّهَ" to 3, "اللَّهُمَّ أَنْتَ السَّلَامُ وَمِنْكَ السَّلَامُ" to 1, "سُبْحَانَ اللَّهِ" to 33, "الْحَمْدُ لِلَّهِ" to 33, "اللَّهُ أَكْبَرُ" to 33, "تمام المائة: لَا إِلَهَ إِلَّا اللَّهُ وَحْدَهُ..." to 1, "آية الكرسي" to 1, "المعوذات (الإخلاص + الفلق + الناس)" to 3, "اللَّهُمَّ أَعِنِّي عَلَى ذِكْرِكَ وَشُكْرِكَ" to 1)
val SUNNAH_LIST = listOf("سنة الفجر القبلية (2)", "سنة الظهر القبلية (4)", "سنة الظهر البعدية (2)", "سنة العصر القبلية (4)", "سنة المغرب البعدية (2)", "سنة العشاء البعدية (2)", "صلاة الضحى (2-8)", "صلاة الوتر", "قيام الليل")
val HADITHS = listOf("قال ﷺ: «إنما الأعمال بالنيات، وإنما لكل امرئ ما نوى»", "قال ﷺ: «من سلك طريقاً يلتمس فيه علماً سهّل الله له به طريقاً إلى الجنة»", "قال ﷺ: «إن الله يحب إذا عمل أحدكم عملاً أن يتقنه»", "قال ﷺ: «كلمتان خفيفتان على اللسان ثقيلتان في الميزان: سبحان الله وبحمده سبحان الله العظيم»", "قال ﷺ: «ركعتا الفجر خير من الدنيا وما فيها»", "قال ﷺ: «أقرب ما يكون العبد من ربه وهو ساجد»", "قال ﷺ: «خيركم من تعلم القرآن وعلمه»")
val FARD_MAP = listOf("Fajr" to "الفجر", "Dhuhr" to "الظهر", "Asr" to "العصر", "Maghrib" to "المغرب", "Isha" to "العشاء")

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                FocusLockApp()
            }
        }
    }
}

suspend fun httpCall(urlStr: String, pin: String, body: JSONObject? = null): JSONObject? = withContext(Dispatchers.IO) {
    try {
        val c = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            connectTimeout = 4000; readTimeout = 6000
            setRequestProperty("X-Pin", pin); setRequestProperty("Content-Type", "application/json; charset=utf-8")
            if (body != null) { requestMethod = "POST"; doOutput = true; outputStream.use { it.write(body.toString().toByteArray(Charsets.UTF_8)) } }
        }
        if (c.responseCode in 200..299) JSONObject(c.inputStream.bufferedReader().readText()) else null
    } catch (_: Exception) { null }
}

suspend fun fetchSurahPage(surahNum: Int): Int? = withContext(Dispatchers.IO) {
    for (u in listOf("https://api.alquran.cloud/v1/ayah/$surahNum:1", "https://alquran.api.islamic.network/v1/ayah/$surahNum:1")) {
        try {
            val j = JSONObject(URL(u).readText())
            if (j.optInt("code") == 200) return@withContext j.getJSONObject("data").getInt("page")
        } catch (_: Exception) {}
    }
    null
}

suspend fun loadMushafBmp(ctx: Context, page: Int, pcBase: String, pin: String): Bitmap? = withContext(Dispatchers.IO) {
    val dir = File(ctx.filesDir, "mushaf").apply { mkdirs() }
    val f = File(dir, "p_%03d.png".format(page))
    if (f.exists() && f.length() > 2000) BitmapFactory.decodeFile(f.absolutePath)?.let { return@withContext it }
    val urls = buildList {
        if (pcBase.isNotBlank() && pin.length == 6) add("$pcBase/api/quran/img/$page.png?pin=$pin")
        add("https://quran.islam-db.com/data/pages/quranpages_1024/images/page%03d.png".format(page))
        add("https://android.quran.com/data/width_1024/page%03d.png".format(page))
        add("https://assets.iqraquran.com/mushaf/v1/classic/page%03d.png".format(page))
    }
    for (u in urls) {
        try {
            val c = (URL(u).openConnection() as HttpURLConnection).apply { connectTimeout = 5000; readTimeout = 8000; setRequestProperty("User-Agent", "FocusLockAndroid") }
            if (c.responseCode == 200) {
                val b = c.inputStream.readBytes()
                if (b.size > 2000) { f.writeBytes(b); BitmapFactory.decodeByteArray(b, 0, b.size)?.let { return@withContext it } }
            }
        } catch (_: Exception) {}
    }
    null
}

fun randCode() = (1..6).map { "ABCDEFGHJKLMNPQRSTUVWXYZ23456789".random() }.joinToString("")
fun playBeep() { try { ToneGenerator(AudioManager.STREAM_ALARM, 90).startTone(ToneGenerator.TONE_PROP_BEEP2, 350) } catch (_: Exception) {} }
fun copyText(ctx: Context, label: String, text: String) {
    (ctx.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager).setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(ctx, "تم النسخ ✔", Toast.LENGTH_SHORT).show()
}

@Composable
fun FocusLockApp() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("fl_xplus", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()

    var isDark by remember { mutableStateOf(prefs.getBoolean("dark", true)) }
    val pal = if (isDark) DarkPal else LightPal
    var tab by remember { mutableIntStateOf(0) } // 0=المذاكرة, 1=الحصة, 2=المصحف, 3=الدين, 4=ربط PC

    // الربط بالكمبيوتر
    var pcIp by remember { mutableStateOf(prefs.getString("pc_ip", "192.168.1.") ?: "192.168.1.") }
    var pcPort by remember { mutableStateOf(prefs.getString("pc_port", "47655") ?: "47655") }
    var pcPin by remember { mutableStateOf(prefs.getString("pc_pin", "") ?: "") }
    var autoSync by remember { mutableStateOf(prefs.getBoolean("auto_sync", true)) }
    var syncConnected by remember { mutableStateOf(false) }
    var syncStatus by remember { mutableStateOf("غير متصل بالكمبيوتر") }
    val pcBase = remember(pcIp, pcPort) { if (pcIp.isNotBlank()) "http://${pcIp.trim()}:${pcPort.trim()}" else "" }

    // حصة نت الموبايل + الكمبيوتر
    var phoneUsed by remember { mutableLongStateOf(prefs.getLong("p_used", 0L)) }
    var phoneShareGb by remember { mutableStateOf(prefs.getString("p_share", "5.0") ?: "5.0") }
    var phoneWarnPct by remember { mutableStateOf(prefs.getString("p_warn", "80") ?: "80") }
    var phoneDir by remember { mutableStateOf(prefs.getString("p_dir", "both") ?: "both") }
    var warnShown by remember { mutableStateOf(false) }
    var pcQuotaJson by remember { mutableStateOf<JSONObject?>(null) }
    var pcShareIn by remember { mutableStateOf("10") }

    // المذاكرة والقفل بكودين
    var studyMin by remember { mutableStateOf("50") }
    var breakMin by remember { mutableStateOf("10") }
    var cyclesTotal by remember { mutableStateOf("4") }
    var curCycle by remember { mutableIntStateOf(1) }
    var timerSec by remember { mutableIntStateOf(50 * 60) }
    var timerRunning by remember { mutableStateOf(false) }
    var isBreak by remember { mutableStateOf(false) }
    var locked by remember { mutableStateOf(false) }
    var showUnlock by remember { mutableStateOf(false) }
    var unlockCode by remember { mutableStateOf("") }
    var unlockIn by remember { mutableStateOf("") }
    var unlockStep by remember { mutableIntStateOf(1) }
    var unlockLeftSec by remember { mutableIntStateOf(10) }

    // المهام والملاحظات
    var tasks by remember { mutableStateOf(listOf<Pair<String, Boolean>>()) }
    var newTask by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf(prefs.getString("notes", "") ?: "") }

    // المصحف
    var qPage by remember { mutableIntStateOf(prefs.getInt("q_page", 1)) }
    var qBm by remember { mutableIntStateOf(prefs.getInt("q_bm", 1)) }
    var qPageInput by remember { mutableStateOf(qPage.toString()) }
    var qZoom by remember { mutableFloatStateOf(1f) }
    var qBmp by remember { mutableStateOf<Bitmap?>(null) }
    var qLoading by remember { mutableStateOf(false) }

    // القسم الديني
    var dinSubTab by remember { mutableIntStateOf(0) } // 0=الصلاة, 1=السنن, 2=الأذكار, 3=بعد الصلاة, 4=السبحة, 5=حديث
    var prayerTimes by remember { mutableStateOf(mapOf<String, String>()) }
    var fardDone by remember { mutableStateOf(mapOf<String, Boolean>()) }
    var sunnahDone by remember { mutableStateOf(setOf<String>()) }
    var azkarDone by remember { mutableStateOf(mapOf<String, Int>()) }
    var tasIdx by remember { mutableIntStateOf(prefs.getInt("tas_idx", 0)) }
    var tasCnt by remember { mutableIntStateOf(prefs.getInt("tas_cnt", 0)) }
    var tasTot by remember { mutableIntStateOf(prefs.getInt("tas_tot", 0)) }
    var tasRounds by remember { mutableIntStateOf(prefs.getInt("tas_rnd", 0)) }
    var hadithIdx by remember { mutableIntStateOf(0) }

    fun savePrefs() {
        prefs.edit().putBoolean("dark", isDark).putString("pc_ip", pcIp).putString("pc_port", pcPort)
            .putString("pc_pin", pcPin).putBoolean("auto_sync", autoSync).putLong("p_used", phoneUsed)
            .putString("p_share", phoneShareGb).putString("p_warn", phoneWarnPct).putString("p_dir", phoneDir)
            .putInt("q_page", qPage).putInt("q_bm", qBm).putInt("tas_idx", tasIdx)
            .putInt("tas_cnt", tasCnt).putInt("tas_tot", tasTot).putInt("tas_rnd", tasRounds)
            .putString("notes", notes).apply()
    }

    suspend fun syncWithPc() {
        if (pcBase.isBlank() || pcPin.length != 6) return
        val qLimit = ((phoneShareGb.toDoubleOrNull() ?: 5.0) * 1073741824.0).toLong()
        val body = JSONObject().put("device_name", Build.MODEL ?: "Android").put("used_bytes", phoneUsed).put("quota_bytes", qLimit)
        httpCall("$pcBase/api/phone_quota", pcPin, body)
        val st = httpCall("$pcBase/api/status", pcPin)
        if (st != null && st.optBoolean("ok")) {
            syncConnected = true; syncStatus = "🟢 متصل بالكمبيوتر ($pcIp)"
            pcQuotaJson = st.optJSONObject("quota")
            pcQuotaJson?.let { pcShareIn = it.optDouble("share", 10.0).toString() }
            st.optJSONObject("quran")?.let { q ->
                val pg = q.optInt("page", qPage); val bm = q.optInt("bookmark", qBm)
                if (pg in 1..604 && pg != qPage) { qPage = pg; qPageInput = pg.toString() }
                if (bm in 1..604) qBm = bm
            }
            st.optJSONObject("prayer")?.let { pr ->
                pr.optJSONObject("timings")?.let { tm -> prayerTimes = FARD_MAP.associate { (k, _) -> k to tm.optString(k, "--:--") } }
                pr.optJSONObject("fard_done")?.let { fd -> fardDone = FARD_MAP.associate { (k, _) -> k to fd.optBoolean(k, false) } }
            }
            st.optJSONArray("tasks")?.let { arr ->
                tasks = (0 until arr.length()).map { arr.getJSONObject(it).let { o -> o.optString("Text") to o.optBoolean("Done") } }
            }
            if (notes.isBlank()) notes = st.optString("notes", "")
        } else {
            syncConnected = false; syncStatus = "🔴 تعذّر الاتصال بالكمبيوتر"
        }
    }

    // عدّاد ثانية بثانية (النت + مؤقت المذاكرة)
    LaunchedEffect(Unit) {
        var lastRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
        var lastTx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
        var ticks = 0
        while (true) {
            delay(1000)
            val rx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L)
            val tx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
            val dr = if (rx >= lastRx) rx - lastRx else rx
            val dt = if (tx >= lastTx) tx - lastTx else tx
            lastRx = rx; lastTx = tx
            val mon = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
            if (prefs.getString("p_month", "") != mon) { phoneUsed = 0L; warnShown = false; prefs.edit().putString("p_month", mon).apply() }
            phoneUsed += when (phoneDir) { "down" -> dr; "up" -> dt; else -> dr + dt }

            if (timerRunning && timerSec > 0) {
                timerSec--
                if (timerSec == 0) {
                    playBeep()
                    val totC = cyclesTotal.toIntOrNull()?.coerceAtLeast(1) ?: 4
                    if (!isBreak) {
                        if (curCycle >= totC) { timerRunning = false; locked = false; Toast.makeText(ctx, "🎉 خلصت كل الدورات!", Toast.LENGTH_LONG).show() }
                        else { isBreak = true; timerSec = (breakMin.toIntOrNull() ?: 10) * 60 }
                    } else {
                        curCycle++; isBreak = false; timerSec = (studyMin.toIntOrNull() ?: 50) * 60
                    }
                }
            }
            ticks++
            if (ticks % 5 == 0) { savePrefs(); if (autoSync) syncWithPc() }
        }
    }

    // عدّاد كود فك القفل (10 ثواني)
    LaunchedEffect(showUnlock, unlockStep) {
        if (showUnlock) {
            unlockLeftSec = 10
            while (unlockLeftSec > 0 && showUnlock) { delay(1000); unlockLeftSec-- }
            if (showUnlock && unlockLeftSec <= 0) {
                showUnlock = false
                Toast.makeText(ctx, "انتهى وقت الكود! جرّب تاني", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // جلب مواقيت الصلاة عند الفتح لو مش محملة
    LaunchedEffect(Unit) {
        if (prayerTimes.isEmpty()) withContext(Dispatchers.IO) {
            try {
                val dt = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())
                val tm = JSONObject(URL("http://api.aladhan.com/v1/timingsByCity/$dt?city=Cairo&country=Egypt&method=5").readText()).getJSONObject("data").getJSONObject("timings")
                prayerTimes = FARD_MAP.associate { (k, _) -> k to tm.optString(k, "--").take(5) }
            } catch (_: Exception) {}
        }
    }

    // تحميل صفحة المصحف
    LaunchedEffect(qPage, pcBase, pcPin) {
        qLoading = true; qBmp = loadMushafBmp(ctx, qPage, pcBase, pcPin); qLoading = false; savePrefs()
        if (qPage < 604) scope.launch { loadMushafBmp(ctx, qPage + 1, pcBase, pcPin) }
    }

    CompositionLocalProvider(LocalContentColor provides pal.txt) {
        Surface(Modifier.fillMaxSize(), color = pal.bg) {
            Column(Modifier.fillMaxSize()) {
                // Header
                Row(Modifier.fillMaxWidth().background(pal.card).padding(horizontal = 14.dp, vertical = 10), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("FOCUS LOCK XPLUS", color = pal.grn, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(if (syncConnected) "🟢 متصل بالكمبيوتر" else "📱 وضع مستقل", color = pal.dim, fontSize = 11.sp)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (locked) Text("🔒 مقفول", color = pal.red, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        OutlinedButton(onClick = { isDark = !isDark; savePrefs() }, border = BorderStroke(1.dp, pal.amb), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2)) {
                            Text(if (isDark) "☀️" else "🌙", fontSize = 16.sp)
                        }
                    }
                }
                Box(Modifier.fillMaxWidth().height(2.dp).background(pal.grn))

                // المحتوى
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    when (tab) {
                        // 0: المذاكرة والمهام
                        0 -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CardBox(pal) {
                                Text(if (isBreak) "☕ وقت الاستراحة" else "🎯 وضع المذاكرة (دورة $curCycle / $cyclesTotal)", color = if (isBreak) pal.amb else pal.grn, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("%02d:%02d".format(timerSec / 60, timerSec % 60), color = pal.txt, fontSize = 46.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                                if (!locked) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(studyMin, { studyMin = it; timerSec = (it.toIntOrNull() ?: 50) * 60 }, label = { Text("مذاكرة") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(breakMin, { breakMin = it }, label = { Text("بريك") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(cyclesTotal, { cyclesTotal = it }, label = { Text("دورات") }, modifier = Modifier.weight(1f), singleLine = true)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (!locked) {
                                        Button(onClick = {
                                            curCycle = 1; isBreak = false; timerSec = (studyMin.toIntOrNull() ?: 50) * 60
                                            timerRunning = true; locked = true
                                        }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("▶ ابدأ القفل والمذاكرة", color = Color.White) }
                                    } else {
                                        OutlinedButton(onClick = {
                                            unlockStep = 1; unlockIn = ""; unlockCode = randCode(); showUnlock = true
                                        }, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, pal.red)) { Text("🔓 إلغاء القفل (كودين)", color = pal.red) }
                                    }
                                }
                            }
                            CardBox(pal) {
                                Text("✅ المهام", color = pal.cyn, fontWeight = FontWeight.Bold)
                                Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(newTask, { newTask = it }, placeholder = { Text("اكتب مهمة...") }, modifier = Modifier.weight(1f), singleLine = true)
                                    Button(onClick = {
                                        val t = newTask.trim()
                                        if (t.isNotEmpty()) {
                                            tasks = tasks + (t to false); newTask = ""
                                            if (syncConnected) scope.launch { httpCall("$pcBase/api/app", pcPin, JSONObject().put("action", "add_task").put("text", t)) }
                                        }
                                    }, colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("+", color = Color.White) }
                                }
                                tasks.forEachIndexed { idx, (txt, done) ->
                                    Row(Modifier.fillMaxWidth().clickable {
                                        tasks = tasks.toMutableList().also { it[idx] = txt to !done }
                                        if (syncConnected) scope.launch { httpCall("$pcBase/api/app", pcPin, JSONObject().put("action", "toggle_task").put("index", idx)) }
                                    }.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(done, {
                                            tasks = tasks.toMutableList().also { it[idx] = txt to !done }
                                            if (syncConnected) scope.launch { httpCall("$pcBase/api/app", pcPin, JSONObject().put("action", "toggle_task").put("index", idx)) }
                                        })
                                        Text(txt, color = if (done) pal.dim else pal.txt, textDecoration = if (done) TextDecoration.LineThrough else null)
                                    }
                                }
                            }
                            CardBox(pal) {
                                Text("📝 ملاحظات", color = pal.pur, fontWeight = FontWeight.Bold)
                                OutlinedTextField(notes, { notes = it }, modifier = Modifier.fillMaxWidth().height(90.dp))
                                Spacer(Modifier.height(6.dp))
                                Button(onClick = {
                                    savePrefs()
                                    if (syncConnected) scope.launch { httpCall("$pcBase/api/app", pcPin, JSONObject().put("action", "save_notes").put("notes", notes)) }
                                    Toast.makeText(ctx, "تم الحفظ ✔", Toast.LENGTH_SHORT).show()
                                }, colors = ButtonDefaults.buttonColors(containerColor = pal.cyn)) { Text("💾 حفظ ومزامنة", color = Color.White) }
                            }
                        }

                        // 1: حصة الإنترنت (الموبايل + الكمبيوتر)
                        1 -> {
                            val limitGb = phoneShareGb.toDoubleOrNull()?.coerceAtLeast(0.1) ?: 5.0
                            val usedGb = phoneUsed / 1073741824.0
                            val pct = (usedGb / limitGb * 100.0).coerceAtMost(100.0)
                            val wPct = phoneWarnPct.toDoubleOrNull() ?: 80.0
                            val barCol = if (pct >= 100.0) pal.red else if (pct >= wPct) pal.amb else pal.grn
                            if (pct >= wPct && !warnShown) { warnShown = true; Toast.makeText(ctx, "⚠ وصلت ${pct.toInt()}% من حصة الموبايل!", Toast.LENGTH_LONG).show() }

                            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                CardBox(pal) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("📱 حصة الموبايل", color = pal.grn, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Text("%.1f%%".format(pct), color = barCol, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    LinearProgressIndicator(progress = { (pct / 100.0).toFloat() }, modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(99.dp)), color = barCol, trackColor = pal.inp)
                                    Spacer(Modifier.height(8.dp))
                                    Text("استهلاك الموبايل: %.3f من %.2f جيجا  •  متبقي %.3f جيجا".format(usedGb, limitGb, (limitGb - usedGb).coerceAtLeast(0.0)), color = pal.txt, fontSize = 13.sp)
                                    Spacer(Modifier.height(8.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        OutlinedTextField(phoneShareGb, { phoneShareGb = it; savePrefs() }, label = { Text("الحصة GB") }, modifier = Modifier.weight(1f), singleLine = true)
                                        OutlinedTextField(phoneWarnPct, { phoneWarnPct = it; savePrefs() }, label = { Text("تنبيه %") }, modifier = Modifier.weight(1f), singleLine = true)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        listOf("both" to "الكل", "down" to "تنزيل", "up" to "رفع").forEach { (k, lbl) ->
                                            OutlinedButton(onClick = { phoneDir = k; savePrefs() }, modifier = Modifier.weight(1f), border = BorderStroke(1.dp, if (phoneDir == k) pal.grn else pal.brd)) {
                                                Text(lbl, color = if (phoneDir == k) pal.grn else pal.dim)
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Button(onClick = { phoneUsed = 0L; warnShown = false; savePrefs() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = pal.amb)) { Text("🔄 تصفير استهلاك الموبايل", color = Color.White) }
                                }

                                // التحكم في حصة الكمبيوتر
                                CardBox(pal) {
                                    Text("💻 حصة الكمبيوتر (تحكم عن بُعد)", color = pal.cyn, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    val pq = pcQuotaJson
                                    if (pq == null) {
                                        Text("وصّل بالكمبيوتر من تبويب 'الربط' للتحكم في نت وحصة الكمبيوتر.", color = pal.dim, fontSize = 13.sp)
                                    } else {
                                        val pPct = pq.optDouble("pct", 0.0)
                                        val blk = pq.optBoolean("blocked", false)
                                        Text((if (blk) "🔴 النت مقطوع" else "🟢 النت شغال") + " • %.1f%%".format(pPct), color = if (blk) pal.red else pal.grn, fontWeight = FontWeight.Bold)
                                        LinearProgressIndicator(progress = { (pPct / 100.0).toFloat().coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(10.dp).padding(vertical = 4.dp), color = if (blk) pal.red else pal.cyn, trackColor = pal.inp)
                                        Text("الكمبيوتر: ${pq.optDouble("used_gb")} / ${pq.optDouble("quota_gb")} GB  |  المجموع (PC+موبايل): ${pq.optDouble("combined_used_gb")} GB", color = pal.txt, fontSize = 13.sp)
                                        Spacer(Modifier.height(8.dp))
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Button(onClick = { scope.launch { httpCall("$pcBase/api/quota", pcPin, JSONObject().put("action", "enable_net")); syncWithPc() } }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("⚡ تشغيل", color = Color.White) }
                                            Button(onClick = { scope.launch { httpCall("$pcBase/api/quota", pcPin, JSONObject().put("action", "disable_net")); syncWithPc() } }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = pal.red)) { Text("⛔ قطع", color = Color.White) }
                                            OutlinedButton(onClick = { scope.launch { httpCall("$pcBase/api/quota", pcPin, JSONObject().put("action", "reset")); syncWithPc() } }, modifier = Modifier.weight(1f)) { Text("🔄 تصفير", color = pal.amb) }
                                        }
                                        Spacer(Modifier.height(6.dp))
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                            OutlinedTextField(pcShareIn, { pcShareIn = it }, label = { Text("تعديل حصة PC") }, modifier = Modifier.weight(1f), singleLine = true)
                                            Button(onClick = { scope.launch { httpCall("$pcBase/api/quota", pcPin, JSONObject().put("share", pcShareIn.toDoubleOrNull() ?: 10.0)); syncWithPc() } }, colors = ButtonDefaults.buttonColors(containerColor = pal.cyn)) { Text("حفظ", color = Color.White) }
                                        }
                                    }
                                }
                            }
                        }

                        // 2: المصحف السريع (604 صفحة)
                        2 -> {
                            var showSurahMenu by remember { mutableStateOf(false) }
                            var showJuzMenu by remember { mutableStateOf(false) }
                            fun goMushaf(pg: Int) {
                                val p = pg.coerceIn(1, 604); qPage = p; qPageInput = p.toString()
                                if (syncConnected) scope.launch { httpCall("$pcBase/api/quran/sync", pcPin, JSONObject().put("page", p)) }
                            }
                            Column(Modifier.fillMaxSize().padding(8.dp)) {
                                CardBox(pal) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedButton(onClick = { goMushaf(qPage - 1) }) { Text("▶ السابقة", color = pal.cyn) }
                                        Text("صفحة $qPage / 604", color = pal.grn, fontWeight = FontWeight.Bold)
                                        OutlinedButton(onClick = { goMushaf(qPage + 1) }) { Text("التالية ◀", color = pal.cyn) }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                        OutlinedTextField(qPageInput, { qPageInput = it }, modifier = Modifier.width(72.dp), singleLine = true)
                                        Button(onClick = { goMushaf(qPageInput.toIntOrNull() ?: qPage) }, colors = ButtonDefaults.buttonColors(containerColor = pal.grn), contentPadding = PaddingValues(horizontal = 10.dp)) { Text("انتقال", color = Color.White, fontSize = 12.sp) }
                                        Box {
                                            OutlinedButton(onClick = { showSurahMenu = true }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("السورة", fontSize = 12.sp) }
                                            DropdownMenu(showSurahMenu, { showSurahMenu = false }, modifier = Modifier.heightIn(max = 320.dp)) {
                                                SURAHS.forEachIndexed { idx, nm -> DropdownMenuItem(text = { Text("${idx + 1}. $nm") }, onClick = { showSurahMenu = false; scope.launch { fetchSurahPage(idx + 1)?.let { goMushaf(it) } } }) }
                                            }
                                        }
                                        Box {
                                            OutlinedButton(onClick = { showJuzMenu = true }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("الجزء", fontSize = 12.sp) }
                                            DropdownMenu(showJuzMenu, { showJuzMenu = false }, modifier = Modifier.heightIn(max = 320.dp)) {
                                                JUZ_PAGES.forEachIndexed { idx, pg -> DropdownMenuItem(text = { Text("الجزء ${idx + 1}") }, onClick = { showJuzMenu = false; goMushaf(pg) }) }
                                            }
                                        }
                                    }
                                    Spacer(Modifier.height(4.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        OutlinedButton(onClick = { qZoom = (qZoom + 0.3f).coerceAtMost(2.5f) }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("🔍+", fontSize = 12.sp) }
                                        OutlinedButton(onClick = { qZoom = (qZoom - 0.3f).coerceAtLeast(1f) }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("🔍-", fontSize = 12.sp) }
                                        OutlinedButton(onClick = { qBm = qPage; savePrefs(); if (syncConnected) scope.launch { httpCall("$pcBase/api/quran/sync", pcPin, JSONObject().put("bookmark", qPage)) }; Toast.makeText(ctx, "تم حفظ العلامة ص$qBm", Toast.LENGTH_SHORT).show() }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("🔖 حفظ", color = pal.amb, fontSize = 12.sp) }
                                        OutlinedButton(onClick = { goMushaf(qBm) }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("📖 ($qBm)", color = pal.cyn, fontSize = 12.sp) }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Box(Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFFFAF3E0)).border(2.dp, pal.grn, RoundedCornerShape(10.dp)), contentAlignment = Alignment.Center) {
                                    val b = qBmp
                                    if (qLoading) CircularProgressIndicator(color = pal.grn)
                                    else if (b != null) {
                                        Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).horizontalScroll(rememberScrollState()), contentAlignment = Alignment.TopCenter) {
                                            val mod = if (qZoom <= 1.05f) Modifier.fillMaxWidth().aspectRatio(b.width.toFloat() / b.height.toFloat())
                                            else Modifier.width((360 * qZoom).dp).aspectRatio(b.width.toFloat() / b.height.toFloat())
                                            Image(bitmap = b.asImageBitmap(), contentDescription = "صفحة $qPage", modifier = mod, contentScale = ContentScale.FillWidth)
                                        }
                                    } else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("⚠ تعذّر تحميل الصفحة", color = pal.red, fontWeight = FontWeight.Bold)
                                        Button(onClick = { val p = qPage; qPage = if (p == 1) 2 else 1; qPage = p }) { Text("إعادة المحاولة") }
                                    }
                                }
                            }
                        }

                        // 3: القسم الديني
                        3 -> Column(Modifier.fillMaxSize().padding(10.dp)) {
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("🕌 الصلاة", "🌙 السنن", "📿 الأذكار", "🤲 بعد الصلاة", "🔢 السبحة", "📜 حديث").forEachIndexed { idx, t ->
                                    Button(onClick = { dinSubTab = idx }, colors = ButtonDefaults.buttonColors(containerColor = if (dinSubTab == idx) pal.grn else pal.inp)) {
                                        Text(t, color = if (dinSubTab == idx) Color.White else pal.txt, fontSize = 12.sp)
                                    }
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                when (dinSubTab) {
                                    0 -> {
                                        CardBox(pal) {
                                            Text("🕌 مواقيت الصلاة ومتابعة الفروض", color = pal.grn, fontWeight = FontWeight.Bold)
                                            Spacer(Modifier.height(6.dp))
                                            FARD_MAP.forEach { (k, nm) ->
                                                val ok = fardDone[k] == true
                                                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                    Text("$nm  (${prayerTimes[k] ?: "--:--"})", fontWeight = FontWeight.Bold)
                                                    Button(onClick = {
                                                        fardDone = fardDone.toMutableMap().also { it[k] = !ok }
                                                        if (syncConnected) scope.launch { httpCall("$pcBase/api/islamic", pcPin, JSONObject().put("action", "toggle_fard").put("key", k)) }
                                                    }, colors = ButtonDefaults.buttonColors(containerColor = if (ok) pal.grn else pal.inp)) {
                                                        Text(if (ok) "✅ صليت" else "⬜ لم أصلِّ", color = if (ok) Color.White else pal.dim)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    1 -> CardBox(pal) {
                                        Text("🌙 السنن الرواتب والنوافل", color = pal.pur, fontWeight = FontWeight.Bold)
                                        SUNNAH_LIST.forEach { s ->
                                            val ok = sunnahDone.contains(s)
                                            Row(Modifier.fillMaxWidth().clickable { sunnahDone = if (ok) sunnahDone - s else sunnahDone + s }.padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text(s); Text(if (ok) "✅" else "⬜", fontSize = 18.sp)
                                            }
                                        }
                                    }
                                    2, 3 -> {
                                        val isAfter = dinSubTab == 3
                                        val sections = if (isAfter) listOf("after" to ("🤲 أذكار بعد الصلاة" to AZKAR_AFTER)) else listOf("sabah" to ("🌅 أذكار الصباح" to AZKAR_SABAH), "masa" to ("🌙 أذكار المساء" to AZKAR_MASA))
                                        sections.forEach { (pre, pair) ->
                                            val (hdr, list) = pair
                                            CardBox(pal) {
                                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                    Text(hdr, color = pal.grn, fontWeight = FontWeight.Bold)
                                                    OutlinedButton(onClick = { azkarDone = azkarDone.filterKeys { !it.startsWith(pre) } }) { Text("↺ تصفير", color = pal.amb, fontSize = 11.sp) }
                                                }
                                                list.forEachIndexed { i, (txt, target) ->
                                                    val key = "${pre}_$i"; val c = azkarDone[key] ?: 0
                                                    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                        Text(txt, modifier = Modifier.weight(1f).padding(end = 8), fontSize = 14.sp)
                                                        Button(onClick = { azkarDone = azkarDone.toMutableMap().also { it[key] = c + 1 } }, colors = ButtonDefaults.buttonColors(containerColor = if (c >= target) pal.grn else pal.inp)) {
                                                            Text("$c / $target", color = if (c >= target) Color.White else pal.cyn)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    4 -> {
                                        val (tText, tTarget) = TASBEEH_TYPES[tasIdx % TASBEEH_TYPES.size]
                                        var showTasMenu by remember { mutableStateOf(false) }
                                        CardBox(pal) {
                                            Box {
                                                OutlinedButton(onClick = { showTasMenu = true }, modifier = Modifier.fillMaxWidth()) { Text("الذكر: $tText (×$tTarget)") }
                                                DropdownMenu(showTasMenu, { showTasMenu = false }) {
                                                    TASBEEH_TYPES.forEachIndexed { idx, (nm, tg) -> DropdownMenuItem(text = { Text("$nm (×$tg)") }, onClick = { tasIdx = idx; tasCnt = 0; showTasMenu = false; savePrefs() }) }
                                                }
                                            }
                                            Spacer(Modifier.height(12.dp))
                                            Text(tText, color = pal.grn, fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                                            Text("$tasCnt / $tTarget", color = pal.cyn, fontSize = 18.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                                            Spacer(Modifier.height(8.dp))
                                            LinearProgressIndicator(progress = { (tasCnt.toFloat() / tTarget).coerceIn(0f, 1f) }, modifier = Modifier.fillMaxWidth().height(12.dp).clip(RoundedCornerShape(99.dp)), color = pal.grn, trackColor = pal.inp)
                                            Spacer(Modifier.height(14.dp))
                                            // سبحة صامتة تماماً بدون أي صوت
                                            Button(onClick = {
                                                tasCnt++; tasTot++
                                                if (tasCnt >= tTarget) { tasCnt = 0; tasRounds++; tasIdx = (tasIdx + 1) % TASBEEH_TYPES.size }
                                                savePrefs()
                                                if (syncConnected) scope.launch { httpCall("$pcBase/api/islamic", pcPin, JSONObject().put("action", "tasbeeh_tap")) }
                                            }, modifier = Modifier.fillMaxWidth().height(110.dp), colors = ButtonDefaults.buttonColors(containerColor = pal.grn), shape = RoundedCornerShape(14.dp)) {
                                                Text("اضغط للتسبيح\n$tasCnt / $tTarget", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                                            }
                                            Spacer(Modifier.height(10.dp))
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                                Text("الإجمالي: $tasTot • الحلقات: $tasRounds", color = pal.dim)
                                                OutlinedButton(onClick = { tasCnt = 0; savePrefs() }) { Text("↺ الحلقة", color = pal.amb) }
                                            }
                                        }
                                    }
                                    5 -> CardBox(pal) {
                                        val h = HADITHS[hadithIdx % HADITHS.size]
                                        Text("📖 حديث اليوم", color = pal.grn, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Spacer(Modifier.height(12.dp))
                                        Text(h, fontSize = 18.sp, lineHeight = 28.sp)
                                        Spacer(Modifier.height(14.dp))
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Button(onClick = { hadithIdx++ }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("حديث جديد", color = Color.White) }
                                            OutlinedButton(onClick = { copyText(ctx, "hadith", h) }, modifier = Modifier.weight(1f)) { Text("📋 نسخ", color = pal.cyn) }
                                        }
                                    }
                                }
                            }
                        }

                        // 4: ربط الهاتف بالكمبيوتر
                        4 -> Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            CardBox(pal) {
                                Text("📱 ربط الأندرويد بالكمبيوتر (Wi-Fi Sync)", color = pal.pur, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text(syncStatus, color = if (syncConnected) pal.grn else pal.amb, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                OutlinedTextField(pcIp, { pcIp = it; savePrefs() }, label = { Text("IP الكمبيوتر (مثال: 192.168.1.5)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                Spacer(Modifier.height(6.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedTextField(pcPort, { pcPort = it; savePrefs() }, label = { Text("البورت") }, modifier = Modifier.weight(1f), singleLine = true)
                                    OutlinedTextField(pcPin, { pcPin = it.take(6); savePrefs() }, label = { Text("PIN (6 أرقام)") }, modifier = Modifier.weight(1f), singleLine = true)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(autoSync, { autoSync = it; savePrefs() })
                                    Text("مزامنة تلقائية كل 5 ثواني (النت والمصحف والمهام والصلوات)")
                                }
                                Button(onClick = { savePrefs(); scope.launch { syncWithPc() } }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) {
                                    Text("🔗 اتصال ومزامنة الآن", color = Color.White)
                                }
                            }
                            CardBox(pal) {
                                Text("💡 طريقة الربط في ثانيتين:", color = pal.cyn, fontWeight = FontWeight.Bold)
                                Text("1) افتح FocusLock XPLUS على الكمبيوتر وأدخل تبويب (📱 ربط الهاتف).\n2) اضغط (🛡 فتح المنفذ بالفايروول) لو أول مرة.\n3) اكتب الـ IP وكود الـ PIN هنا واضغط اتصال (لازم نفس شبكة الواي فاي).", color = pal.dim, fontSize = 13.sp)
                            }
                        }
                    }
                }

                // Bottom Navigation
                Box(Modifier.fillMaxWidth().height(1.dp).background(pal.brd))
                Row(Modifier.fillMaxWidth().background(pal.card).padding(vertical = 4)) {
                    listOf("🎯\nالمذاكرة", "🌐\nالحصة", "📖\nالمصحف", "🕌\nالدين", "📱\nالربط").forEachIndexed { idx, label ->
                        val sel = tab == idx
                        Column(Modifier.weight(1f).clickable { if (!locked || idx == 0) tab = idx else Toast.makeText(ctx, "اقفل وضع التركيز أولاً!", Toast.LENGTH_SHORT).show() }.padding(vertical = 6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(label, color = if (sel) pal.grn else pal.dim, fontSize = 11.sp, fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal, textAlign = TextAlign.Center, lineHeight = 14.sp)
                        }
                    }
                }
            }

            // نافذة كودين فك القفل
            if (showUnlock) {
                AlertDialog(
                    onDismissRequest = {},
                    containerColor = pal.card,
                    title = { Text("🔓 كود الإلغاء رقم $unlockStep من 2", color = pal.red, fontWeight = FontWeight.Bold) },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Text(unlockCode, color = pal.red, fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp)
                            Text("باقي $unlockLeftSec ثانية", color = pal.amb, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            OutlinedTextField(unlockIn, { unlockIn = it.uppercase() }, placeholder = { Text("اكتب الكود هنا") }, singleLine = true)
                        }
                    },
                    confirmButton = {
                        Button(onClick = {
                            if (unlockIn.trim().equals(unlockCode, ignoreCase = true)) {
                                if (unlockStep == 1) { unlockStep = 2; unlockIn = ""; unlockCode = randCode() }
                                else { showUnlock = false; locked = false; timerRunning = false }
                            } else {
                                showUnlock = false; Toast.makeText(ctx, "كود غلط!", Toast.LENGTH_SHORT).show()
                            }
                        }, colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("تحقق", color = Color.White) }
                    },
                    dismissButton = { OutlinedButton(onClick = { showUnlock = false }) { Text("إلغاء") } }
                )
            }
        }
    }
}

@Composable
fun CardBox(pal: Pal, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(pal.card).border(1.dp, pal.brd, RoundedCornerShape(12.dp)).padding(12.dp),
        content = content
    )
}
