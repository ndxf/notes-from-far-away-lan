package com.aakhalid.nfal.app.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

private val timeFormat  = SimpleDateFormat("h:mm a",       Locale.getDefault())
private val dateFormat  = SimpleDateFormat("MMM d",        Locale.getDefault())
private val yearFormat  = SimpleDateFormat("MMM d, yyyy",  Locale.getDefault())
private val syncFormat  = SimpleDateFormat("MMM d 'at' h:mm a", Locale.getDefault())

/**
 * Human-friendly relative / absolute date, matching the web app's formatDate helper.
 *  - < 1 min  → "just now"
 *  - < 1 hour → "Xm ago"
 *  - today    → "2:34 PM"
 *  - this year→ "Mar 5"
 *  - older    → "Mar 5, 2023"
 */
fun formatDate(timestampMs: Long): String {
    val now   = System.currentTimeMillis()
    val delta = now - timestampMs

    return when {
        delta < TimeUnit.MINUTES.toMillis(1)  -> "just now"
        delta < TimeUnit.HOURS.toMillis(1)    -> "${TimeUnit.MILLISECONDS.toMinutes(delta)}m ago"
        delta < TimeUnit.HOURS.toMillis(6)    -> "${TimeUnit.MILLISECONDS.toHours(delta)}h ago"
        isSameDay(timestampMs, now)           -> timeFormat.format(Date(timestampMs))
        isSameYear(timestampMs, now)          -> dateFormat.format(Date(timestampMs))
        else                                  -> yearFormat.format(Date(timestampMs))
    }
}

fun formatSyncTime(timestampMs: Long): String =
    if (timestampMs == 0L) "never" else syncFormat.format(Date(timestampMs))

fun truncate(text: String, maxLen: Int = 180): String =
    if (text.length <= maxLen) text else text.take(maxLen).trimEnd() + "…"

private fun isSameDay(a: Long, b: Long): Boolean {
    val fmtDay = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
    return fmtDay.format(Date(a)) == fmtDay.format(Date(b))
}

private fun isSameYear(a: Long, b: Long): Boolean {
    val fmtY = SimpleDateFormat("yyyy", Locale.getDefault())
    return fmtY.format(Date(a)) == fmtY.format(Date(b))
}
