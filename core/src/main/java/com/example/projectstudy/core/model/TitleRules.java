package com.example.projectstudy.core.model;

public final class TitleRules {
    public static final int MAX_LENGTH = 200;

    private TitleRules() {
    }

    public static String normalize(String title) {
        if (title == null) {
            return null;
        }
        String trimmed = title.trim();
        if (trimmed.isEmpty() || trimmed.length() > MAX_LENGTH) {
            return null;
        }
        return trimmed;
    }

    public static boolean isValid(String title) {
        return normalize(title) != null;
    }
}
