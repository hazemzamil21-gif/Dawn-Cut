package com.example.parisrunner;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

public class GameView extends SurfaceView implements SurfaceHolder.Callback, Runnable {
    private Thread thread;
    private volatile boolean running = false;
    private final SurfaceHolder holder;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    private final SessionManager session = new SessionManager();
    private final TetherRescueSystem tether = new TetherRescueSystem();
    private final JournalSaveSystem saveSystem;
    private final EndingSystem endingSystem;
    private final PuzzleTriggers puzzles = new PuzzleTriggers();
    private final SoundFX sfx;
    private final DialogueVoiceSystem dialogueVoice = new DialogueVoiceSystem();

    private LevelData level;
    private int chapter = 1;
    private float chapterTimer = 0f;

    private CharacterProfile p1Profile = CharacterProfile.mathieu();
    private CharacterProfile p2Profile = CharacterProfile.marie();

    private float p1x = 140f, p1y = 520f, p1vx = 0f, p1vy = 0f;
    private final float[] p2Pos = new float[]{190f, 520f};
    private final float[] p2Vel = new float[]{0f, 0f};

    private float camX = 0f, camY = 0f;
    private boolean moveRightTouch = false;

    private String currentLine = "ميري: النجمة تقترب، ابقَ قريباً مني.";
    private int visibleChars = 0;
    private float typeTimer = 0f;
    private boolean betrayalCuePlayed = false;

    public GameView(Context context) {
        super(context);
        holder = getHolder();
        holder.addCallback(this);
        saveSystem = new JournalSaveSystem(context);
        endingSystem = new EndingSystem(context);
        sfx = new SoundFX(context);
        loadChapter(saveSystem.getHighestUnlockedChapter());
    }

    private void loadChapter(int ch) {
        this.chapter = Math.max(1, Math.min(12, ch));
        this.level = LevelData.forChapter(this.chapter);
        this.puzzles.loadDefaultForChapter(this.chapter);
        this.chapterTimer = 0f;
        this.p1x = level.spawnX;
        this.p1y = level.spawnY;
        this.p1vx = 0f;
        this.p1vy = 0f;
        this.p2Pos[0] = level.spawnX + 45f;
        this.p2Pos[1] = level.spawnY;
        this.p2Vel[0] = 0f;
        this.p2Vel[1] = 0f;

        this.visibleChars = 0;
        this.typeTimer = 0f;
        this.betrayalCuePlayed = false;
        this.currentLine = (chapter == 12)
            ? "الفجر طلع... من يملك النجمة في النهاية؟"
            : "ماثيو: أسطح باريس تتحرك، لنكمل الصعود.";
    }

    public void resumeGame() {
        if (running) return;
        running = true;
        thread = new Thread(this);
        thread.start();
    }

