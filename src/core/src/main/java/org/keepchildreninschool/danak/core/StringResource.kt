package org.keepchildreninschool.danak.core

import android.content.Context
import androidx.annotation.StringRes

class StringResource(
    @StringRes private val resId: Int,
    private vararg val args: Any
) {
    fun asString(context: Context): String {
        return context.getString(resId, *args)
    }
}