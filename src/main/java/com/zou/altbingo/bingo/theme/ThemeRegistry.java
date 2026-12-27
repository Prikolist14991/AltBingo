package com.zou.altbingo.bingo.theme;

import java.util.List;

public final class ThemeRegistry {
    private static boolean initialized = false;

    private ThemeRegistry() {
    }

    public static synchronized void init() {
        if (initialized) {
            return;
        }
        new ExplorerTheme();
        new TechTheme();
        new BattleTheme();
        new CollectorTheme();
        initialized = true;
    }

    public static List<BingoTheme> all() {
        init();
        return BingoTheme.all();
    }
}
