package com.lanternbeyond;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Input.Keys;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.viewport.Viewport;

/**
 * One input layer for keyboard, mouse and touch. Everything else asks this class for logical buttons.
 * All coordinates exposed here are in virtual 480x270 space with y pointing DOWN.
 */
public class Controls {
    public static final int UP = 0, DOWN = 1, LEFT = 2, RIGHT = 3, CONFIRM = 4, CANCEL = 5, MENU = 6, COUNT = 7;

    // on-screen control layout (virtual pixels, y down)
    public static final float DPAD_X = 50, DPAD_Y = 220, DPAD_R = 42;
    public static final float A_X = 440, A_Y = 220, A_R = 24;
    public static final float B_X = 394, B_Y = 244, B_R = 19;
    public static final float M_X = 452, M_Y = 22, M_R = 16;

    private final boolean[] held = new boolean[COUNT];
    private final boolean[] prev = new boolean[COUNT];
    private final Viewport viewport;
    private final Vector2 tmp = new Vector2();

    /** True when the on-screen touch controls are shown and active. */
    public final boolean touchUi;
    public boolean tapped;
    public float tapX, tapY;

    public Controls(Viewport viewport, boolean touchUi) {
        this.viewport = viewport;
        this.touchUi = touchUi;
    }

    public void update() {
        System.arraycopy(held, 0, prev, 0, COUNT);
        for (int i = 0; i < COUNT; i++) held[i] = false;
        Input in = Gdx.input;

        held[UP] = in.isKeyPressed(Keys.W) || in.isKeyPressed(Keys.UP);
        held[DOWN] = in.isKeyPressed(Keys.S) || in.isKeyPressed(Keys.DOWN);
        held[LEFT] = in.isKeyPressed(Keys.A) || in.isKeyPressed(Keys.LEFT);
        held[RIGHT] = in.isKeyPressed(Keys.D) || in.isKeyPressed(Keys.RIGHT);
        held[CONFIRM] = in.isKeyPressed(Keys.ENTER) || in.isKeyPressed(Keys.Z) || in.isKeyPressed(Keys.SPACE);
        held[CANCEL] = in.isKeyPressed(Keys.ESCAPE) || in.isKeyPressed(Keys.X) || in.isKeyPressed(Keys.BACKSPACE);
        held[MENU] = in.isKeyPressed(Keys.TAB) || in.isKeyPressed(Keys.M);

        if (touchUi) {
            for (int i = 0; i < 5; i++) {
                if (!in.isTouched(i)) continue;
                tmp.set(in.getX(i), in.getY(i));
                viewport.unproject(tmp);
                float x = tmp.x, y = Const.H - tmp.y;
                float dx = x - DPAD_X, dy = y - DPAD_Y;
                float d2 = dx * dx + dy * dy;
                if (d2 <= DPAD_R * DPAD_R * 1.7f && d2 > 64) {
                    if (Math.abs(dx) > Math.abs(dy)) { if (dx < 0) held[LEFT] = true; else held[RIGHT] = true; }
                    else { if (dy < 0) held[UP] = true; else held[DOWN] = true; }
                }
                if (inCircle(x, y, A_X, A_Y, A_R + 6)) held[CONFIRM] = true;
                if (inCircle(x, y, B_X, B_Y, B_R + 6)) held[CANCEL] = true;
                if (inCircle(x, y, M_X, M_Y, M_R + 6)) held[MENU] = true;
            }
        }

        tapped = in.justTouched();
        if (tapped) {
            tmp.set(in.getX(), in.getY());
            viewport.unproject(tmp);
            tapX = tmp.x;
            tapY = Const.H - tmp.y;
        }
    }

    private static boolean inCircle(float x, float y, float cx, float cy, float r) {
        float dx = x - cx, dy = y - cy;
        return dx * dx + dy * dy <= r * r;
    }

    public boolean down(int k) { return held[k]; }
    public boolean pressed(int k) { return held[k] && !prev[k]; }
    public boolean confirm() { return pressed(CONFIRM); }
    public boolean cancel() { return pressed(CANCEL); }

    private boolean onControl(float x, float y) {
        if (!touchUi) return false;
        return inCircle(x, y, DPAD_X, DPAD_Y, DPAD_R + 6) || inCircle(x, y, A_X, A_Y, A_R + 8)
            || inCircle(x, y, B_X, B_Y, B_R + 8) || inCircle(x, y, M_X, M_Y, M_R + 8);
    }

    /** A tap/click anywhere that is not on an on-screen button. */
    public boolean tapAnywhere() { return tapped && !onControl(tapX, tapY); }

    /** A tap/click inside the rectangle (y down). */
    public boolean tapIn(float x, float y, float w, float h) {
        return tapAnywhere() && tapX >= x && tapX < x + w && tapY >= y && tapY < y + h;
    }

    /** Index of the row tapped in a vertical list, or -1. */
    public int tapRow(float x, float y, float w, float rowH, int n) {
        if (!tapIn(x, y, w, rowH * n)) return -1;
        return Math.min(n - 1, (int) ((tapY - y) / rowH));
    }
}
