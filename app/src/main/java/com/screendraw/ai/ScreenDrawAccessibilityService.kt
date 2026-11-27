package com.screendraw.ai

import android.accessibilityservice.AccessibilityService
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Canvas
import android.graphics.Path
import android.graphics.PixelFormat
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent

class ScreenDrawAccessibilityService : AccessibilityService() {
    private var windowManager: WindowManager? = null
    private var overlay: DrawingView? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        if (overlay == null) {
            overlay = DrawingView()
            val type = if (android.os.Build.VERSION.SDK_INT >= 26) WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY else WindowManager.LayoutParams.TYPE_PHONE
            val params = WindowManager.LayoutParams(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.MATCH_PARENT, type,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
                PixelFormat.TRANSLUCENT).apply { gravity = Gravity.TOP or Gravity.START }
            windowManager?.addView(overlay, params)
        }
    }
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
    override fun onDestroy() { overlay?.let { windowManager?.removeView(it) }; overlay = null; super.onDestroy() }

    private inner class DrawingView : View(this@ScreenDrawAccessibilityService) {
        private val paths = mutableListOf<Path>()
        private var current: Path? = null
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.RED; style = Paint.Style.STROKE; strokeWidth = 8f; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
        init { setBackgroundColor(Color.TRANSPARENT) }
        override fun onDraw(canvas: Canvas) { super.onDraw(canvas); paths.forEach { canvas.drawPath(it, paint) }; current?.let { canvas.drawPath(it, paint) } }
        override fun onTouchEvent(event: MotionEvent): Boolean {
            when (event.action) {
                MotionEvent.ACTION_DOWN -> { current = Path().apply { moveTo(event.x,event.y) }; invalidate(); return true }
                MotionEvent.ACTION_MOVE -> { current?.lineTo(event.x,event.y); invalidate(); return true }
                MotionEvent.ACTION_UP -> { current?.let { paths.add(it) }; current = null; invalidate(); return true }
            }
            return true
        }
    }
}
