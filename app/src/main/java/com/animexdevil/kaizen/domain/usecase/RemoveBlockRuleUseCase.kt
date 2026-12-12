package com.animexdevil.kaizen.domain.usecase

import com.animexdevil.kaizen.data.repository.BlockRuleRepository
import javax.inject.Inject

class RemoveBlockRuleUseCase @Inject constructor(
    private val blockRuleRepository: BlockRuleRepository
) {

    suspend fun invoke(ruleId: Long) = blockRuleRepository.deleteRule(ruleId)
}
