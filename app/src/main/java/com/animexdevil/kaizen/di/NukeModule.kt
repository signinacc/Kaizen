package com.animexdevil.kaizen.di

import com.animexdevil.kaizen.domain.nuke.NukeClock
import com.animexdevil.kaizen.domain.nuke.NukeEnforcement
import com.animexdevil.kaizen.service.AndroidNukeClock
import com.animexdevil.kaizen.service.NukeEnforcementSource
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class NukeModule {
    @Binds
    abstract fun bindNukeEnforcement(impl: NukeEnforcementSource): NukeEnforcement

    @Binds
    abstract fun bindNukeClock(impl: AndroidNukeClock): NukeClock
}
