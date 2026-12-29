package com.example.parisrunner;

public class SessionManager {
    public enum PlayMode {
        SOLO_AI,     // لاعب واحد + تبديل + رفيق ذكي
        COOP_LOCAL   // لاعبان على نفس الجهاز بكاميرا مشتركة
    }

    public enum TieBreakerState {
        NONE,
        RACE_TO_STAR,
        FINAL_BUTTON_DUEL
    }

    public PlayMode mode = PlayMode.SOLO_AI;
    public boolean p1Left, p1Right;
    public boolean p2Left, p2Right;
    public int p1Postcards = 0;
    public int p2Postcards = 0;
    public int p1Rescues = 0;
    public int p2Rescues = 0;
    public EndingSystem.EndingType p1Choice = EndingSystem.EndingType.NONE;
    public EndingSystem.EndingType p2Choice = EndingSystem.EndingType.NONE;
    public TieBreakerState tieBreaker = TieBreakerState.NONE;

    public void resetMatchStats() {
        p1Postcards = 0;
        p2Postcards = 0;
        p1Rescues = 0;
        p2Rescues = 0;
        p1Choice = EndingSystem.EndingType.NONE;
        p2Choice = EndingSystem.EndingType.NONE;
        tieBreaker = TieBreakerState.NONE;
    }

    public void setMode(PlayMode newMode) {
        this.mode = newMode;
        p1Left = p1Right = p2Left = p2Right = false;
    }

    public EndingSystem.EndingType resolveEndingChoices() {
        if (mode == PlayMode.SOLO_AI) {
            return p1Choice != EndingSystem.EndingType.NONE ? p1Choice : EndingSystem.EndingType.BOTH_TOGETHER;
        }
        if (p1Choice == p2Choice && p1Choice != EndingSystem.EndingType.NONE) {
            tieBreaker = TieBreakerState.NONE;
            return p1Choice;
        }
        tieBreaker = TieBreakerState.FINAL_BUTTON_DUEL;
        return EndingSystem.EndingType.NONE;
    }
}
