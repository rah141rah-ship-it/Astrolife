package ir.neorah.astrolife

import android.app.Activity
import android.os.Bundle
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.view.View
import android.widget.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {
    private val navy = Color.rgb(14, 20, 48)
    private val gold = Color.rgb(225, 190, 112)
    private val pale = Color.rgb(246, 243, 235)
    private lateinit var root: LinearLayout
    private var tts: TextToSpeech? = null
    private var speechReady = false
    private val prefs by lazy { getSharedPreferences("astrolife", Context.MODE_PRIVATE) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = navy
        window.navigationBarColor = navy
        tts = TextToSpeech(this, this)
        showHome()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale("fa", "IR"))
            speechReady = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    private fun base(title: String) {
        val scroll = ScrollView(this)
        root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 22, 20, 28)
            setBackgroundColor(pale)
            layoutDirection = View.LAYOUT_DIRECTION_RTL
        }
        scroll.addView(root)
        setContentView(scroll)
        val header = TextView(this).apply {
            text = "✦  $title"
            textSize = 25f
            setTextColor(gold)
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(8, 18, 8, 18)
            setBackgroundColor(navy)
        }
        root.addView(header, match())
        space(14)
    }

    private fun match() = LinearLayout.LayoutParams(-1, -2)
    private fun space(h: Int) { root.addView(View(this), LinearLayout.LayoutParams(1, h)) }
    private fun text(value: String, size: Float = 16f, color: Int = navy, bold: Boolean = false) {
        root.addView(TextView(this).apply {
            text = value; textSize = size; setTextColor(color); gravity = Gravity.RIGHT
            if (bold) typeface = Typeface.DEFAULT_BOLD
            setPadding(8, 7, 8, 7)
        }, match())
    }
    private fun button(label: String, action: () -> Unit) {
        val b = Button(this).apply {
            text = label; isAllCaps = false; textSize = 15f
            setTextColor(Color.WHITE); setBackgroundColor(navy); setOnClickListener { action() }
        }
        val p = LinearLayout.LayoutParams(-1, -2); p.setMargins(0, 5, 0, 5); root.addView(b, p)
    }
    private fun field(hint: String, key: String): EditText {
        val e = EditText(this).apply {
            this.hint = hint; setSingleLine(true); textSize = 16f
            setText(prefs.getString(key, "") ?: "")
            textDirection = View.TEXT_DIRECTION_RTL
        }
        root.addView(e, match()); return e
    }
    private fun showHome() {
        base("AstroLife | راز آسمان")
        text("نگاهی نمادین به آسمان؛ فرصتی برای شناخت بهتر خود و انتخاب آگاهانه‌تر.", 18f, navy, true)
        text("در این برنامه، داده‌های نجومی از تفسیرهای فرهنگی و نمادین جدا نگه داشته می‌شوند. طالع‌بینی ابزار علمی پیش‌بینی آینده نیست.")
        space(8)
        button("پرونده تولد", ::showBirth)
        button("نقشه نمادین تولد", ::showChart)
        button("تأمل روزانه", ::showDaily)
        button("راهنمای خودشناسی", ::showGrowth)
        button("تنظیمات و گوینده", ::showSettings)
        space(12)
        text("طراحی و ایده: Mehdi Fatahi", 13f, Color.DKGRAY)
        text("نسخه آغازین ۰٫۱٫۰ | اطلاعات به‌صورت محلی روی دستگاه ذخیره می‌شوند.", 12f, Color.DKGRAY)
    }
    private fun showBirth() {
        base("پرونده تولد")
        text("اطلاعات تولد را وارد کنید. این داده‌ها فقط برای نمایش و تفسیر نمادین در برنامه استفاده می‌شوند.")
        val date = field("تاریخ تولد (مثلاً ۱۳۸۵/۰۵/۲۰)", "birth_date")
        val time = field("ساعت تولد (در صورت اطلاع)", "birth_time")
        val place = field("شهر یا محل تولد", "birth_place")
        button("ذخیره اطلاعات") {
            prefs.edit().putString("birth_date", date.text.toString()).putString("birth_time", time.text.toString()).putString("birth_place", place.text.toString()).apply()
            Toast.makeText(this, "اطلاعات روی دستگاه ذخیره شد", Toast.LENGTH_SHORT).show()
        }
        button("بازگشت به خانه", ::showHome)
    }
    private fun showChart() {
        base("نقشه نمادین تولد")
        text("این بخش در نسخه آغازین، چارچوب و راهنمای خواندن نقشه را نشان می‌دهد.", 18f, navy, true)
        text("خورشید: نماد هویت و شیوه ابراز خود\nماه: نماد نیازهای عاطفی و احساس امنیت\nعطارد: نماد یادگیری و ارتباط\nزهره: نماد ارزش‌ها و رابطه‌ها\nمریخ: نماد انگیزه و اقدام\nمشتری: نماد رشد و گسترش دیدگاه\nزحل: نماد مسئولیت و نظم", 16f)
        text("برای محاسبه دقیق جایگاه اجرام در لحظه تولد، در مرحله بعد موتور محاسبات نجومی و منطقه زمانی محل تولد اضافه می‌شود. این متن فعلاً محاسبه شخصی یا چارت واقعی نیست.")
        button("پرونده تولد", ::showBirth)
        button("بازگشت به خانه", ::showHome)
    }
    private fun showDaily() {
        base("تأمل روزانه")
        val day = SimpleDateFormat("yyyy/MM/dd", Locale.getDefault()).format(Date())
        val prompts = listOf("امروز کدام کار کوچک می‌تواند به یکی از هدف‌های مهمت نزدیکت کند؟", "در گفت‌وگوهای امروز، پیش از پاسخ دادن کمی بیشتر گوش کن.", "یک موضوع را که مدتی عقب انداخته‌ای، به گام‌های کوچک تقسیم کن.", "امروز زمانی کوتاه برای یادگیری یا آرام‌سازی ذهن کنار بگذار.")
        val index = (day.hashCode().toLong().and(0x7fffffffL) % prompts.size).toInt()
        text("یادداشت امروز · $day", 17f, navy, true)
        text(prompts[index], 20f, navy, true)
        text("این پیام یک تمرین تأملی است، نه پیش‌بینی رویدادهای آینده.")
        button("شنیدن متن",) { speak(prompts[index]) }
        button("بازگشت به خانه", ::showHome)
    }
    private fun showGrowth() {
        base("راهنمای خودشناسی")
        text("یک تمرین کوتاه برای امروز", 19f, navy, true)
        text("۱. یک نقطه قوت خود را بنویس.\n۲. موقعیتی را به یاد بیاور که از آن نقطه قوت استفاده کردی.\n۳. یک فرصت واقعی برای به‌کارگیری دوباره آن انتخاب کن.\n۴. در پایان روز، نتیجه را کوتاه یادداشت کن.")
        val note = field("یادداشت یا هدف کوچک امروز", "daily_note")
        button("ذخیره یادداشت") {
            prefs.edit().putString("daily_note", note.text.toString()).apply()
            Toast.makeText(this, "یادداشت ذخیره شد", Toast.LENGTH_SHORT).show()
        }
        button("شنیدن تمرین") { speak("یک نقطه قوت خود را بنویس. موقعیتی را به یاد بیاور که از آن استفاده کردی و یک فرصت برای استفاده دوباره از آن انتخاب کن.") }
        button("بازگشت به خانه", ::showHome)
    }
    private fun showSettings() {
        base("تنظیمات و گوینده")
        text("گوینده از موتور گفتار نصب‌شده روی دستگاه استفاده می‌کند. پشتیبانی از صدای فارسی به موتور TTS گوشی بستگی دارد.")
        button("سرعت گفتار: آرام") { tts?.setSpeechRate(0.8f); Toast.makeText(this, "سرعت آرام تنظیم شد", Toast.LENGTH_SHORT).show() }
        button("سرعت گفتار: معمولی") { tts?.setSpeechRate(1.0f); Toast.makeText(this, "سرعت معمولی تنظیم شد", Toast.LENGTH_SHORT).show() }
        button("آزمایش صدا") { speak("به AstroLife، راز آسمان خوش آمدید. اینجا فرصتی برای شناخت بهتر خود فراهم می‌کنیم.") }
        button("بازگشت به خانه", ::showHome)
    }
    private fun speak(message: String) {
        if (speechReady) tts?.speak(message, TextToSpeech.QUEUE_FLUSH, null, "astrolife_speech")
        else Toast.makeText(this, "صدای فارسی در موتور گفتار این دستگاه در دسترس نیست.", Toast.LENGTH_LONG).show()
    }
    override fun onDestroy() { tts?.stop(); tts?.shutdown(); super.onDestroy() }
}
