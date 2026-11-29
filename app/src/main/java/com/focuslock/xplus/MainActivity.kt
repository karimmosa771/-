package com.focuslock.xplus

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.media.ToneGenerator
import android.net.TrafficStats
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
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

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { FocusLockApp() } }
    }
}

@Composable
fun CardBox(pal: Pal, content: @Composable ColumnScope.() -> Unit) {
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(pal.card).border(1.dp, pal.brd, RoundedCornerShape(12.dp)).padding(12.dp), content = content)
}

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

fun normalizeUrl(raw: String): String {
    val u = raw.trim(); if (u.isEmpty()) return ""
    return if (u.startsWith("http://") || u.startsWith("https://")) u else "https://$u"
}
fun extractHost(raw: String): String {
    val u = normalizeUrl(raw); if (u.isEmpty()) return ""
    return try { (Uri.parse(u).host ?: "").lowercase().removePrefix("www.") } catch (_: Exception) { "" }
}
fun extractPlaylistId(raw: String): String? {
    val s = raw.trim(); if (s.isEmpty()) return null
    Regex("[?&]list=([A-Za-z0-9_-]+)").find(s)?.let { return it.groupValues[1] }
    return if (Regex("^[A-Za-z0-9_-]{10,}$").matches(s)) s else null
}
fun buildPlayerHtml(playlists: List<Pair<String, String>>): String {
    val arr = JSONArray().apply { playlists.forEach { (n, id) -> put(JSONObject().put("n", n).put("id", id)) } }
    return """<!doctype html><html lang="ar" dir="rtl"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><style>html,body{margin:0;height:100%;background:#0b1120;color:#f1f5f9;font-family:sans-serif;display:flex;flex-direction:column}#bar{display:flex;gap:6px;padding:8px;background:#131c31;border-bottom:2px solid #10b981;overflow-x:auto}#bar button{padding:8px 12px;border:1px solid #10b981;border-radius:6px;background:#1b2742;color:#10b981;font-weight:bold}#bar button.on{background:#10b981;color:#0b1120}#wrap{flex:1}iframe{width:100%;height:100%;border:0}</style></head><body><div id="bar"></div><div id="wrap"></div><script>var PL=$arr;function load(i){PL.forEach(function(_,k){document.getElementById('b'+k).className=(k==i?'on':'')});document.getElementById('wrap').innerHTML='<iframe allow="autoplay; encrypted-media; fullscreen" allowfullscreen src="https://www.youtube.com/embed/videoseries?list='+PL[i].id+'"></iframe>';}PL.forEach(function(p,i){var b=document.createElement('button');b.id='b'+i;b.textContent=p.n;b.onclick=function(){load(i)};document.getElementById('bar').appendChild(b);});if(PL.length)load(0);</script></body></html>"""
}
fun isUrlAllowedInStudy(urlStr: String, allowedDomains: List<String>, blockedDomains: List<String>, allowedPlaylists: List<String>): Boolean {
    if (urlStr.startsWith("about:") || urlStr.startsWith("data:") || urlStr.startsWith("blob:")) return true
    val uri = try { Uri.parse(urlStr) } catch (_: Exception) { return false }
    val host = (uri.host ?: "").lowercase().removePrefix("www.")
    if (host.isEmpty() || host == "127.0.0.1") return true
    if (blockedDomains.any { b -> b.isNotBlank() && (host == b || host.endsWith(".$b")) }) return false
    if (host.endsWith("youtube.com") || host == "youtu.be" || host.endsWith("youtube-nocookie.com")) {
        val listId = uri.getQueryParameter("list") ?: ""
        val path = uri.path ?: ""
        return (listId.isNotEmpty() && allowedPlaylists.contains(listId)) || (path.startsWith("/embed") && allowedPlaylists.isEmpty())
    }
    if (host.endsWith("googlevideo.com") || host.endsWith("ytimg.com")) return allowedPlaylists.isNotEmpty()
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
            connectTimeout = 4000; readTimeout = 6000
            setRequestProperty("X-Pin", pin); setRequestProperty("Content-Type", "application/json; charset=utf-8")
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
        try {
            val j = JSONObject(URL(u).readText())
            if (j.optInt("code") == 200) { val pg = j.getJSONObject("data").getInt("page"); cache.put(surahNum.toString(), pg); cf.writeText(cache.toString()); return@withContext pg }
        } catch (_: Exception) {}
    }; null
}

