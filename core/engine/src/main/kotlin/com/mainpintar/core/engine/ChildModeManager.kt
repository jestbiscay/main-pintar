package com.mainpintar.core.engine

import com.mainpintar.core.data.repository.ChildModeSessionRepository
import com.mainpintar.core.domain.model.ChildModeConfig
import com.mainpintar.core.domain.model.ChildModeSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChildModeManager @Inject constructor(
    private val childModeSessionRepository: ChildModeSessionRepository,
    private val scope: CoroutineScope
) {

    private val _activeSession = MutableStateFlow<ChildModeSession?>(null)
    val activeSession: StateFlow<ChildModeSession?> = _activeSession.asStateFlow()

    private val _timeRemaining = MutableStateFlow<Long>(0)
    val timeRemaining: StateFlow<Long> = _timeRemaining.asStateFlow()

    private var countdownJob: Job? = null

    /**
     * Start a child mode session on the parent's device.
     * Returns the created session or null if there's already an active session.
     */
    suspend fun startChildMode(
        parentUserId: String,
        config: ChildModeConfig
    ): ChildModeSession? {
        // Check if there's already an active session
        val existing = childModeSessionRepository.getActiveSession(parentUserId)
        if (existing != null && existing.isActive && !existing.isExpired) {
            return null // Already in child mode
        }

        val now = System.currentTimeMillis()
        val endsAt = now + (config.durationMinutes * 60_000L)

        val session = ChildModeSession(
            parentUserId = parentUserId,
            childId = config.childId,
            startedAt = now,
            durationMinutes = config.durationMinutes,
            endsAt = endsAt,
            isActive = true,
            allowedApps = config.allowedApps,
            blockedApps = config.blockedApps,
            tokenBudget = config.tokenBudget
        )

        val id = childModeSessionRepository.startSession(session)
        val createdSession = session.copy(id = id)

        _activeSession.value = createdSession
        startCountdown(createdSession)

        return createdSession
    }

    /**
     * End the current child mode session early.
     */
    suspend fun endChildMode(parentUserId: String): Boolean {
        val session = _activeSession.value
            ?: return false

        if (session.parentUserId != parentUserId) return false

        countdownJob?.cancel()
        countdownJob = null

        childModeSessionRepository.endSession(session.id, parentUserId)
        _activeSession.value = null
        _timeRemaining.value = 0

        return true
    }

    /**
     * Check if child mode is currently active.
     */
    fun isChildModeActive(): Boolean {
        val session = _activeSession.value
        return session != null && session.isActive && !session.isExpired
    }

    /**
     * Get the currently active session.
     */
    fun getActiveSession(): ChildModeSession? = _activeSession.value

    /**
     * Check if a specific app is allowed in child mode.
     */
    fun isAppAllowed(packageName: String): Boolean {
        val session = _activeSession.value
            ?: return true // No child mode = all apps allowed

        if (!session.isActive || session.isExpired) return true

        // If allowed apps list is not empty, only those apps are allowed
        if (session.allowedApps.isNotEmpty()) {
            return session.allowedApps.contains(packageName)
        }

        // Otherwise, check blocked apps
        return !session.blockedApps.contains(packageName)
    }

    /**
     * Record token usage during child mode.
     */
    suspend fun recordTokenUsage(amount: Long) {
        val session = _activeSession.value ?: return
        if (!session.isActive || session.isExpired) return

        val newTokensUsed = session.tokensUsed + amount
        if (session.tokenBudget > 0 && newTokensUsed > session.tokenBudget) {
            // Token budget exceeded - could trigger auto-end
            endChildMode(session.parentUserId)
            return
        }

        childModeSessionRepository.addTokensUsed(session.id, amount)
        _activeSession.value = session.copy(tokensUsed = newTokensUsed)
    }

    private fun startCountdown(session: ChildModeSession) {
        countdownJob?.cancel()
        countdownJob = scope.launch(Dispatchers.Main) {
            while (isActive) {
                val remaining = session.remainingMinutes
                _timeRemaining.value = remaining * 60_000 // milliseconds

                if (remaining <= 0) {
                    // Time expired - auto end
                    endChildMode(session.parentUserId)
                    break
                }

                try {
                    kotlinx.coroutines.delay(1000) // Update every second
                } catch (e: kotlinx.coroutines.JobCancellationException) {
                    break
                }
            }
        }
    }

    /**
     * Restore active session on app startup (e.g., after reboot).
     */
    suspend fun restoreActiveSession(parentUserId: String) {
        val session = childModeSessionRepository.getActiveSession(parentUserId)
        if (session != null && session.isActive && !session.isExpired) {
            _activeSession.value = session
            startCountdown(session)
        } else if (session != null && session.isExpired) {
            // Auto-end expired session
            childModeSessionRepository.endSession(session.id, System.currentTimeMillis(), "AUTO_EXPIRY")
        }
    }

    /**
     * Get formatted time remaining string (MM:SS).
     */
    fun getFormattedTimeRemaining(): String {
        val ms = _timeRemaining.value
        val minutes = ms / 60_000
        val seconds = (ms % 60_000) / 1000
        return String.format("%02d:%02d", minutes, seconds)
    }
}

