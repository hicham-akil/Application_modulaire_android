package com.example.projectstudy;

import com.example.projectstudy.core.navigation.Navigator;

import javax.inject.Singleton;

import dagger.Binds;
import dagger.Module;

@Module
public abstract class NavigationModule {

    @Binds
    @Singleton
    public abstract Navigator bindNavigator(ActivityNavigator impl);
}
