package com.example.projectstudy.di;

import com.example.projectstudy.core.navigation.Navigator;
import com.example.projectstudy.navigation.ActivityNavigator;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;

@Module
public abstract class NavigationModule {

    @Binds
    @Singleton
    public abstract Navigator bindNavigator(ActivityNavigator impl);
}
