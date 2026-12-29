package com.example.parisrunner;

import android.graphics.Color;

public class CharacterProfile {
    public enum Type { MATHIEU, MARIE }

    public final Type type;
    public final String nameAr;
    public final String roleAr;
    public final float runSpeed;
    public final float jumpVelocity;
    public final float dashSpeed;
    public final float dashDuration;
    public final float wallSlideSpeed;
    public final float windResistance;
    public final int primaryColor;
    public final int exhaustedColor;

    private CharacterProfile(Type type, String nameAr, String roleAr,
                             float runSpeed, float jumpVelocity, float dashSpeed,
                             float dashDuration, float wallSlideSpeed, float windResistance,
                             int primaryColor, int exhaustedColor) {
        this.type = type;
        this.nameAr = nameAr;
        this.roleAr = roleAr;
        this.runSpeed = runSpeed;
        this.jumpVelocity = jumpVelocity;
        this.dashSpeed = dashSpeed;
        this.dashDuration = dashDuration;
        this.wallSlideSpeed = wallSlideSpeed;
        this.windResistance = windResistance;
        this.primaryColor = primaryColor;
        this.exhaustedColor = exhaustedColor;
    }

    public static CharacterProfile mathieu() {
        return new CharacterProfile(
            Type.MATHIEU, "ماثيو", "اندفاع أطول وثبات ضد الرياح",
            490f, -770f, 1560f, 0.18f, 195f, 0.55f,
            Color.rgb(90, 215, 255), Color.rgb(70, 115, 145)
        );
    }

    public static CharacterProfile marie() {
        return new CharacterProfile(
            Type.MARIE, "ميري", "قفز أعلى وانزلاق أبطأ على الجدران",
            455f, -855f, 1380f, 0.15f, 105f, 0.92f,
            Color.rgb(255, 130, 175), Color.rgb(155, 85, 115)
        );
    }
}
