package com.example.parisrunner;

import android.content.Context;
import android.content.SharedPreferences;

public class JournalSaveSystem {
    private static final String PREFS = "paris_journal_save";
    private final SharedPreferences prefs;

    public JournalSaveSystem(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public int getHighestUnlockedChapter() {
        return prefs.getInt("max_chapter", 1);
    }

    public void unlockChapter(int chapter) {
        int current = getHighestUnlockedChapter();
        if (chapter > current) {
            prefs.edit().putInt("max_chapter", Math.min(12, chapter)).apply();
        }
    }

    public void recordChapterRun(int chapter, float elapsedSec, int deaths, int postcards, String rank) {
        float prevBest = prefs.getFloat("best_time_ch_" + chapter, Float.MAX_VALUE);
        SharedPreferences.Editor ed = prefs.edit();
        if (elapsedSec < prevBest) {
            ed.putFloat("best_time_ch_" + chapter, elapsedSec);
        }
        int prevCards = prefs.getInt("cards_ch_" + chapter, 0);
        if (postcards > prevCards) {
            ed.putInt("cards_ch_" + chapter, postcards);
        }
        ed.putInt("deaths_ch_" + chapter, deaths);
        ed.putString("rank_ch_" + chapter, rank);
        ed.apply();
    }

    public float getBestTime(int chapter) {
        return prefs.getFloat("best_time_ch_" + chapter, -1f);
    }

    public String getRank(int chapter) {
        return prefs.getString("rank_ch_" + chapter, "-");
    }

    public void setAssistMode(boolean slowMo, boolean fastDash, boolean calmShadows) {
        prefs.edit()
            .putBoolean("assist_slow", slowMo)
            .putBoolean("assist_dash", fastDash)
            .putBoolean("assist_shadows", calmShadows)
            .apply();
    }

    public boolean isAssistSlow() { return prefs.getBoolean("assist_slow", false); }
    public boolean isAssistFastDash() { return prefs.getBoolean("assist_dash", false); }
    public boolean isAssistCalmShadows() { return prefs.getBoolean("assist_shadows", false); }

    public void unlockOutfit(String outfitId) {
        prefs.edit().putBoolean("outfit_" + outfitId, true).apply();
    }

    public boolean isOutfitUnlocked(String outfitId) {
        return prefs.getBoolean("outfit_" + outfitId, false);
    }

    public void setSelectedOutfit(String outfitId) {
        prefs.edit().putString("selected_outfit", outfitId).apply();
    }

    public String getSelectedOutfit() {
        return prefs.getString("selected_outfit", "classic");
    }
}
