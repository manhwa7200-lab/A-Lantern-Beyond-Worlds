package com.lanternbeyond;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Align;

/** Drawing helpers. All coordinates are virtual 480x270 with y DOWN; text y is the top of the line. */
public class Ui {
    public static final Color PANEL = new Color(0.06f, 0.08f, 0.17f, 0.95f);
    public static final Color GOLD = new Color(0.86f, 0.70f, 0.34f, 1f);
    public static final Color TEXT = new Color(0.96f, 0.94f, 0.86f, 1f);
    public static final Color DIM = new Color(0.55f, 0.57f, 0.65f, 1f);
    public static final Color BLACK = new Color(0f, 0f, 0f, 1f);
    public static final Color WHITE = new Color(1f, 1f, 1f, 1f);
    public static final Color RED = new Color(0.9f, 0.3f, 0.3f, 1f);
    public static final Color GREEN = new Color(0.35f, 0.85f, 0.45f, 1f);
    public static final Color BLUE = new Color(0.35f, 0.6f, 1f, 1f);
    public static final Color TEAL = new Color(0.4f, 0.9f, 0.8f, 1f);
    public static final Color PINK = new Color(0.55f, 0.95f, 1f, 1f);
    public static final Color BAR_BG = new Color(0.12f, 0.12f, 0.2f, 1f);
    public static final Color INNER = new Color(0.2f, 0.24f, 0.4f, 1f);

    public final SpriteBatch b;
    public final Assets a;
    private final GlyphLayout gl = new GlyphLayout();

    public Ui(SpriteBatch b, Assets a) { this.b = b; this.a = a; }

    public void rect(float x, float y, float w, float h, Color c) { rect(x, y, w, h, c, 1f); }

    public void rect(float x, float y, float w, float h, Color c, float alpha) {
        b.setColor(c.r, c.g, c.b, c.a * alpha);
        b.draw(a.white, x, Const.H - y - h, w, h);
    }

    public void panel(float x, float y, float w, float h) {
        rect(x - 1, y - 1, w + 2, h + 2, BLACK);
        rect(x, y, w, h, GOLD);
        rect(x + 1, y + 1, w - 2, h - 2, PANEL);
        rect(x + 2, y + 2, w - 4, 1, INNER);
    }

    public void text(String s, float x, float y, Color c) {
        a.font.setColor(c);
        a.font.draw(b, s, x, Const.H - y);
    }

    public void shadow(String s, float x, float y, Color c) {
        text(s, x + 1, y + 1, BLACK);
        text(s, x, y, c);
    }

    public float width(String s) {
        gl.setText(a.font, s);
        return gl.width;
    }

    public void center(String s, float cx, float y, Color c) { text(s, cx - width(s) / 2f, y, c); }

    public void right(String s, float rx, float y, Color c) { text(s, rx - width(s), y, c); }

    public void wrap(String s, float x, float y, float w, Color c) {
        a.font.setColor(c);
        a.font.draw(b, s, x, Const.H - y, w, Align.left, true);
    }

    public float wrapHeight(String s, float w) {
        gl.setText(a.font, s, Color.WHITE, w, Align.left, true);
        return gl.height;
    }

    public void bigCenter(String s, float cx, float y, Color c) {
        gl.setText(a.big, s);
        float x = cx - gl.width / 2f;
        a.big.setColor(BLACK);
        a.big.draw(b, s, x + 1.5f, Const.H - y - 1.5f);
        a.big.setColor(c);
        a.big.draw(b, s, x, Const.H - y);
    }

    public void img(TextureRegion r, float x, float y, float w, float h) {
        b.setColor(1f, 1f, 1f, 1f);
        b.draw(r, x, Const.H - y - h, w, h);
    }

    public void img(TextureRegion r, float x, float y, float w, float h, Color tint) {
        b.setColor(tint);
        b.draw(r, x, Const.H - y - h, w, h);
        b.setColor(1f, 1f, 1f, 1f);
    }

    public void tex(Texture t, float x, float y, float w, float h, float r, float g, float bl, float al) {
        b.setColor(r, g, bl, al);
        b.draw(t, x, Const.H - y - h, w, h);
        b.setColor(1f, 1f, 1f, 1f);
    }

    public void bar(float x, float y, float w, float h, float frac, Color fill) {
        rect(x, y, w, h, BAR_BG);
        rect(x, y, Math.max(0f, Math.min(1f, frac)) * w, h, fill);
    }

    /** Small right-pointing menu arrow. */
    public void cursor(float x, float y) {
        rect(x, y, 1, 7, GOLD); rect(x + 1, y + 1, 1, 5, GOLD); rect(x + 2, y + 2, 1, 3, GOLD); rect(x + 3, y + 3, 1, 1, GOLD);
    }

    /** Small down-pointing marker for targets. */
    public void marker(float cx, float y) {
        rect(cx - 3, y, 7, 1, GOLD); rect(cx - 2, y + 1, 5, 1, GOLD); rect(cx - 1, y + 2, 3, 1, GOLD); rect(cx, y + 3, 1, 1, GOLD);
    }

    private void circle(float cx, float cy, float r, float alpha) {
        b.setColor(0.1f, 0.12f, 0.2f, alpha);
        b.draw(a.disc, cx - r, Const.H - cy - r, r * 2, r * 2);
    }

    private void arrow(int dir, float cx, float cy, boolean on) {
        Color c = on ? WHITE : TEXT;
        float al = on ? 0.95f : 0.55f;
        for (int i = 0; i < 5; i++) {
            float w = 1 + i * 2;
            switch (dir) {
                case 0: rect(cx - w / 2f, cy - 5 + i, w, 1, c, al); break;       // up
                case 1: rect(cx - w / 2f, cy + 5 - i, w, 1, c, al); break;       // down
                case 2: rect(cx - 5 + i, cy - w / 2f, 1, w, c, al); break;      // left
                default: rect(cx + 5 - i, cy - w / 2f, 1, w, c, al); break;      // right
            }
        }
    }

    /** On-screen d-pad and buttons (only on touch devices). */
    public void touchControls(Controls c, boolean showMenu) {
        if (!c.touchUi) return;
        circle(Controls.DPAD_X, Controls.DPAD_Y, Controls.DPAD_R, 0.45f);
        arrow(0, Controls.DPAD_X, Controls.DPAD_Y - 26, c.down(Controls.UP));
        arrow(1, Controls.DPAD_X, Controls.DPAD_Y + 26, c.down(Controls.DOWN));
        arrow(2, Controls.DPAD_X - 26, Controls.DPAD_Y, c.down(Controls.LEFT));
        arrow(3, Controls.DPAD_X + 26, Controls.DPAD_Y, c.down(Controls.RIGHT));
        circle(Controls.A_X, Controls.A_Y, Controls.A_R, c.down(Controls.CONFIRM) ? 0.8f : 0.5f);
        circle(Controls.B_X, Controls.B_Y, Controls.B_R, c.down(Controls.CANCEL) ? 0.8f : 0.5f);
        center("A", Controls.A_X, Controls.A_Y - 5, TEXT);
        center("B", Controls.B_X, Controls.B_Y - 5, TEXT);
        if (showMenu) {
            circle(Controls.M_X, Controls.M_Y, Controls.M_R, c.down(Controls.MENU) ? 0.8f : 0.5f);
            for (int i = 0; i < 3; i++) rect(Controls.M_X - 6, Controls.M_Y - 5 + i * 4, 12, 2, TEXT, 0.8f);
        }
        b.setColor(1f, 1f, 1f, 1f);
    }
}
