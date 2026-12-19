package com.example.projectstudy.navigation;

import android.app.Activity;
import android.content.Intent;

import com.example.projectstudy.core.model.Destination;
import com.example.projectstudy.core.navigation.Navigator;
import com.example.projectstudy.home.HomeActivity;
import com.example.projectstudy.notes.ui.NotesActivity;
import com.example.projectstudy.settings.ui.SettingsActivity;
import com.example.projectstudy.stats.ui.StatsActivity;
import com.example.projectstudy.tasks.ui.TasksActivity;
import com.example.projectstudy.timer.ui.TimerActivity;

import java.lang.ref.WeakReference;

import javax.inject.Inject;
import javax.inject.Singleton;

@Singleton
public class ActivityNavigator implements Navigator {

    private WeakReference<Activity> currentActivityRef = new WeakReference<>(null);

    @Inject
    public ActivityNavigator() {
    }

    public void setCurrentActivity(Activity activity) {
        this.currentActivityRef = new WeakReference<>(activity);
    }

    public void clearCurrentActivity(Activity activity) {
        Activity current = currentActivityRef.get();
        if (current == activity) {
            currentActivityRef.clear();
        }
    }

    @Override
    public void navigate(Destination destination) {
        Activity current = currentActivityRef.get();
        if (current == null || current.isFinishing() || current.isDestroyed() || destination == null) {
            return;
        }

        if (destination == Destination.HOME) {
            if (!(current instanceof HomeActivity)) {
                current.finish();
                current.overridePendingTransition(0, 0);
            }
            return;
        }

        if (destination == Destination.SETTINGS) {
            current.startActivity(new Intent(current, SettingsActivity.class));
            return;
        }

        Class<?> targetClass = activityClassFor(destination);
        if (targetClass == null || current.getClass() == targetClass) {
            return;
        }

        Intent intent = new Intent(current, targetClass);
        current.startActivity(intent);
        current.overridePendingTransition(0, 0);
        if (!(current instanceof HomeActivity)) {
            current.finish();
        }
    }

    private Class<?> activityClassFor(Destination destination) {
        switch (destination) {
            case NOTES:
                return NotesActivity.class;
            case TASKS:
                return TasksActivity.class;
            case TIMER:
                return TimerActivity.class;
            case STATS:
                return StatsActivity.class;
            default:
                return null;
        }
    }
}
