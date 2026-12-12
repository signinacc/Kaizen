package com.animexdevil.kaizen.domain.engine

import com.animexdevil.kaizen.domain.groups.GroupDefinition
import com.animexdevil.kaizen.domain.groups.GroupMembershipResolver

/** A resolver whose groups hold only hand-added apps: `membership(10L to "com.a", 10L to "com.b")`. */
internal fun membership(vararg pairs: Pair<Long, String>): GroupMembershipResolver =
    GroupMembershipResolver(
        pairs.groupBy({ it.first }, { it.second }).map { (id, pkgs) -> GroupDefinition(id, includes = pkgs.toSet()) }
    )
