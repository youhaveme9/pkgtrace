package com.example.permissionpoc.util

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import kotlin.math.max

fun drawableToBitmap(drawable: Drawable, desiredSizePx: Int = -1): Bitmap {
    if (drawable is BitmapDrawable && drawable.bitmap != null) {
        return drawable.bitmap
    }
    val width = if (desiredSizePx > 0) desiredSizePx else max(drawable.intrinsicWidth, 1)
    val height = if (desiredSizePx > 0) desiredSizePx else max(drawable.intrinsicHeight, 1)
    val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    drawable.setBounds(0, 0, canvas.width, canvas.height)
    drawable.draw(canvas)
    return bitmap
}


