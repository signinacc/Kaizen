package com.animexdevil.kaizen.domain.usecase

import com.animexdevil.kaizen.data.db.entity.BlockRule
import com.animexdevil.kaizen.data.repository.BlockRuleRepository
import javax.inject.Inject

class AddBlockRuleUseCase @Inject constructor(
    private val blockRuleRepository: BlockRuleRepository
) {

    suspend fun invoke(rule: BlockRule): Long = blockRuleRepository.addRule(rule)
}
