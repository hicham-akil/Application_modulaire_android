package com.example.projectstudy.ui.nav;

import com.example.projectstudy.ui.R;

import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.projectstudy.core.model.Destination;
import com.example.projectstudy.core.navigation.Navigator;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public final class BottomNavBinder {

    public interface NavigationInterceptor {
        boolean shouldIntercept(Destination target);
    }

    private BottomNavBinder() {
    }

    public static void bind(AppCompatActivity activity, Destination current, Navigator navigator) {
        bind(activity, current, navigator, null);
    }

    public static void bind(AppCompatActivity activity,
                            Destination current,
                            Navigator navigator,
                            NavigationInterceptor interceptor) {
        BottomNavigationView bottomNav = activity.findViewById(R.id.ui_bottom_nav);
        if (bottomNav == null) {
            return;
        }

        final int initialBottomPadding = bottomNav.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(bottomNav, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(),
                    initialBottomPadding + systemBars.bottom);
            return insets;
        });

        bottomNav.setSelectedItemId(menuIdFor(current));
        bottomNav.setOnItemReselectedListener(item -> {
            // Intentionally ignored
        });
        bottomNav.setOnItemSelectedListener(item -> handleSelection(item, current, navigator, interceptor));
    }

    private static boolean handleSelection(MenuItem item,
                                           Destination current,
                                           Navigator navigator,
                                           NavigationInterceptor interceptor) {
        Destination target = destinationFor(item.getItemId());
        if (target == null || target == current) {
            return true;
        }
        if (interceptor != null && interceptor.shouldIntercept(target)) {
            return false;
        }
        if (navigator != null) {
            navigator.navigate(target);
        }
        return true;
    }

    private static int menuIdFor(Destination destination) {
        if (destination == null) {
            return R.id.ui_nav_home;
        }
        switch (destination) {
            case NOTES:
                return R.id.ui_nav_notes;
            case TASKS:
                return R.id.ui_nav_tasks;
            case TIMER:
                return R.id.ui_nav_timer;
            case STATS:
                return R.id.ui_nav_stats;
            case HOME:
            default:
                return R.id.ui_nav_home;
        }
    }

    private static Destination destinationFor(int itemId) {
        if (itemId == R.id.ui_nav_home) {
            return Destination.HOME;
        } else if (itemId == R.id.ui_nav_notes) {
            return Destination.NOTES;
        } else if (itemId == R.id.ui_nav_tasks) {
            return Destination.TASKS;
        } else if (itemId == R.id.ui_nav_timer) {
            return Destination.TIMER;
        } else if (itemId == R.id.ui_nav_stats) {
            return Destination.STATS;
        }
        return null;
    }
}