suspend fun loadMushafBmp(ctx: Context, page: Int, pcBase: String, pin: String): Bitmap? = withContext(Dispatchers.IO) {
    synchronized(MEM_MUSHAF) { MEM_MUSHAF[page]?.let { return@withContext it } }
    val f = File(File(ctx.filesDir, "mushaf").apply { mkdirs() }, "p_%03d.png".format(page))
    if (f.exists() && f.length() > 2000) BitmapFactory.decodeFile(f.absolutePath)?.let { bmp -> synchronized(MEM_MUSHAF) { MEM_MUSHAF[page] = bmp; if (MEM_MUSHAF.size > 12) MEM_MUSHAF.remove(MEM_MUSHAF.keys.first()) }; return@withContext bmp }
    val urls = buildList {
        if (pcBase.isNotBlank() && pin.length == 6) add("$pcBase/api/quran/img/$page.png?pin=$pin")
        add("https://quran.islam-db.com/data/pages/quranpages_1024/images/page%03d.png".format(page))
        add("https://android.quran.com/data/width_1024/page%03d.png".format(page))
        add("https://assets.iqraquran.com/mushaf/v1/classic/page%03d.png".format(page))
    }
    for (u in urls) {
        try {
            val c = (URL(u).openConnection() as HttpURLConnection).apply { connectTimeout = 4500; readTimeout = 7000; setRequestProperty("User-Agent", "FocusLockAndroid") }
            if (c.responseCode == 200) {
                val b = c.inputStream.readBytes()
                if (b.size > 2000) { f.writeBytes(b); BitmapFactory.decodeByteArray(b, 0, b.size)?.let { bmp -> synchronized(MEM_MUSHAF) { MEM_MUSHAF[page] = bmp; if (MEM_MUSHAF.size > 12) MEM_MUSHAF.remove(MEM_MUSHAF.keys.first()) }; return@withContext bmp } }
            }
        } catch (_: Exception) {}
    }; null
}

