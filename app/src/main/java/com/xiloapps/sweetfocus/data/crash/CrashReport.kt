package com.xiloapps.sweetfocus.data.crash

data class CrashReport(
    val timestampMillis: Long,
    val threadName: String,
    val exceptionClass: String,
    val message: String?,
    val stackTrace: String
)
