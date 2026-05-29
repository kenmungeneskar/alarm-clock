package com.example.alarmclock

data class Alarm(
    val id: Long = System.currentTimeMillis(),
    val hour: Int,
    val minute: Int,
    val enabled: Boolean = true,
    val label: String = "",
    val repeatDays: Set<Int> = emptySet() // 0=Sun, 1=Mon, ..., 6=Sat
)
