package com.iptech.trakie.model

data class LogEntry (
    val device: String,
    val date: String,
    val time: String,
    val status: String,
    val source: String
)