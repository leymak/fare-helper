package com.myself.fare

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.PixelFormat
import android.util.Log
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.widget.TextView
import kotlinx.coroutines.*

class FareService : AccessibilityService() {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var job: Job? = null
    private var lastKey = ""
    private lateinit var wm: WindowManager
    private var tv: TextView? = null

    private val streetRe = Regex(
        "(ул\\.?|улица|пр-т|проспект|пер\\.?|переулок|ш\\.?|шоссе|бульвар|б-р|наб\\.?|пл\\.?|аллея|линия)",
        RegexOption.IGNORE_CASE
    )

    override fun onServiceConnected() {
        wm = getSystemService(WINDOW_SERVICE) as WindowManager
    }

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {
        val root = rootInActiveWindow ?: return
        val texts = mutableListOf<String>()
        collect(root, texts)
        Log.d("FARE", texts.joinToString(" | "))

        val addr = texts
            .map { it.replace(Regex(",\\s*подъезд\\s*\\d+.*", RegexOption.IGNORE_CASE), "").trim() }
            .filter { streetRe.containsMatchIn(it) && it.length in 6..120 }
            .distinct()

        if (addr.size < 2) {
            return
        }

        val key = "${addr[0]}|${addr[1]}"
        if (key == lastKey) return
        lastKey = key

        job?.cancel()
        job = scope.launch {
            show("Считаю маршрут...\nА: ${addr[0]}\nБ: ${addr[1]}")
            delay(300)
            val r = Geo.route(addr[0], addr[1])
            if (r == null) {
                show("Не удалось построить маршрут\nА: ${addr[0]}\nБ: ${addr[1]}")
                return@launch
            }
            val sb = StringBuilder("%.1f км • %.0f мин\n".format(r.km, r.min))
            FareCalc.tariffs.forEach {
                sb.append("${it.name}: %.0f ₽\n".format(FareCalc.price(it, r.km, r.min)))
            }
            show(sb.toString().trim())
        }
    }

    private fun collect(n: AccessibilityNodeInfo?, out: MutableList<String>) {
        if (n == null) return
        n.text?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.let { out.add(it) }
        n.contentDescription?.toString()?.trim()?.takeIf { it.isNotEmpty() }?.let {
            if (!out.contains(it)) out.add(it)
        }
        for (i in 0 until n.childCount) {
            collect(n.getChild(i), out)
        }
    }

    private fun show(text: String) {
        if (tv == null) {
            tv = TextView(this).apply {
                setTextColor(Color.WHITE)
                setBackgroundColor(0xDD000000.toInt())
                setPadding(24, 16, 24, 16)
                textSize = 14f
                setOnClickListener { hide() }
            }
            val lp = WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.TOP or Gravity.END
                y = 220
            }
            wm.addView(tv, lp)
        }
        tv?.text = text
    }

    private fun hide() {
        tv?.let { runCatching { wm.removeView(it) } }
        tv = null
        lastKey = ""
    }

    override fun onInterrupt() {
        hide()
    }

    override fun onDestroy() {
        hide()
        scope.cancel()
        super.onDestroy()
    }
}
