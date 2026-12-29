package com.example.parisrunner;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;

public class TetherRescueSystem {
    public static final float MAX_TETHER_DIST = 430f;

    public float pulseTimer = 0f;
    public float lastFromX, lastFromY, lastToX, lastToY;

    public void update(float dt, SessionManager session, LevelData lvl,
                       float p1x, float p1y,
                       float[] p2Pos, float[] p2Vel,
                       float spawnX, float spawnY, SoundFX sfx) {
        if (pulseTimer > 0f) {
            pulseTimer = Math.max(0f, pulseTimer - dt);
        }
        if (session.mode != SessionManager.PlayMode.COOP_LOCAL) return;

        float p2x = p2Pos[0];
        float p2y = p2Pos[1];
        float dist = (float) Math.hypot(p2x - p1x, p2y - p1y);

        boolean fellOut = p2y > 960f;
        boolean tooFar = dist > MAX_TETHER_DIST;

        if (fellOut || tooFar) {
            float targetX = spawnX;
            float targetY = spawnY;

            for (LevelData.Checkpoint cp : lvl.checkpoints) {
                if (cp.activated) {
                    targetX = cp.x;
                    targetY = cp.y;
                }
            }

            lastFromX = p2x;
            lastFromY = p2y;
            p2Pos[0] = targetX;
            p2Pos[1] = targetY;
            p2Vel[0] = 0f;
            p2Vel[1] = 0f;
            lastToX = targetX;
            lastToY = targetY;

            pulseTimer = 0.65f;
            session.p1Rescues++;
            sfx.playCheckpoint();
        }
    }

    public void draw(Canvas c, Paint paint, float camX, float camY,
                     float p1x, float p1y, float p2x, float p2y, boolean coopActive) {
        if (!coopActive) return;

        paint.setColor(0x66FFE07D);
        c.drawLine(p1x - camX, p1y - camY, p2x - camX, p2y - camY, paint);

        if (pulseTimer > 0f) {
            paint.setColor(0xFFFFE07D);
            c.drawCircle(lastToX - camX, lastToY - camY, 14f * (pulseTimer / 0.65f), paint);
        }
    }

    public static boolean isInsideCamera(float x, float y, float camX, float camY, float vw, float vh) {
        RectF view = new RectF(camX - 40f, camY - 40f, camX + vw + 40f, camY + vh + 40f);
        return view.contains(x, y);
    }
}
