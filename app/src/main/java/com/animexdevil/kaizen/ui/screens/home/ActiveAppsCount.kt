package com.animexdevil.kaizen.ui.screens.home

import com.animexdevil.kaizen.data.db.entity.AppGroup
import com.animexdevil.kaizen.data.db.entity.AppGroupMember
import com.animexdevil.kaizen.data.db.entity.BlockRule
import com.animexdevil.kaizen.data.repository.RuleSnapshot
import com.animexdevil.kaizen.domain.engine.CoveredApps
import com.animexdevil.kaizen.domain.packages.AppCategory

/**
 * The Home tile "Active Apps": how many apps a rule that is on covers (spec 3.2), counting an app
 * with its own rule and a blocking group once.
 *
 * It used to count the packages named by enabled rule rows, which missed every app a group covers.
 * Now the rows go through [RuleSnapshot.of], the mapping block evaluation reads, and
 * [CoveredApps] asks the engine's own resolver. [rules] may hold disabled rows; only enabled ones
 * cover anything. [launchable] (each launchable app's category), [essentials] and [browsers] are the
 * device facts an All apps or group rule needs (see [CoveredApps]).
 */
fun activeAppsCount(
    rules: List<BlockRule>,
    groups: List<AppGroup>,
    members: List<AppGroupMember>,
    launchable: Map<String, AppCategory>,
    essentials: Set<String>,
    browsers: Set<String>
): Int {
    val snapshot = RuleSnapshot.of(rules.filter { it.enabled }, groups, members)
    return CoveredApps.packages(snapshot.ruleData, snapshot.membership, launchable, essentials, browsers).size
}
