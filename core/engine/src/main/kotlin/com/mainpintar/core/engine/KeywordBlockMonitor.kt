package com.mainpintar.core.engine

import com.mainpintar.core.data.repository.KeywordBlockRepository
import com.mainpintar.core.domain.model.KeywordBlock
import com.mainpintar.core.domain.model.KeywordBlockAction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KeywordBlockMonitor @Inject constructor(
    private val keywordBlockRepository: KeywordBlockRepository
) {

    /**
     * Check if input text matches any active keyword blocks for a family.
     * Returns the first matching block with the highest priority action.
     */
    suspend fun checkText(familyId: String, inputText: String): KeywordBlockMatch? {
        val blocks = keywordBlockRepository.getActiveBlocks(familyId)
        for (block in blocks) {
            if (block.matches(inputText)) {
                return KeywordBlockMatch(block = block, matchedText = inputText)
            }
        }
        return null
    }

    /**
     * Get a flow of active keyword blocks for real-time monitoring.
     */
    fun observeBlocks(familyId: String): Flow<List<KeywordBlock>> =
        keywordBlockRepository.observeActiveBlocks(familyId)

    /**
     * Priority order for actions: BLOCK_APP > LOCK_SCREEN > SHOW_WARNING
     */
    fun getHighestPriorityAction(blocks: List<KeywordBlock>): KeywordBlockAction? {
        return blocks
            .map { it.action }
            .maxByOrNull { actionPriority(it) }
    }

    private fun actionPriority(action: KeywordBlockAction): Int = when (action) {
        KeywordBlockAction.BLOCK_APP -> 3
        KeywordBlockAction.LOCK_SCREEN -> 2
        KeywordBlockAction.SHOW_WARNING -> 1
    }
}

data class KeywordBlockMatch(
    val block: KeywordBlock,
    val matchedText: String
) {
    val action: KeywordBlockAction = block.action
    val lockDurationMinutes: Int = block.lockDurationMinutes
}

