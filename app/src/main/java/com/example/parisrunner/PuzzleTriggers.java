package com.example.parisrunner;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import java.util.ArrayList;
import java.util.List;

public class PuzzleTriggers {
    public enum RequiredRole {
        ANY,
        MATHIEU_WIND_BRACE,
        MARIE_HIGH_LEDGE
    }

    public static class TriggerZone {
        public final RectF bounds;
        public final RequiredRole requiredRole;
        public boolean activated;

        public TriggerZone(float left, float top, float right, float bottom, RequiredRole role) {
            this.bounds = new RectF(left, top, right, bottom);
            this.requiredRole = role;
        }
    }

    public final List<TriggerZone> zones = new ArrayList<>();
    public float spotlightAngle = 0f;
    public boolean sirenBoostActive = false;

    public void loadDefaultForChapter(int chapter) {
        zones.clear();
        zones.add(new TriggerZone(640f, 490f, 720f, 540f, RequiredRole.MATHIEU_WIND_BRACE));
        zones.add(new TriggerZone(1320f, 410f, 1410f, 470f, RequiredRole.MARIE_HIGH_LEDGE));
        if (chapter >= 6) {
            zones.add(new TriggerZone(2100f, 380f, 2200f, 440f, RequiredRole.ANY));
        }
    }

    public void update(float dt, float p1x, float p1y, CharacterProfile.Type p1Type,
                       boolean coopActive, float p2x, float p2y, CharacterProfile.Type p2Type) {
        float speed = sirenBoostActive ? 1.8f : 1.0f;
        spotlightAngle += dt * speed;

        for (TriggerZone z : zones) {
            boolean p1Match = z.bounds.contains(p1x, p1y) && matches(z.requiredRole, p1Type);
            boolean p2Match = coopActive && z.bounds.contains(p2x, p2y) && matches(z.requiredRole, p2Type);
            if (p1Match || p2Match) {
                z.activated = true;
            }
        }
    }

    private boolean matches(RequiredRole role, CharacterProfile.Type type) {
        if (role == RequiredRole.ANY) return true;
        if (role == RequiredRole.MATHIEU_WIND_BRACE) return type == CharacterProfile.Type.MATHIEU;
        if (role == RequiredRole.MARIE_HIGH_LEDGE) return type == CharacterProfile.Type.MARIE;
        return false;
    }

    public void draw(Canvas c, Paint paint, float camX, float camY) {
        for (TriggerZone z : zones) {
            paint.setColor(z.activated ? 0x8852E5A0 : 0x66FFD166);
            RectF screenRect = new RectF(
                z.bounds.left - camX,
                z.bounds.top - camY,
                z.bounds.right - camX,
                z.bounds.bottom - camY
            );
            c.drawRect(screenRect, paint);
        }
    }
}
