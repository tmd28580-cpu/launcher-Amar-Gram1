package com.borhan.village

import android.annotation.SuppressLint
import android.graphics.*
import android.os.BatteryManager
import android.os.SystemClock
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.View
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.*

@SuppressLint("ViewConstructor")
class VillageView(private val act: MainActivity) : View(act) {
    private val p = Paint(Paint.ANTI_ALIAS_FLAG)
    private var w = 0f
    private var h = 0f
    private val spots = mutableListOf<Pair<String, RectF>>()
    private val sky = RectF()
    private val cow = RectF()
    private val pond = RectF()
    private var rainUntil = 0L
    private var fishUntil = 0L
    private var fireUntil = 0L
    private var moonTaps = 0

    private fun now() = SystemClock.uptimeMillis()
    private fun hour() = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    private fun night() = hour() >= 18 || hour() < 5

    private fun color(v: Long) { p.color = v.toInt() }
    private fun oval(c: Canvas, x: Float, y: Float, rx: Float, ry: Float, v: Long) {
        color(v); c.drawOval(x - rx, y - ry, x + rx, y + ry, p)
    }
    private fun box(c: Canvas, l: Float, t: Float, r: Float, b: Float, v: Long) {
        color(v); c.drawRect(l, t, r, b, p)
    }
    private fun text(c: Canvas, s: String, x: Float, y: Float, size: Float, v: Long = 0xFFFFFFFF) {
        color(v); p.textSize = size * w; p.textAlign = Paint.Align.CENTER
        p.setShadowLayer(6f, 0f, 2f, Color.BLACK)
        c.drawText(s, x, y, p)
        p.clearShadowLayer()
    }
    private fun spot(c: Canvas, key: String, label: String, x: Float, y: Float, rx: Float, ry: Float) {
        spots.add(key to RectF(x - rx, y - ry, x + rx, y + ry))
        text(c, label, x, y + ry + w * .045f, .038f)
    }

