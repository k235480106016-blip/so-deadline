package com.example.ui

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

private val VietnameseLocale: Locale = Locale.Builder().setLanguage("vi").setRegion("VN").build()

const val MILLIS_PER_MINUTE = 60_000L
const val MILLIS_PER_HOUR = 60 * MILLIS_PER_MINUTE
const val MILLIS_PER_DAY = 24 * MILLIS_PER_HOUR
const val THREE_DAYS_MILLIS = 3 * MILLIS_PER_DAY

enum class AssignmentFilter {
    PENDING,
    COMPLETED,
    ALL,
}

enum class UrgencyLevel {
    OVERDUE_OR_URGENT, // Đỏ: quá hạn hoặc còn dưới 24 giờ
    SOON,              // Cam: còn từ 24 giờ đến dưới 3 ngày
    SAFE,              // Xanh: còn từ 3 ngày trở lên
    COMPLETED,         // Đã hoàn thành
}

fun computeUrgency(
    dueAtMillis: Long,
    nowMillis: Long,
    isCompleted: Boolean,
): UrgencyLevel {
    if (isCompleted) return UrgencyLevel.COMPLETED
    val remaining = dueAtMillis - nowMillis
    return when {
        remaining < MILLIS_PER_DAY -> UrgencyLevel.OVERDUE_OR_URGENT
        remaining < THREE_DAYS_MILLIS -> UrgencyLevel.SOON
        else -> UrgencyLevel.SAFE
    }
}

fun formatRemainingTime(
    dueAtMillis: Long,
    nowMillis: Long,
    isCompleted: Boolean,
): String {
    if (isCompleted) return "Đã hoàn thành"
    val diff = dueAtMillis - nowMillis
    val absDiff = abs(diff)

    if (absDiff < MILLIS_PER_MINUTE) {
        return if (diff < 0) "Quá hạn vừa xong" else "Còn dưới 1 phút"
    }

    val days = absDiff / MILLIS_PER_DAY
    val hours = (absDiff % MILLIS_PER_DAY) / MILLIS_PER_HOUR
    val minutes = (absDiff % MILLIS_PER_HOUR) / MILLIS_PER_MINUTE

    val durationText = when {
        days >= 7 -> "$days ngày"
        days >= 1 && hours > 0 -> "$days ngày $hours giờ"
        days >= 1 -> "$days ngày"
        hours >= 1 && minutes > 0 -> "$hours giờ $minutes phút"
        hours >= 1 -> "$hours giờ"
        else -> "$minutes phút"
    }

    return if (diff < 0) "Quá hạn $durationText" else "Còn $durationText"
}

private fun dayOfWeekShortVi(dayOfWeek: Int): String = when (dayOfWeek) {
    Calendar.MONDAY -> "T2"
    Calendar.TUESDAY -> "T3"
    Calendar.WEDNESDAY -> "T4"
    Calendar.THURSDAY -> "T5"
    Calendar.FRIDAY -> "T6"
    Calendar.SATURDAY -> "T7"
    Calendar.SUNDAY -> "CN"
    else -> ""
}

private fun dayOfWeekFullVi(dayOfWeek: Int): String = when (dayOfWeek) {
    Calendar.MONDAY -> "Thứ Hai"
    Calendar.TUESDAY -> "Thứ Ba"
    Calendar.WEDNESDAY -> "Thứ Tư"
    Calendar.THURSDAY -> "Thứ Năm"
    Calendar.FRIDAY -> "Thứ Sáu"
    Calendar.SATURDAY -> "Thứ Bảy"
    Calendar.SUNDAY -> "Chủ Nhật"
    else -> ""
}

fun formatTimeOnly(millis: Long): String {
    val formatter = SimpleDateFormat("HH:mm", VietnameseLocale)
    return formatter.format(Date(millis))
}

fun formatDateOnly(millis: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    val dayShort = dayOfWeekShortVi(cal.get(Calendar.DAY_OF_WEEK))
    val dateStr = SimpleDateFormat("dd/MM/yyyy", VietnameseLocale).format(Date(millis))
    return "$dayShort, $dateStr"
}

fun formatDeadlineDateTime(millis: Long): String {
    return "${formatTimeOnly(millis)} • ${formatDateOnly(millis)}"
}

fun formatHeaderDate(millis: Long): String {
    val cal = Calendar.getInstance().apply { timeInMillis = millis }
    val dayFull = dayOfWeekFullVi(cal.get(Calendar.DAY_OF_WEEK))
    val dateStr = SimpleDateFormat("dd 'tháng' MM, yyyy", VietnameseLocale).format(Date(millis))
    return "$dayFull, $dateStr"
}

fun defaultDueTimeMillis(): Long {
    return Calendar.getInstance().apply {
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 23)
        set(Calendar.MINUTE, 59)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

fun mergeDateAndTime(dateUtcMillis: Long, hour: Int, minute: Int): Long {
    val utcCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = dateUtcMillis
    }
    return Calendar.getInstance().apply {
        set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
        set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
        set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
        set(Calendar.HOUR_OF_DAY, hour)
        set(Calendar.MINUTE, minute)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
}

fun localMillisToUtcDatePickerMillis(localMillis: Long): Long {
    val localCal = Calendar.getInstance().apply { timeInMillis = localMillis }
    return Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
        clear()
        set(Calendar.YEAR, localCal.get(Calendar.YEAR))
        set(Calendar.MONTH, localCal.get(Calendar.MONTH))
        set(Calendar.DAY_OF_MONTH, localCal.get(Calendar.DAY_OF_MONTH))
    }.timeInMillis
}
