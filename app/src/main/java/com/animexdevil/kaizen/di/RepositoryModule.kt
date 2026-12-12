package com.animexdevil.kaizen.di

import android.content.Context
import com.animexdevil.kaizen.data.db.dao.AppGroupDao
import com.animexdevil.kaizen.data.db.dao.BlockRuleDao
import com.animexdevil.kaizen.data.db.dao.UsageEventDao
import com.animexdevil.kaizen.data.preferences.NudgePreferences
import com.animexdevil.kaizen.data.repository.BlockRuleRepository
import com.animexdevil.kaizen.data.repository.ContentFilter
import com.animexdevil.kaizen.data.repository.ContentFilterRepository
import com.animexdevil.kaizen.data.repository.InstalledAppsRepository
import com.animexdevil.kaizen.data.repository.ScreenTimeProvider
import com.animexdevil.kaizen.data.repository.SurfaceTimeRecorder
import com.animexdevil.kaizen.data.repository.UsageRepository
import com.animexdevil.kaizen.domain.engine.BlockEngine
import com.animexdevil.kaizen.domain.engine.RuleEvaluator
import com.animexdevil.kaizen.domain.engine.ScheduleEvaluator
import com.animexdevil.kaizen.domain.engine.TimeTracker
import com.animexdevil.kaizen.domain.logging.NudgeLog
import com.animexdevil.kaizen.domain.usage.SurfaceTime
import com.animexdevil.kaizen.ui.screens.stats.StatsCalculator
import com.animexdevil.kaizen.util.NudgeLogger
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideBlockRuleRepository(
        blockRuleDao: BlockRuleDao,
        appGroupDao: AppGroupDao
    ): BlockRuleRepository = BlockRuleRepository(blockRuleDao, appGroupDao)

    @Provides
    @Singleton
    fun provideUsageRepository(
        @ApplicationContext context: Context,
        usageEventDao: UsageEventDao,
        timeTracker: TimeTracker,
        screenTimeProvider: ScreenTimeProvider
    ): UsageRepository = UsageRepository(context, usageEventDao, timeTracker, screenTimeProvider)

    @Provides
    @Singleton
    fun provideNudgePreferences(
        @ApplicationContext context: Context
    ): NudgePreferences = NudgePreferences(context)

    @Provides
    @Singleton
    fun provideContentFilter(
        @ApplicationContext context: Context
    ): ContentFilter = ContentFilterRepository(context)

    @Provides
    @Singleton
    fun provideInstalledAppsRepository(
        @ApplicationContext context: Context
    ): InstalledAppsRepository = InstalledAppsRepository(context)

    @Provides
    fun provideBlockEngine(
        scheduleEvaluator: ScheduleEvaluator,
        nudgeLog: NudgeLog
    ): BlockEngine = BlockEngine(scheduleEvaluator, nudgeLog)

    @Provides
    @Singleton
    fun provideNudgeLog(logger: NudgeLogger): NudgeLog = logger

    @Provides
    fun provideRuleEvaluator(): RuleEvaluator = RuleEvaluator()

    @Provides
    fun provideTimeTracker(): TimeTracker = TimeTracker()

    @Provides
    fun provideStatsCalculator(timeTracker: TimeTracker): StatsCalculator = StatsCalculator(timeTracker)

    @Provides
    @Singleton
    fun provideScreenTimeProvider(
        @ApplicationContext context: Context,
        timeTracker: TimeTracker
    ): ScreenTimeProvider = ScreenTimeProvider(context, timeTracker)

    /** Feature and website time for daily limits (#190): the one recorder, read through its interface. */
    @Provides
    fun provideSurfaceTime(recorder: SurfaceTimeRecorder): SurfaceTime = recorder
}