    override fun onDraw(c: Canvas) {
        w = width.toFloat(); h = height.toFloat()
        spots.clear()
        val t = now() / 1000f
        val hr = hour()
        val (top, bottom) = when {
            night() -> 0xFF0B1545 to 0xFF35427A
            hr < 9 -> 0xFF6A7FC8 to 0xFFFFB78A
            hr < 16 -> 0xFF3E9BE9 to 0xFFBDE6FF
            else -> 0xFF5B4B9A to 0xFFFF8A5C
        }
        p.shader = LinearGradient(0f, 0f, 0f, h * .55f, top.toInt(), bottom.toInt(), Shader.TileMode.CLAMP)
        c.drawRect(0f, 0f, w, h, p)
        p.shader = null

        if (night()) for (i in 0 until 40)
            oval(c, (i * 137 % 100) / 100f * w, (i * 59 % 100) / 250f * h, 3f, 3f, 0xCCFFFFFF)

        val sx = w * .8f; val sy = h * .2f; val sr = w * .08f
        sky.set(sx - sr, sy - sr, sx + sr, sy + sr)
        oval(c, sx, sy, sr, sr, if (night()) 0xFFF4F1D0 else 0xFFFFD43B)
        if (night()) oval(c, sx - sr * .4f, sy - sr * .3f, sr * .8f, sr * .8f, top)

        for (i in 0..2) {
            val x = ((t * (12 + i * 6) + i * w * .45f) % (w * 1.4f)) - w * .2f
            val y = h * (.24f + i * .035f)
            for (k in -1..1) oval(c, x + k * w * .06f, y - (1 - abs(k)) * w * .025f, w * .07f, w * .04f, 0xAAFFFFFF)
        }

        text(c, SimpleDateFormat("h:mm", Locale.US).format(Date()), w * .35f, h * .11f, .18f)
        text(c, SimpleDateFormat("EEEE, d MMMM", Locale("bn")).format(Date()), w * .35f, h * .15f, .045f)

        oval(c, w * .2f, h * .52f, w * .6f, h * .1f, 0xFF2F7D4A)
        oval(c, w * .85f, h * .53f, w * .6f, h * .09f, 0xFF3C8F52)
        box(c, 0f, h * .52f, w, h, 0xFF4FA85A)

        // house
        val hx = w * .28f; val hy = h * .52f
        box(c, hx - w * .15f, hy - h * .05f, hx + w * .15f, hy + h * .05f, 0xFFD9A066)
        val roof = Path().apply {
            moveTo(hx - w * .2f, hy - h * .045f); lineTo(hx, hy - h * .13f)
            lineTo(hx + w * .2f, hy - h * .045f); close()
        }
        color(0xFFB23A3A); c.drawPath(roof, p)
        box(c, hx - w * .035f, hy - h * .01f, hx + w * .035f, hy + h * .05f, 0xFF6B3F22)
        box(c, hx + w * .065f, hy - h * .02f, hx + w * .12f, hy + h * .01f, if (night()) 0xFFFFE066 else 0xFF5B7C99)
        spot(c, "home", "সব অ্যাপ", hx, hy - h * .03f, w * .18f, h * .08f)

        // tree
        val tx = w * .76f; val ty = h * .47f; val sway = sin(t * 1.3f) * w * .01f
        box(c, tx - w * .025f, ty, tx + w * .025f, ty + h * .1f, 0xFF6B4226)
        oval(c, tx + sway, ty - h * .02f, w * .16f, h * .06f, 0xFF1F6B38)
        oval(c, tx - w * .07f + sway, ty + h * .01f, w * .1f, h * .04f, 0xFF27804A)
        spot(c, "tree", "গ্যালারি", tx, ty + h * .02f, w * .16f, h * .08f)

        // post box
        val mx = w * .16f; val my = h * .66f
        box(c, mx - w * .012f, my, mx + w * .012f, my + h * .045f, 0xFF444444)
        oval(c, mx, my - h * .02f, w * .06f, w * .06f, 0xFFD62828)
        box(c, mx - w * .06f, my - h * .02f, mx + w * .06f, my + h * .012f, 0xFFD62828)
        box(c, mx - w * .03f, my - h * .012f, mx + w * .03f, my - h * .007f, 0xFF222222)
        spot(c, "post", "মেসেজ", mx, my, w * .08f, h * .045f)

        // phone booth
        val bx = w * .5f; val by = h * .64f
        box(c, bx - w * .06f, by - h * .05f, bx + w * .06f, by + h * .05f, 0xFF1D6FB8)
        box(c, bx - w * .04f, by - h * .035f, bx + w * .04f, by + h * .02f, 0xFFCDEBFF)
        text(c, "☎", bx, by + h * .005f, .07f, 0xFF12446F)
        spot(c, "phone", "ফোন", bx, by, w * .07f, h * .05f)

        // shop
        val dx = w * .82f; val dy = h * .66f
        box(c, dx - w * .11f, dy - h * .025f, dx + w * .11f, dy + h * .04f, 0xFF8D5A34)
        for (i in 0..5) box(c, dx - w * .13f + i * w * .0433f, dy - h * .055f,
            dx - w * .13f + (i + 1) * w * .0433f, dy - h * .025f, if (i % 2 == 0) 0xFFFF7043 else 0xFFFFF3E0)
        spot(c, "shop", "ইন্টারনেট", dx, dy - h * .008f, w * .13f, h * .048f)

        // cow
        val cx = w * .42f; val cy = h * .75f
        for (k in -1..1 step 2) box(c, cx + k * w * .05f - 6, cy, cx + k * w * .05f + 6, cy + h * .035f, 0xFF5D4037)
        oval(c, cx, cy, w * .09f, h * .022f, 0xFFF5F0E6)
        oval(c, cx - w * .02f, cy - h * .005f, w * .03f, h * .01f, 0xFF5D4037)
        oval(c, cx + w * .1f, cy - h * .02f + sin(t * 2) * 6, w * .04f, w * .038f, 0xFFF5F0E6)
        cow.set(cx - w * .1f, cy - h * .05f, cx + w * .15f, cy + h * .04f)

        // pond, boat, fish
        val wy = h * .88f
        pond.set(-w * .1f, h * .81f, w * 1.1f, h * .97f)
        oval(c, w * .5f, wy, w * .6f, h * .075f, if (night()) 0xFF1B3A6B else 0xFF4FC3F7)
        val px = w * .65f + sin(t * .6f) * w * .12f
        val hull = Path().apply {
            moveTo(px - w * .16f, wy - h * .01f); quadTo(px, wy + h * .05f, px + w * .16f, wy - h * .01f); close()
        }
        color(0xFF5A3418); c.drawPath(hull, p)
        oval(c, px, wy - h * .012f, w * .07f, h * .02f, 0xFFC9A45C)
        spot(c, "boat", "ক্যামেরা", px, wy, w * .16f, h * .035f)
        if (now() < fishUntil) {
            val a = 1f - (fishUntil - now()) / 900f
            oval(c, w * .15f + a * w * .2f, wy - sin(a * PI.toFloat()) * h * .08f, w * .04f, w * .02f, 0xFFFF9800)
        }

        // lanterns show the battery: 10 lamps = 100%
        val bm = act.getSystemService(BatteryManager::class.java)
        val bat = bm.getIntProperty(BatteryManager.BATTERY_PROPERTY_CAPACITY)
        for (i in 0 until 10) oval(c, w * (.09f + i * .091f), h * .965f, w * .022f, w * .03f,
            if (i < (bat + 9) / 10) 0xFFFFC93C else 0xFF455A50)
        text(c, if (bat <= 20) "চার্জ দিন, গ্রাম অন্ধকার হচ্ছে! $bat%" else "ব্যাটারি $bat%", w * .5f, h * .945f, .035f)

        if (night()) for (i in 0 until 14) oval(c,
            (i * 73 % 100) / 100f * w + sin(t + i) * 30, h * (.55f + (i * 31 % 30) / 100f) + cos(t * .8f + i) * 30,
            5f, 5f, if (sin(t * 3 + i) > 0) 0xFFEEFF66 else 0x55EEFF66)

        if (now() < rainUntil) {
            color(0xAACDE8FF); p.strokeWidth = 3f
            for (i in 0 until 120) {
                val x = (i * 97 % 101) / 101f * w
                val y = (t * 1400 + i * 173) % h
                c.drawLine(x, y, x - 8, y + 35, p)
            }
        }
        if (now() < fireUntil) for (k in 0..2) {
            val r = ((t + k * .33f) % 1f) * w * .25f
            for (i in 0 until 24) oval(c, w * (.25f + k * .25f) + cos(i * PI.toFloat() / 12) * r,
                h * (.3f + k % 2 * .07f) + sin(i * PI.toFloat() / 12) * r, 6f, 6f,
                longArrayOf(0xFFFF4081, 0xFFFFEB3B, 0xFF69F0AE)[k])
        }
        postInvalidateDelayed(33)
    }

