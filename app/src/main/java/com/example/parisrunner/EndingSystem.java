package com.example.parisrunner;

import android.content.Context;
import android.content.SharedPreferences;

public class EndingSystem {
    public enum EndingType {
        NONE,
        MARIE_ALONE,
        MATHIEU_ALONE,
        BOTH_TOGETHER
    }

    private static final String PREFS = "paris_endings";
    private final SharedPreferences prefs;

    public EndingSystem(Context context) {
        this.prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public void unlock(EndingType ending) {
        if (ending == EndingType.NONE) return;
        prefs.edit().putBoolean(ending.name(), true).apply();
    }

    public boolean isUnlocked(EndingType ending) {
        return prefs.getBoolean(ending.name(), false);
    }

    public int unlockedCount() {
        int count = 0;
        if (isUnlocked(EndingType.MARIE_ALONE)) count++;
        if (isUnlocked(EndingType.MATHIEU_ALONE)) count++;
        if (isUnlocked(EndingType.BOTH_TOGETHER)) count++;
        return count;
    }

    public static String titleAr(EndingType ending) {
        switch (ending) {
            case MARIE_ALONE:
                return "النهاية 1: خيانة ميري";
            case MATHIEU_ALONE:
                return "النهاية 2: غدر ماثيو";
            case BOTH_TOGETHER:
                return "النهاية 3: نجمتا باريس";
            default:
                return "";
        }
    }

    public static String epilogueAr(EndingType ending) {
        switch (ending) {
            case MARIE_ALONE:
                return "دفعت ميري ماثيو نحو الهاوية وابتلعت قوة النجمة؛ برج إيفل يلمع باسمها وحدها.";
            case MATHIEU_ALONE:
                return "خان ماثيو العهد واستأثر بالنجمة، تاركاً ميري في العتمة تحت أقدامه.";
            case BOTH_TOGETHER:
                return "رفضا الخيانة وتقاسما النجمة، فأشرق الفجر على باريس دون ظلال.";
            default:
                return "";
        }
    }

    public static String voiceKey(EndingType ending) {
        switch (ending) {
            case MARIE_ALONE:
                return "vo_en_betrayal_marie";
            case MATHIEU_ALONE:
                return "vo_en_betrayal_mathieu";
            case BOTH_TOGETHER:
                return "vo_en_ending_both";
            default:
                return "";
        }
    }
}
