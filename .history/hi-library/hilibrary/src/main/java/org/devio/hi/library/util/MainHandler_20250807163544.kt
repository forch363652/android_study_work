package org.devio.hi.library.util

import android.os.Looper
import android.os.Handler
import android.os.Message

/**
 * @description: $
 * @author: $
 * @date: $ $
 */
object MainHandler {
    private val handler = Handler(Looper.getMainLooper())

    fun post(runnable: Runnable) {
        handler.post(runnable)
    }

    fun postDelayed(runnable: Runnable, delayMillis: Long) {
        handler.postDelayed(runnable, delayMillis)
    }

    fun removeCallbacks(runnable: Runnable) {
        handler.removeCallbacks(runnable)
    }

    fun sendAtFrontQueue(runnable: Runnable) {
        val msg = Message.obtain(handler,runnable)
        handler.sendMessageAtFrontOfQueue(msg)
    }


}