    private fun hit(x: Float, y: Float) = spots.lastOrNull { it.second.contains(x, y) }?.first

    private val gestures = GestureDetector(act, object : GestureDetector.SimpleOnGestureListener() {
        override fun onDown(e: MotionEvent) = true

        override fun onSingleTapUp(e: MotionEvent): Boolean {
            val key = hit(e.x, e.y)
            when {
                key != null -> act.open(key)
                cow.contains(e.x, e.y) -> act.say("হাম্বাআআ! 🐄 কাজ নাই? শুধু ফোন টিপো!")
                sky.contains(e.x, e.y) && night() -> {
                    if (++moonTaps >= 5) { moonTaps = 0; fireUntil = now() + 5000; act.say("গোপন উৎসব! 🎆") }
                }
                sky.contains(e.x, e.y) -> { rainUntil = now() + 5000; act.say("ঝুম বৃষ্টি 🌧️") }
                pond.contains(e.x, e.y) -> fishUntil = now() + 900
            }
            return true
        }

        override fun onLongPress(e: MotionEvent) {
            hit(e.x, e.y)?.let { act.assign(it) }
        }

        override fun onFling(e1: MotionEvent?, e2: MotionEvent, vx: Float, vy: Float): Boolean {
            if (vy < -1000) act.drawer()
            return true
        }
    })

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(e: MotionEvent) = gestures.onTouchEvent(e)
}
