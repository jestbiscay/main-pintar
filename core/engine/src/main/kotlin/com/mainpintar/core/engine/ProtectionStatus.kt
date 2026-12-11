package com.mainpintar.core.engine

/**
 * ProtectionStatus - shared across engine components.
 * Tracks whether the monitoring service is healthy and why it may be down.
 */
data class ProtectionStatus(
    val monitoringUp: Boolean,
    val reason: String? = null,
    val graceEndsAt: Long = 0,
    val tamperIssues: List<String> = emptyList()
)

