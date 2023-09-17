package org.danakapp.danak.util

import android.os.Handler
import android.view.MotionEvent
import android.view.View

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