    public void pauseGame() {
        running = false;
        if (thread != null) {
            try {
                thread.join(500);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
    }

    public void releaseAudio() {
        sfx.release();
        dialogueVoice.release();
    }

    @Override
    public void run() {
        long lastTime = System.nanoTime();
        while (running) {
            long now = System.nanoTime();
            float dt = Math.min(0.05f, (now - lastTime) / 1_000_000_000f);
            lastTime = now;

            update(dt);
            drawFrame();
        }
    }

    private void update(float dt) {
        float timeScale = saveSystem.isAssistSlow() ? 0.78f : 1.0f;
        float scaledDt = dt * timeScale;
        chapterTimer += dt;

        dialogueVoice.update(dt);
        if (visibleChars < currentLine.length()) {
            typeTimer += dt;
            if (typeTimer >= 0.045f) {
                typeTimer = 0f;
                char ch = currentLine.charAt(visibleChars);
                visibleChars++;
                boolean betrayalScene = (chapter == 12);
                if (betrayalScene && !betrayalCuePlayed) {
                    betrayalCuePlayed = true;
                    sfx.playBetrayalCue();
                }
                CharacterProfile.Type speaker = currentLine.startsWith("ميري")
                    ? CharacterProfile.Type.MARIE
                    : CharacterProfile.Type.MATHIEU;
                dialogueVoice.onCharTyped(speaker, betrayalScene, ch);
            }
        }

        boolean coop = session.mode == SessionManager.PlayMode.COOP_LOCAL;

        p1vx = moveRightTouch ? p1Profile.runSpeed : 0f;
        p1vy += 1900f * scaledDt;
        p1x += p1vx * scaledDt;
        p1y += p1vy * scaledDt;

        if (p1y > 560f) {
            p1y = 560f;
            p1vy = 0f;
        }

        if (coop) {
            float p2Input = session.p2Left ? -1f : (session.p2Right ? 1f : 0f);
            p2Vel[0] = p2Input * p2Profile.runSpeed;
            p2Vel[1] += 1900f * scaledDt;
            p2Pos[0] += p2Vel[0] * scaledDt;
            p2Pos[1] += p2Vel[1] * scaledDt;
            if (p2Pos[1] > 560f) {
                p2Pos[1] = 560f;
                p2Vel[1] = 0f;
            }
        } else {
            p2Pos[0] += (p1x - 56f - p2Pos[0]) * Math.min(1f, scaledDt * 6f);
            p2Pos[1] += (p1y - p2Pos[1]) * Math.min(1f, scaledDt * 6f);
        }

        tether.update(scaledDt, session, level, p1x, p1y, p2Pos, p2Vel, level.spawnX, level.spawnY, sfx);
        puzzles.update(scaledDt, p1x, p1y, p1Profile.type, coop, p2Pos[0], p2Pos[1], p2Profile.type);

        camX = Math.max(0f, p1x - getWidth() * 0.35f);
        camY = 0f;

        if (p1x > 2400f) {
            String rank = chapterTimer < 45f ? "S" : (chapterTimer < 90f ? "A" : "B");
            saveSystem.recordChapterRun(chapter, chapterTimer, session.p1Rescues, session.p1Postcards, rank);
            if (chapter == 12) {
                EndingSystem.EndingType resolved = session.resolveEndingChoices();
                if (resolved == EndingSystem.EndingType.NONE) {
                    resolved = EndingSystem.EndingType.BOTH_TOGETHER;
                }
                endingSystem.unlock(resolved);
                loadChapter(1);
            } else {
                saveSystem.unlockChapter(chapter + 1);
                loadChapter(chapter + 1);
            }
        }
    }

    private void drawFrame() {
        if (!holder.getSurface().isValid()) return;
        Canvas c = holder.lockCanvas();
        if (c == null) return;

        try {
            c.drawColor(Color.rgb(18, 22, 42));

            paint.setColor(Color.rgb(52, 60, 92));
            c.drawRect(0f, 596f, getWidth(), getHeight(), paint);

            puzzles.draw(c, paint, camX, camY);

            boolean coop = session.mode == SessionManager.PlayMode.COOP_LOCAL;
            tether.draw(c, paint, camX, camY, p1x, p1y, p2Pos[0], p2Pos[1], coop);

            paint.setColor(p1Profile.primaryColor);
            c.drawCircle(p1x - camX, p1y - 24f, 22f, paint);

            paint.setColor(p2Profile.primaryColor);
            c.drawCircle(p2Pos[0] - camX, p2Pos[1] - 24f, 20f, paint);

            paint.setColor(Color.WHITE);
            paint.setTextSize(34f);
            c.drawText("الفصل " + chapter + "/12 | " + session.mode.name(), 36f, 64f, paint);
            c.drawText(String.format("الوقت: %.1fs | النهايات: %d/3", chapterTimer, endingSystem.unlockedCount()), 36f, 108f, paint);

            int shown = Math.min(visibleChars, currentLine.length());
            String shownText = currentLine.substring(0, shown);
            paint.setColor(0xCC101428);
            c.drawRect(36f, getHeight() - 150f, getWidth() - 36f, getHeight() - 36f, paint);
            paint.setColor(Color.WHITE);
            paint.setTextSize(32f);
            c.drawText(shownText, 62f, getHeight() - 82f, paint);
        } finally {
            holder.unlockCanvasAndPost(c);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        int action = event.getActionMasked();
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_POINTER_DOWN) {
            float x = event.getX();
            if (x < getWidth() * 0.5f) {
                moveRightTouch = true;
            } else if (p1y >= 558f) {
                p1vy = p1Profile.jumpVelocity;
                sfx.playJump();
            }
            return true;
        } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
            moveRightTouch = false;
            return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public void surfaceCreated(SurfaceHolder holder) {
        resumeGame();
    }

    @Override
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {}

    @Override
    public void surfaceDestroyed(SurfaceHolder holder) {
        pauseGame();
    }
}
