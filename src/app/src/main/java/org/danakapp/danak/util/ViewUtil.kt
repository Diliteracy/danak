package org.danakapp.danak.util

import android.content.Context
import android.os.Handler
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.widget.ScrollView

fun View.setOnLongClickListener(longClickDuration: Long, listener: () -> Unit) {
    setOnTouchListener(object : View.OnTouchListener {
        private val handler = Handler()

        override fun onTouch(v: View?, event: MotionEvent?): Boolean {
            if (event?.action == MotionEvent.ACTION_DOWN) {
                handler.postDelayed({ listener.invoke() }, longClickDuration)
            } else if (event?.action == MotionEvent.ACTION_UP) {
                handler.removeCallbacksAndMessages(null)
            }
            return true
        }
    })
}

class UntouchableScrollView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ScrollView(context, attrs) {
    override fun onTouchEvent(ev: MotionEvent?): Boolean {
        return false
    }
}
