package com.example.projectstudy.data.local.prefs;

import android.content.SharedPreferences;

import com.example.projectstudy.core.model.DayStudy;
import com.example.projectstudy.core.util.StudyDates;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class PrefsStudyLogRepositoryTest {

    private InMemorySharedPreferences prefs;
    private PrefsStudyLogRepository repository;

    @Before
    public void setUp() {
        prefs = new InMemorySharedPreferences();
        repository = new PrefsStudyLogRepository(prefs);
    }

    @Test
    public void addSession_accumulatesMinutesAndSessions() {
        repository.addSession(25);
        repository.addSession(15);
        repository.addSession(0);
        repository.addSession(-5);

        DayStudy today = repository.getToday();
        assertEquals(StudyDates.todayKey(), today.getDateKey());
        assertEquals(40, today.getMinutes());
        assertEquals(2, today.getSessions());
    }

    @Test
    public void addSession_concurrentCallsDoNotLoseUpdates() throws InterruptedException {
        int threads = 8;
        int sessionsPerThread = 25;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threads);

        for (int t = 0; t < threads; t++) {
            pool.submit(() -> {
                try {
                    startLatch.await();
                    for (int i = 0; i < sessionsPerThread; i++) {
                        repository.addSession(10);
                    }
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        startLatch.countDown();
        assertTrue(doneLatch.await(10, TimeUnit.SECONDS));
        pool.shutdown();

        DayStudy today = repository.getToday();
        assertEquals(threads * sessionsPerThread * 10, today.getMinutes());
        assertEquals(threads * sessionsPerThread, today.getSessions());
    }

    @Test
    public void getLastDays_returnsAscendingKeysEndingToday() {
        String today = StudyDates.todayKey();
        String twoDaysAgo = StudyDates.addDays(today, -2);
        prefs.putIntDirect("min_" + twoDaysAgo, 30);
        prefs.putIntDirect("ses_" + twoDaysAgo, 2);

        List<DayStudy> days = repository.getLastDays(3);
        assertEquals(3, days.size());
        assertEquals(twoDaysAgo, days.get(0).getDateKey());
        assertEquals(30, days.get(0).getMinutes());
        assertEquals(2, days.get(0).getSessions());
        assertEquals(StudyDates.addDays(today, -1), days.get(1).getDateKey());
        assertEquals(today, days.get(2).getDateKey());
    }

    @Test
    public void getRange_capsAt62AndHandlesInvalidStartKey() {
        assertTrue(repository.getRange("invalid", 7).isEmpty());
        assertTrue(repository.getRange("2026-01-01", 0).isEmpty());
        List<DayStudy> range = repository.getRange("2026-01-01", 100);
        assertEquals(62, range.size());
        assertEquals("2026-01-01", range.get(0).getDateKey());
        assertEquals("2026-03-03", range.get(61).getDateKey());
    }

    private static final class InMemorySharedPreferences implements SharedPreferences {
        private final Map<String, Object> values = new HashMap<>();

        synchronized void putIntDirect(String key, int value) {
            values.put(key, value);
        }

        @Override
        public synchronized Map<String, ?> getAll() {
            return new HashMap<>(values);
        }

        @Override
        public synchronized String getString(String key, String defValue) {
            Object v = values.get(key);
            return v instanceof String ? (String) v : defValue;
        }

        @Override
        @SuppressWarnings("unchecked")
        public synchronized Set<String> getStringSet(String key, Set<String> defValues) {
            Object v = values.get(key);
            return v instanceof Set ? (Set<String>) v : defValues;
        }

        @Override
        public synchronized int getInt(String key, int defValue) {
            Object v = values.get(key);
            return v instanceof Integer ? (Integer) v : defValue;
        }

        @Override
        public synchronized long getLong(String key, long defValue) {
            Object v = values.get(key);
            return v instanceof Long ? (Long) v : defValue;
        }

        @Override
        public synchronized float getFloat(String key, float defValue) {
            Object v = values.get(key);
            return v instanceof Float ? (Float) v : defValue;
        }

        @Override
        public synchronized boolean getBoolean(String key, boolean defValue) {
            Object v = values.get(key);
            return v instanceof Boolean ? (Boolean) v : defValue;
        }

        @Override
        public synchronized boolean contains(String key) {
            return values.containsKey(key);
        }

        @Override
        public Editor edit() {
            return new InMemoryEditor();
        }

        @Override
        public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {}

        @Override
        public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) {}

        private final class InMemoryEditor implements Editor {
            private final Map<String, Object> pending = new HashMap<>();
            private final List<String> removals = new ArrayList<>();
            private boolean clearAll;

            @Override
            public Editor putString(String key, String value) {
                pending.put(key, value);
                return this;
            }

            @Override
            public Editor putStringSet(String key, Set<String> values) {
                pending.put(key, values);
                return this;
            }

            @Override
            public Editor putInt(String key, int value) {
                pending.put(key, value);
                return this;
            }

            @Override
            public Editor putLong(String key, long value) {
                pending.put(key, value);
                return this;
            }

            @Override
            public Editor putFloat(String key, float value) {
                pending.put(key, value);
                return this;
            }

            @Override
            public Editor putBoolean(String key, boolean value) {
                pending.put(key, value);
                return this;
            }

            @Override
            public Editor remove(String key) {
                removals.add(key);
                return this;
            }

            @Override
            public Editor clear() {
                clearAll = true;
                return this;
            }

            @Override
            public boolean commit() {
                apply();
                return true;
            }

            @Override
            public void apply() {
                synchronized (InMemorySharedPreferences.this) {
                    if (clearAll) {
                        values.clear();
                    }
                    for (String k : removals) {
                        values.remove(k);
                    }
                    values.putAll(pending);
                }
            }
        }
    }
}
