package app.widgetstudio
import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast
import java.io.File
import java.io.FileOutputStream

class MainActivity : Activity() {
    private lateinit var htmlInput: EditText
    private lateinit var cssInput: EditText
    private lateinit var jsInput: EditText
    private lateinit var preview: WebView
    private lateinit var status: TextView
    private val prefs by lazy { getSharedPreferences("studio", MODE_PRIVATE) }
    private val defaultHtml = """<div class="card"><div class="top">WIDGET STUDIO <span>LIVE</span></div><div class="time" id="clock">09:41</div><div class="caption">Твой первый виджет</div><button onclick="hello()">Нажми меня</button></div>"""
    private val defaultCss = """* { box-sizing: border-box; }
body { margin: 0; font-family: Arial, sans-serif; color: white; }
.card { min-height: 100vh; padding: 18px; border-radius: 24px; background: linear-gradient(145deg, #253b75, #10182d); display: flex; flex-direction: column; justify-content: center; }
.top { font-size: 10px; letter-spacing: 2px; opacity: .7; }
.top span { float: right; color: #8fe4bd; }
.time { font-size: 42px; font-weight: 700; margin-top: 12px; }
.caption { color: #c4cce0; margin: 4px 0 16px; }
button { border: 0; border-radius: 12px; padding: 10px 14px; color: white; background: #617ff0; }"""
    private val defaultJs = """function hello() { document.getElementById('clock').textContent = 'Привет!'; }"""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(11, 16, 32)
        window.navigationBarColor = Color.rgb(11, 16, 32)
        buildUi(); loadSaved(); renderPreview()
    }
    private fun buildUi() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(14), dp(18), dp(12))
            setBackgroundColor(Color.rgb(11, 16, 32))
        }
        root.addView(TextView(this).apply {
            text = "WIDGET STUDIO\nТВОЙ КОД — ТВОЙ ВИДЖЕТ"; textSize = 22f
            setTextColor(Color.WHITE); setPadding(0, 0, 0, dp(12))
        })
        root.addView(TextView(this).apply {
            text = "ПРЕДПРОСМОТР"; textSize = 11f; letterSpacing = .12f
            setTextColor(Color.rgb(145, 162, 205))
        })
        preview = WebView(this).apply {
            setBackgroundColor(Color.TRANSPARENT)
            settings.javaScriptEnabled = true; settings.domStorageEnabled = true
            settings.cacheMode = WebSettings.LOAD_NO_CACHE
            webViewClient = object : WebViewClient() {
                override fun onPageFinished(view: WebView?, url: String?) { status.text = "Предпросмотр обновлён" }
            }
        }
        root.addView(preview, LinearLayout.LayoutParams(-1, dp(190)).apply { topMargin = dp(7); bottomMargin = dp(10) })
        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("HTML", "CSS", "JS").forEach { tab ->
            tabs.addView(Button(this).apply {
                text = tab; textSize = 12f; setOnClickListener { showTab(tab) }
            }, LinearLayout.LayoutParams(0, dp(42), 1f).apply { marginEnd = dp(5) })
        }
        root.addView(tabs)
        val scroll = ScrollView(this)
        val editor = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        htmlInput = makeEditor("HTML-разметка"); cssInput = makeEditor("CSS-стили"); jsInput = makeEditor("JavaScript")
        editor.addView(htmlInput); editor.addView(cssInput); editor.addView(jsInput); scroll.addView(editor)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = dp(7) })
        val actions = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        actions.addView(makeButton("Обновить", true) { renderPreview() }, LinearLayout.LayoutParams(0, dp(46), 1f).apply { marginEnd = dp(6) })
        actions.addView(makeButton("Сохранить", false) { saveProject() }, LinearLayout.LayoutParams(0, dp(46), 1f))
        root.addView(actions)
        root.addView(makeButton("＋  Добавить на главный экран", true) { saveAndPin() },
            LinearLayout.LayoutParams(-1, dp(49)).apply { topMargin = dp(7) })
        status = TextView(this).apply {
            text = "Готов к работе"; textSize = 11f; gravity = Gravity.CENTER
            setTextColor(Color.rgb(140, 153, 183)); setPadding(0, dp(7), 0, 0)
        }
        root.addView(status); setContentView(root); showTab("HTML")
    }
    private fun makeEditor(label: String) = EditText(this).apply {
        hint = label; textSize = 12f; setTextColor(Color.WHITE); setHintTextColor(Color.GRAY)
        setBackgroundColor(Color.rgb(21, 28, 47)); gravity = Gravity.TOP or Gravity.START
        setPadding(dp(12), dp(10), dp(12), dp(10)); minLines = 7; maxLines = 12
        typeface = android.graphics.Typeface.MONOSPACE
    }
    private fun showTab(tab: String) {
        htmlInput.visibility = if (tab == "HTML") View.VISIBLE else View.GONE
        cssInput.visibility = if (tab == "CSS") View.VISIBLE else View.GONE
        jsInput.visibility = if (tab == "JS") View.VISIBLE else View.GONE
    }
    private fun loadSaved() {
        htmlInput.setText(prefs.getString("html", defaultHtml))
        cssInput.setText(prefs.getString("css", defaultCss))
        jsInput.setText(prefs.getString("js", defaultJs))
    }
    private fun saveProject() {
        prefs.edit().putString("html", htmlInput.text.toString()).putString("css", cssInput.text.toString())
            .putString("js", jsInput.text.toString()).apply()
        status.text = "Проект сохранён на устройстве"
        Toast.makeText(this, "Проект сохранён", Toast.LENGTH_SHORT).show()
    }
    private fun renderPreview() {
        val page = """<!doctype html><html><head><meta name="viewport" content="width=device-width, initial-scale=1"><style>${cssInput.text}</style></head><body>${htmlInput.text}<script>${jsInput.text}</script></body></html>"""
        preview.loadDataWithBaseURL("https://widget.local/", page, "text/html", "UTF-8", null)
        status.text = "Рендеринг…"
        preview.postDelayed({ captureWidget() }, 1000)
    }
    private fun captureWidget() {
        try {
            val bitmap = Bitmap.createBitmap(maxOf(preview.width, dp(300)), maxOf(preview.height, dp(190)), Bitmap.Config.ARGB_8888)
            preview.draw(Canvas(bitmap))
            FileOutputStream(File(filesDir, "widget_preview.png")).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            bitmap.recycle(); StudioWidgetProvider.refreshAll(this); status.text = "Виджет готов к добавлению"
        } catch (e: Exception) { status.text = "Ошибка предпросмотра: " + e.message }
    }
    private fun saveAndPin() {
        saveProject(); renderPreview()
        preview.postDelayed({
            val manager = AppWidgetManager.getInstance(this)
            val provider = ComponentName(this, StudioWidgetProvider::class.java)
            if (manager.isRequestPinAppWidgetSupported) {
                manager.requestPinAppWidget(provider, null, null)
                Toast.makeText(this, "Подтверди добавление виджета на рабочий стол", Toast.LENGTH_LONG).show()
            } else Toast.makeText(this, "Найди Widget Studio в списке виджетов лаунчера", Toast.LENGTH_LONG).show()
        }, 1400)
    }
    private fun makeButton(label: String, primary: Boolean, action: () -> Unit) = Button(this).apply {
        text = label; textSize = 12f; setTextColor(Color.WHITE)
        setBackgroundColor(if (primary) Color.rgb(82, 111, 220) else Color.rgb(37, 47, 72))
        setOnClickListener { action() }
    }
    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
