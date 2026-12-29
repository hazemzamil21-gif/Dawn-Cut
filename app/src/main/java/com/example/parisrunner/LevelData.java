package com.example.parisrunner;

import java.util.ArrayList;
import java.util.List;

public class LevelData {
    public static class Checkpoint {
        public final float x;
        public final float y;
        public boolean activated;

        public Checkpoint(float x, float y) {
            this.x = x;
            this.y = y;
        }
    }

    public final int chapter;
    public final float spawnX;
    public final float spawnY;
    public final List<Checkpoint> checkpoints = new ArrayList<>();

    public LevelData(int chapter, float spawnX, float spawnY) {
        this.chapter = chapter;
        this.spawnX = spawnX;
        this.spawnY = spawnY;
        checkpoints.add(new Checkpoint(spawnX, spawnY));
    }

    public static LevelData forChapter(int chapter) {
        LevelData lvl = new LevelData(chapter, 140f, 520f);
        lvl.checkpoints.add(new Checkpoint(920f, 500f));
        lvl.checkpoints.add(new Checkpoint(1840f, 440f));
        return lvl;
    }
}