fun parseSubjects(raw: String): List<SubjectItem> = try { val a = JSONArray(raw); (0 until a.length()).map { a.getJSONObject(it).let { o -> SubjectItem(o.optString("n"), o.optString("u")) } } } catch (_: Exception) { emptyList() }
fun dumpSubjects(list: List<SubjectItem>) = JSONArray().apply { list.forEach { put(JSONObject().put("n", it.name).put("u", it.url)) } }.toString()
fun parseSchedule(raw: String): List<Pair<String, String>> = try { val a = JSONArray(raw); (0..6).map { i -> if (i < a.length()) a.getJSONObject(i).let { it.optString("s1") to it.optString("s2") } else "" to "" } } catch (_: Exception) { List(7) { "" to "" } }
fun dumpSchedule(list: List<Pair<String, String>>) = JSONArray().apply { list.forEach { (a, b) -> put(JSONObject().put("s1", a).put("s2", b)) } }.toString()
fun parseAlarms(raw: String): List<AlarmItem> = try { val a = JSONArray(raw); (0 until a.length()).map { a.getJSONObject(it).let { o -> AlarmItem(o.optString("id"), o.optString("lbl"), o.optInt("h"), o.optInt("m"), o.optString("md", "Daily"), o.optInt("dm"), o.optBoolean("en", true), o.optString("lf"), o.optLong("snz")) } } } catch (_: Exception) { emptyList() }
fun dumpAlarms(list: List<AlarmItem>) = JSONArray().apply { list.forEach { put(JSONObject().put("id", it.id).put("lbl", it.label).put("h", it.hour24).put("m", it.minute).put("md", it.mode).put("dm", it.daysMask).put("en", it.enabled).put("lf", it.lastFired).put("snz", it.snoozeUntil)) } }.toString()

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun FocusLockApp() {
    val ctx = LocalContext.current; val prefs = remember { ctx.getSharedPreferences("fl_xplus", Context.MODE_PRIVATE) }; val scope = rememberCoroutineScope()
    var isDark by remember { mutableStateOf(prefs.getBoolean("dark", true)) }; val pal = if (isDark) DarkPal else LightPal
    var tab by remember { mutableIntStateOf(0) }

    // إعدادات الجلسة والمتصفح والمنصة والحظر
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

    var subjects by remember { mutableStateOf(parseSubjects(prefs.getString("subjects", "[]") ?: "[]")) }
    var schedule by remember { mutableStateOf(parseSchedule(prefs.getString("schedule", "[]") ?: "[]")) }
    val todayIdx = remember { todayWeekdayIdx() }
    var selSub1 by remember { mutableStateOf(schedule[todayIdx].first) }
    var selSub2 by remember { mutableStateOf(schedule[todayIdx].second) }
    var studyLogs by remember { mutableStateOf(try { JSONObject(prefs.getString("logs", "{}") ?: "{}") } catch (_: Exception) { JSONObject() }) }

    var curCycle by remember { mutableIntStateOf(1) }
    var timerSec by remember { mutableIntStateOf((studyMin.toIntOrNull() ?: 50) * 60) }
    var timerRunning by remember { mutableStateOf(false) }
    var isBreak by remember { mutableStateOf(false) }; var isLongBrk by remember { mutableStateOf(false) }
    var locked by remember { mutableStateOf(false) }
    var breakStartBytes by remember { mutableLongStateOf(0L) }
    var breakUsedMb by remember { mutableFloatStateOf(0f) }
    var showUnlock by remember { mutableStateOf(false) }; var unlockCode by remember { mutableStateOf("") }
    var unlockIn by remember { mutableStateOf("") }; var unlockStep by remember { mutableIntStateOf(1) }; var unlockLeft by remember { mutableIntStateOf(10) }

    // متصفح المذاكرة المقفل الداخلي
    var browserTitle by remember { mutableStateOf("") }
    var browserLoadUrl by remember { mutableStateOf<String?>(null) }
    var browserHtml by remember { mutableStateOf<String?>(null) }

    // المنبه والمؤقت المستقل
    var alarms by remember { mutableStateOf(parseAlarms(prefs.getString("alarms", "[]") ?: "[]")) }
    var ringingAlarm by remember { mutableStateOf<AlarmItem?>(null) }
    var indTimerTotal by remember { mutableIntStateOf(25 * 60) }; var indTimerRem by remember { mutableIntStateOf(25 * 60) }
    var indTimerRun by remember { mutableStateOf(false) }; var indTimerDoneDlg by remember { mutableStateOf(false) }

    var tasks by remember { mutableStateOf(listOf<Pair<String, Boolean>>()) }; var newTask by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf(prefs.getString("notes", "") ?: "") }

    // ربط الكمبيوتر + حصة النت + سبحة الكمبيوتر (عرض فقط)
    var pcIp by remember { mutableStateOf(prefs.getString("pc_ip", "192.168.1.") ?: "192.168.1.") }
    var pcPort by remember { mutableStateOf(prefs.getString("pc_port", "47655") ?: "47655") }
    var pcPin by remember { mutableStateOf(prefs.getString("pc_pin", "") ?: "") }
    var autoSync by remember { mutableStateOf(prefs.getBoolean("auto_sync", false)) }
    var syncConnected by remember { mutableStateOf(false) }; var syncStatus by remember { mutableStateOf("وضع مستقل (بدون كمبيوتر)") }
    val pcBase = remember(pcIp, pcPort) { if (pcIp.isNotBlank()) "http://${pcIp.trim()}:${pcPort.trim()}" else "" }
    var phoneUsed by remember { mutableLongStateOf(prefs.getLong("p_used", 0L)) }
    var phoneShareGb by remember { mutableStateOf(prefs.getString("p_share", "5.0") ?: "5.0") }
    var phoneWarnPct by remember { mutableStateOf(prefs.getString("p_warn", "80") ?: "80") }
    var phoneDir by remember { mutableStateOf(prefs.getString("p_dir", "both") ?: "both") }
    var warnShown by remember { mutableStateOf(false) }; var pcQuotaJson by remember { mutableStateOf<JSONObject?>(null) }; var pcShareIn by remember { mutableStateOf("10") }
    var pcTasbeehInfo by remember { mutableStateOf("") }

    // المصحف والدين
    var qPage by remember { mutableIntStateOf(prefs.getInt("q_page", 1)) }; var qBm by remember { mutableIntStateOf(prefs.getInt("q_bm", 1)) }
    var qPageIn by remember { mutableStateOf(qPage.toString()) }; var qZoom by remember { mutableFloatStateOf(1f) }
    var qBmp by remember { mutableStateOf<Bitmap?>(null) }; var qLoading by remember { mutableStateOf(false) }; var qReload by remember { mutableIntStateOf(0) }
    var dinSubTab by remember { mutableIntStateOf(0) }; var prayerTimes by remember { mutableStateOf(mapOf<String, String>()) }
    var fardDone by remember { mutableStateOf(mapOf<String, Boolean>()) }; var sunnahDone by remember { mutableStateOf(setOf<String>()) }
    var azkarDone by remember { mutableStateOf(mapOf<String, Int>()) }
    var tasIdx by remember { mutableIntStateOf(prefs.getInt("tas_idx", 0)) }; var tasCnt by remember { mutableIntStateOf(prefs.getInt("tas_cnt", 0)) }
    var tasTot by remember { mutableIntStateOf(prefs.getInt("tas_tot", 0)) }; var tasRounds by remember { mutableIntStateOf(prefs.getInt("tas_rnd", 0)) }
    var hadithIdx by remember { mutableIntStateOf(0) }

    fun savePrefs() {
        prefs.edit().putBoolean("dark", isDark).putString("s_min", studyMin).putString("b_min", breakMin)
            .putString("lb_min", longBreakMin).putString("lb_ev", longBreakEvery).putString("cyc", cyclesTotal).putString("goal", dailyGoal)
            .putString("brk_mb", breakDataMb).putString("browser", browserChoice).putString("study_url", studyUrl)
            .putString("ai_ch", aiChoice).putString("ai_cust", aiCustomUrl).putString("extra_sites", extraSites)
            .putString("blk_sites", blockedSites).putBoolean("strict_blk", strictBlock).putBoolean("lock_back", lockBackBtn)
            .putString("subjects", dumpSubjects(subjects)).putString("schedule", dumpSchedule(schedule)).putString("alarms", dumpAlarms(alarms))
            .putString("logs", studyLogs.toString()).putString("pc_ip", pcIp).putString("pc_port", pcPort).putString("pc_pin", pcPin)
            .putBoolean("auto_sync", autoSync).putLong("p_used", phoneUsed).putString("p_share", phoneShareGb).putString("p_warn", phoneWarnPct)
            .putString("p_dir", phoneDir).putInt("q_page", qPage).putInt("q_bm", qBm).putInt("tas_idx", tasIdx)
            .putInt("tas_cnt", tasCnt).putInt("tas_tot", tasTot).putInt("tas_rnd", tasRounds).putString("notes", notes).apply()
    }

    fun openStudyLink(title: String, url: String?, html: String? = null) {
        val pkg = BROWSER_CHOICES.firstOrNull { it.first == browserChoice }?.second ?: ""
        if (pkg.isNotEmpty() && url != null) {
            try {
                val it = Intent(Intent.ACTION_VIEW, Uri.parse(url)).setPackage(pkg)
                ctx.startActivity(it); return
            } catch (_: Exception) {
                Toast.makeText(ctx, "المتصفح مش مثبت — هيتفتح بالمتصفح الداخلي المقفل", Toast.LENGTH_SHORT).show()
            }
        }
        browserTitle = title; browserLoadUrl = url; browserHtml = html
    }

    fun recordStudyCycle() {
        val td = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        studyLogs = JSONObject(studyLogs.toString()).apply { put(td, optInt(td, 0) + 1) }; savePrefs()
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
            syncConnected = true; syncStatus = "🟢 متصل بالكمبيوتر ($pcIp)"
            pcQuotaJson = st.optJSONObject("quota"); pcQuotaJson?.let { pcShareIn = it.optDouble("share", 10.0).toString() }
            st.optJSONObject("tasbeeh")?.let { ts -> pcTasbeehInfo = "💻 سبحة الكمبيوتر (للعرض فقط): ${ts.optString("text")} (${ts.optInt("count")}/${ts.optInt("target")} • الإجمالي ${ts.optInt("total")})" }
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
        } else { syncConnected = false; syncStatus = "🔴 تعذّر الاتصال بالكمبيوتر"; pcTasbeehInfo = "" }
    }

    LaunchedEffect(Unit) {
        var lRx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L); var lTx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L); var ticks = 0
        while (true) {
            delay(1000)
            val rx = TrafficStats.getTotalRxBytes().coerceAtLeast(0L); val tx = TrafficStats.getTotalTxBytes().coerceAtLeast(0L)
            val dr = if (rx >= lRx) rx - lRx else rx; val dt = if (tx >= lTx) tx - lTx else tx; lRx = rx; lTx = tx
            val mon = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
            if (prefs.getString("p_month", "") != mon) { phoneUsed = 0L; warnShown = false; prefs.edit().putString("p_month", mon).apply() }
            phoneUsed += when (phoneDir) { "down" -> dr; "up" -> dt; else -> dr + dt }

            if (timerRunning && timerSec > 0) {
                timerSec--
                val bCap = breakDataMb.toIntOrNull() ?: 0
                if (isBreak && bCap > 0) {
                    breakUsedMb = ((rx + tx) - breakStartBytes).coerceAtLeast(0L) / 1048576f
                    if (breakUsedMb >= bCap) timerSec = 0
                }
                if (timerSec == 0) {
                    playBeep(); val totC = cyclesTotal.toIntOrNull()?.coerceAtLeast(1) ?: 4
                    if (!isBreak) {
                        recordStudyCycle(); browserLoadUrl = null; browserHtml = null
                        if (curCycle >= totC) { timerRunning = false; locked = false; Toast.makeText(ctx, "🎉 خلصت كل الدورات!", Toast.LENGTH_LONG).show() }
                        else {
                            val ev = longBreakEvery.toIntOrNull()?.coerceAtLeast(1) ?: 2
                            isLongBrk = (curCycle % ev == 0); isBreak = true
                            breakStartBytes = rx + tx; breakUsedMb = 0f
                            timerSec = ((if (isLongBrk) longBreakMin else breakMin).toIntOrNull() ?: 10) * 60
                        }
                    } else { curCycle++; isBreak = false; isLongBrk = false; timerSec = (studyMin.toIntOrNull() ?: 50) * 60 }
                }
            }

            if (indTimerRun && indTimerRem > 0) {
                indTimerRem--; if (indTimerRem == 0) { indTimerRun = false; startAlarmSound(ctx); indTimerDoneDlg = true }
            }

            if (ringingAlarm == null) {
                val now = Calendar.getInstance(); val hh = now.get(Calendar.HOUR_OF_DAY); val mm = now.get(Calendar.MINUTE)
                val nowMin = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(now.time); val nowMs = System.currentTimeMillis(); val ti = todayWeekdayIdx()
                val hit = alarms.firstOrNull { a -> a.enabled && ((a.snoozeUntil > 0L && nowMs >= a.snoozeUntil) || (a.hour24 == hh && a.minute == mm && a.lastFired != nowMin && (a.mode != "Days" || ((a.daysMask and (1 shl ti)) != 0)))) }
                if (hit != null) { alarms = alarms.map { if (it.id == hit.id) it.copy(lastFired = nowMin, snoozeUntil = 0L) else it }; savePrefs(); startAlarmSound(ctx); ringingAlarm = hit }
            }

            ticks++; if (ticks % 5 == 0) { savePrefs(); if (autoSync) syncWithPc() }
        }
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
        qLoading = true; qBmp = loadMushafBmp(ctx, qPage, pcBase, pcPin); qLoading = false; savePrefs()
        listOf(qPage + 1, qPage - 1, qPage + 2).filter { it in 1..604 }.forEach { pg -> scope.launch { loadMushafBmp(ctx, pg, pcBase, pcPin) } }
    }

    // قفل زر الرجوع أثناء الجلسة
    BackHandler(enabled = locked && lockBackBtn && browserLoadUrl == null && browserHtml == null) {
        Toast.makeText(ctx, "🔒 وضع التركيز مقفول! استخدم كودين الإلغاء.", Toast.LENGTH_SHORT).show()
    }

    // الدومينات والبلاي ليست المسموحة للجلسة الحالية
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

    CompositionLocalProvider(LocalContentColor provides pal.txt) {
        Surface(Modifier.fillMaxSize(), color = pal.bg) {
            Column(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxWidth().background(pal.card).padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("FOCUS LOCK XPLUS", color = pal.grn, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(if (syncConnected) "🟢 متصل بالكمبيوتر" else "📱 نسخة مستقلة", color = pal.dim, fontSize = 11.sp)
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
                            CardBox(pal) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("📅 اليوم: ${WEEKDAYS[todayIdx]}", color = pal.cyn, fontWeight = FontWeight.Bold)
                                    Text("🔥 ${calcStreak()} يوم | ${todayCyclesCount()}/$dailyGoal", color = pal.grn, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                Text(if (isBreak) (if (isLongBrk) "🌴 استراحة طويلة" else "☕ استراحة") else "🎯 مذاكرة (دورة $curCycle / $cyclesTotal)", color = if (isBreak) pal.amb else pal.grn, fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 6.dp))
                                Text(fmtTimer(timerSec), color = pal.txt, fontSize = 40.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                                if (isBreak && (breakDataMb.toIntOrNull() ?: 0) > 0) Text("نت البريك: ${breakUsedMb.toInt()} / $breakDataMb MB", color = pal.amb, fontSize = 12.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                                if (!locked) {
                                    var m1 by remember { mutableStateOf(false) }; var m2 by remember { mutableStateOf(false) }
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Box(Modifier.weight(1f)) {
                                            OutlinedButton(onClick = { m1 = true }, modifier = Modifier.fillMaxWidth()) { Text(selSub1.ifBlank { "المادة 1" }, fontSize = 12.sp) }
                                            DropdownMenu(m1, { m1 = false }) { DropdownMenuItem(text = { Text("- بدون -") }, onClick = { selSub1 = ""; m1 = false }); subjects.forEach { s -> DropdownMenuItem(text = { Text(s.name) }, onClick = { selSub1 = s.name; m1 = false }) } }
                                        }
                                        Box(Modifier.weight(1f)) {
                                            OutlinedButton(onClick = { m2 = true }, modifier = Modifier.fillMaxWidth()) { Text(selSub2.ifBlank { "المادة 2" }, fontSize = 12.sp) }
                                            DropdownMenu(m2, { m2 = false }) { DropdownMenuItem(text = { Text("- بدون -") }, onClick = { selSub2 = ""; m2 = false }); subjects.forEach { s -> DropdownMenuItem(text = { Text(s.name) }, onClick = { selSub2 = s.name; m2 = false }) } }
                                        }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Button(onClick = {
                                        if (studyUrl.isBlank() && activeSubs.isEmpty()) { Toast.makeText(ctx, "أضف رابط المنصة أو مادة من الإعدادات أولاً", Toast.LENGTH_SHORT).show() }
                                        else { curCycle = 1; isBreak = false; isLongBrk = false; timerSec = (studyMin.toIntOrNull() ?: 50) * 60; timerRunning = true; locked = true }
                                    }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("▶ ابدأ المذاكرة والقفل", color = Color.White) }
                                } else {
                                    Text(listOf(selSub1, selSub2).filter { it.isNotBlank() }.joinToString(" + ").ifBlank { "مذاكرة حرة" }, color = pal.cyn, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                                    Spacer(Modifier.height(6.dp))
                                    if (!isBreak) {
                                        if (studyUrl.isNotBlank()) Button(onClick = { openStudyLink("المنصة التعليمية", normalizeUrl(studyUrl)) }, modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp), colors = ButtonDefaults.buttonColors(containerColor = pal.cyn)) { Text("🌐 افتح المنصة", color = Color.White) }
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
                                    Text("⏱ المؤقت السريع", color = pal.cyn, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    Text(fmtTimer(indTimerRem), color = pal.grn, fontSize = 38.sp, fontWeight = FontWeight.Bold, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        listOf(5, 15, 25, 45, 60).forEach { m -> OutlinedButton(onClick = { indTimerRun = false; indTimerTotal = m * 60; indTimerRem = m * 60 }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 2.dp, vertical = 4.dp)) { Text("${m}د", fontSize = 12.sp) } }
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(onClick = { if (indTimerRem <= 0) indTimerRem = indTimerTotal; indTimerRun = !indTimerRun }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = if (indTimerRun) pal.amb else pal.grn)) { Text(if (indTimerRun) "⏸ إيقاف" else "▶ ابدأ", color = Color.White) }
                                        OutlinedButton(onClick = { indTimerRun = false; indTimerRem = indTimerTotal }, modifier = Modifier.weight(1f)) { Text("↺ إعادة", color = pal.red) }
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
                            if (pct >= wPct && !warnShown) { warnShown = true; Toast.makeText(ctx, "⚠ وصلت ${pct.toInt()}% من حصة الموبايل!", Toast.LENGTH_LONG).show() }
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
                                    Spacer(Modifier.height(6.dp)); Button(onClick = { phoneUsed = 0L; warnShown = false; savePrefs() }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = pal.amb)) { Text("🔄 تصفير استهلاك الموبايل", color = Color.White) }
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
                                    } else Column(horizontalAlignment = Alignment.CenterHorizontally) { Text("⚠ تعذّر التحميل — تأكد من الإنترنت", color = pal.red); Button(onClick = { qReload++ }) { Text("إعادة المحاولة") } }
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
                                            Box { OutlinedButton(onClick = { sm = true }, modifier = Modifier.fillMaxWidth()) { Text("الذكر (الموبايل): $tTxt (×$tTg)") }; DropdownMenu(sm, { sm = false }) { TASBEEH_TYPES.forEachIndexed { idx, (nm, tg) -> DropdownMenuItem(text = { Text("$nm (×$tg)") }, onClick = { tasIdx = idx; tasCnt = 0; sm = false; savePrefs() }) } } }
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

                        // 5: الإعدادات الكاملة (الجلسة + المتصفح + المنصة + AI + الحظر + المواد والبلاي ليست + الجدول + ربط PC)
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
                                    Text("🌐 المتصفح والمنصة والحظر", color = pal.grn, fontWeight = FontWeight.Bold, fontSize = 15.sp)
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
                                    if (aiChoice == "رابط مخصص") {
                                        Spacer(Modifier.height(6.dp))
                                        OutlinedTextField(aiCustomUrl, { aiCustomUrl = it; savePrefs() }, label = { Text("رابط الذكاء الاصطناعي") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    OutlinedTextField(extraSites, { extraSites = it; savePrefs() }, label = { Text("مواقع إضافية مسموحة (بفاصلة)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Spacer(Modifier.height(6.dp))
                                    OutlinedTextField(blockedSites, { blockedSites = it; savePrefs() }, label = { Text("مواقع محظورة (بفاصلة)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(strictBlock, { strictBlock = it; savePrefs() }); Text("حظر أي موقع خارج المسموح في المتصفح الداخلي") }
                                    Row(verticalAlignment = Alignment.CenterVertically) { Checkbox(lockBackBtn, { lockBackBtn = it; savePrefs() }); Text("قفل زر الرجوع أثناء الجلسة") }
                                }

                                CardBox(pal) {
                                    Text("📚 المواد وبلاي ليست اليوتيوب", color = pal.grn, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(6.dp))
                                    OutlinedTextField(subName, { subName = it }, label = { Text("اسم المادة") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Spacer(Modifier.height(6.dp))
                                    OutlinedTextField(subUrl, { subUrl = it }, label = { Text("رابط البلاي ليست (YouTube) أو المنصة") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                                    Spacer(Modifier.height(6.dp))
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Button(onClick = {
                                            val nm = subName.trim(); val ur = subUrl.trim()
                                            if (nm.isEmpty() || ur.isEmpty()) Toast.makeText(ctx, "اكتب اسم المادة والرابط", Toast.LENGTH_SHORT).show()
                                            else {
                                                subjects = subjects.filter { it.name != nm } + SubjectItem(nm, ur)
                                                subName = ""; subUrl = ""; testInfo = ""; testVids = emptyList(); savePrefs()
                                                Toast.makeText(ctx, "✔ تمت إضافة $nm", Toast.LENGTH_SHORT).show()
                                            }
                                        }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("+ حفظ المادة", color = Color.White) }
                                        OutlinedButton(onClick = {
                                            val pid = extractPlaylistId(subUrl)
                                            if (pid == null) testInfo = "⚠ ده مش رابط بلاي ليست يوتيوب"
                                            else {
                                                testInfo = "جاري فحص البلاي ليست ($pid)..."
                                                scope.launch {
                                                    val vids = fetchPlaylistTitles(pid)
                                                    testVids = vids
                                                    testInfo = if (vids.isNotEmpty()) "✔ بلاي ليست شغالة — لقيت ${vids.size} فيديو" else "⚠ مقدرتش أجيب الفيديوهات"
                                                }
                                            }
                                        }, modifier = Modifier.weight(1f)) { Text("🔍 اختبار", color = pal.cyn) }
                                    }
                                    if (testInfo.isNotBlank()) Text(testInfo, color = pal.amb, fontSize = 12.sp, modifier = Modifier.padding(top = 4.dp))
                                    testVids.take(5).forEachIndexed { idx, vt -> Text("${idx + 1}. $vt", color = pal.dim, fontSize = 11.sp) }
                                    Spacer(Modifier.height(6.dp))
                                    subjects.forEach { s ->
                                        val isPl = extractPlaylistId(s.url) != null
                                        Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f).clickable { subName = s.name; subUrl = s.url }) {
                                                Text("${if (isPl) "📺" else "🌐"} ${s.name}", color = pal.cyn, fontWeight = FontWeight.Bold)
                                                Text(s.url.take(45), color = pal.dim, fontSize = 10.sp)
                                            }
                                            OutlinedButton(onClick = { subjects = subjects.filter { it.name != s.name }; savePrefs() }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) { Text("حذف", color = pal.red, fontSize = 11.sp) }
                                        }
                                    }
                                }

                                CardBox(pal) {
                                    Text("📅 تعديل الجدول الأسبوعي", color = pal.pur, fontWeight = FontWeight.Bold)
                                    Spacer(Modifier.height(4.dp))
                                    WEEKDAYS.forEachIndexed { idx, nm ->
                                        var d1 by remember { mutableStateOf(false) }; var d2 by remember { mutableStateOf(false) }
                                        val (s1, s2) = schedule[idx]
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

            // المتصفح الداخلي المقفل (للمنصة + البلاي ليست + AI)
            if (browserLoadUrl != null || browserHtml != null) {
                var wvRef by remember { mutableStateOf<WebView?>(null) }
                BackHandler {
                    val w = wvRef
                    if (w != null && w.canGoBack()) w.goBack() else { browserLoadUrl = null; browserHtml = null }
                }
                Surface(Modifier.fillMaxSize(), color = pal.bg) {
                    Column(Modifier.fillMaxSize()) {
                        Row(Modifier.fillMaxWidth().background(pal.card).padding(horizontal = 10.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("🔒 $browserTitle", color = pal.grn, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.weight(1f))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { wvRef?.reload() }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) { Text("🔄", fontSize = 13.sp) }
                                Button(onClick = { browserLoadUrl = null; browserHtml = null }, colors = ButtonDefaults.buttonColors(containerColor = pal.red), contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)) { Text("إغلاق", color = Color.White, fontSize = 12.sp) }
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
                                    webChromeClient = WebChromeClient()
                                    webViewClient = object : WebViewClient() {
                                        override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                                            val u = request?.url?.toString() ?: return false
                                            if (!strictBlock) return false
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
                }
            }

            if (showUnlock) AlertDialog(
                onDismissRequest = {}, containerColor = pal.card,
                title = { Text("🔓 كود الإلغاء $unlockStep من 2", color = pal.red, fontWeight = FontWeight.Bold) },
                text = { Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) { Text(unlockCode, color = pal.red, fontSize = 28.sp, fontWeight = FontWeight.Bold, letterSpacing = 4.sp); Text("باقي $unlockLeft ثانية", color = pal.amb); Spacer(Modifier.height(8.dp)); OutlinedTextField(unlockIn, { unlockIn = it.uppercase() }, placeholder = { Text("اكتب الكود") }, singleLine = true) } },
                confirmButton = { Button(onClick = { if (unlockIn.trim().equals(unlockCode, true)) { if (unlockStep == 1) { unlockStep = 2; unlockIn = ""; unlockCode = randCode() } else { showUnlock = false; locked = false; timerRunning = false; browserLoadUrl = null; browserHtml = null } } else { showUnlock = false; Toast.makeText(ctx, "كود غلط!", Toast.LENGTH_SHORT).show() } }, colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("تحقق", color = Color.White) } },
                dismissButton = { OutlinedButton(onClick = { showUnlock = false }) { Text("إلغاء") } }
            )

            ringingAlarm?.let { al ->
                AlertDialog(
                    onDismissRequest = {}, containerColor = pal.card,
                    title = { Text("⏰ المنبه بيرن!", color = pal.red, fontWeight = FontWeight.Bold) },
                    text = { Text("${fmt12h(al.hour24, al.minute)}\n${al.label}", fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                    confirmButton = { Button(onClick = { stopAlarmSound(); if (al.mode == "Once") alarms = alarms.map { if (it.id == al.id) it.copy(enabled = false) else it }; savePrefs(); ringingAlarm = null }, colors = ButtonDefaults.buttonColors(containerColor = pal.red)) { Text("🔕 إيقاف", color = Color.White) } },
                    dismissButton = { Button(onClick = { stopAlarmSound(); val snz = System.currentTimeMillis() + 5 * 60_000L; alarms = alarms.map { if (it.id == al.id) it.copy(snoozeUntil = snz) else it }; savePrefs(); ringingAlarm = null; Toast.makeText(ctx, "غفوة 5 دقائق", Toast.LENGTH_SHORT).show() }, colors = ButtonDefaults.buttonColors(containerColor = pal.amb)) { Text("😴 غفوة 5د", color = Color.White) } }
                )
            }

            if (indTimerDoneDlg) AlertDialog(
                onDismissRequest = {}, containerColor = pal.card,
                title = { Text("⏱ انتهى المؤقت!", color = pal.cyn, fontWeight = FontWeight.Bold) },
                text = { Text("00:00:00", fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()) },
                confirmButton = { Button(onClick = { stopAlarmSound(); indTimerDoneDlg = false; indTimerRem = indTimerTotal }, colors = ButtonDefaults.buttonColors(containerColor = pal.grn)) { Text("🔕 إيقاف الصوت", color = Color.White) } }
            )
        }
    }
}
