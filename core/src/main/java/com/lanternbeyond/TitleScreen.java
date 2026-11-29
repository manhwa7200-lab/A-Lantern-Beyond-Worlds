package com.lanternbeyond;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** Title screen drawn entirely from code (no artwork required). */
public class TitleScreen implements Screen {
    private final LanternGame game;
    private final String[] items;
    private int sel;
    private float t;
    private String notice = "";

    public TitleScreen(LanternGame game) {
        this.game = game;
        items = SaveManager.exists() ? new String[] { "Continue", "New Game", "Quit" } : new String[] { "New Game", "Quit" };
    }

    private void activate(String item) {
        if (item.equals("Quit")) {
            Gdx.app.exit();
        } else if (item.equals("New Game")) {
            game.setScreen(new GameScreen(game, GameState.fresh(), true));
        } else {
            GameState st = SaveManager.load();
            if (st == null) { notice = "The save could not be loaded."; return; }
            game.setScreen(new GameScreen(game, st, false));
        }
    }

    @Override
    public void render(float dt) {
        t += dt;
        game.music.play("title");
        Controls c = game.controls;
        if (c.pressed(Controls.UP)) sel = (sel + items.length - 1) % items.length;
        if (c.pressed(Controls.DOWN)) sel = (sel + 1) % items.length;
        int tap = c.tapRow(170, 176, 140, 16, items.length);
        boolean ok = c.confirm();
        if (tap >= 0) { sel = tap; ok = true; }
        if (ok) { activate(items[sel]); return; }

        Ui ui = game.ui;
        SpriteBatch b = game.batch;
        b.begin();
        drawScene(ui);
        ui.bigCenter("A Lantern Beyond Worlds", Const.W / 2f, 36, Ui.GOLD);
        ui.center("Prologue: The Worst First Day", Const.W / 2f, 68, Ui.TEXT);
        for (int i = 0; i < items.length; i++) {
            float y = 176 + i * 16;
            if (i == sel) {
                ui.rect(170, y - 2, 140, 15, Ui.PANEL, 0.8f);
                ui.cursor(176, y + 2);
            }
            ui.center(items[i], Const.W / 2f, y, i == sel ? Ui.WHITE : Ui.DIM);
        }
        if (notice.length() > 0) ui.center(notice, Const.W / 2f, 232, Ui.RED);
        ui.center("Move: WASD / arrows   Confirm: Z / Enter   Cancel: X / Esc   Menu: Tab", Const.W / 2f, 254, Ui.DIM);
        b.setColor(1f, 1f, 1f, 1f);
        b.end();
    }

    private void drawScene(Ui ui) {
        for (int i = 0; i < 18; i++) {
            float k = i / 17f;
            ui.rect(0, i * 15, Const.W, 16, new Color(0.04f + 0.18f * k, 0.06f + 0.22f * k, 0.18f + 0.22f * k, 1f));
        }
        for (int i = 0; i < 40; i++) {
            float x = (i * 83) % Const.W, y = (i * 47) % 120;
            float a = 0.4f + 0.4f * (float) Math.sin(t * 2 + i);
            ui.rect(x, y, 1, 1, Ui.WHITE, a);
        }
        ui.rect(396, 24, 26, 26, new Color(0.95f, 0.95f, 0.82f, 1f));
        ui.rect(400, 20, 18, 34, new Color(0.95f, 0.95f, 0.82f, 1f));
        for (int i = 0; i < 10; i++) {
            float x = i * 52 - 20;
            float h = 60 + (i * 41) % 40;
            for (int k = 0; k < 6; k++) {
                float w = 56 - k * 8;
                ui.rect(x + (56 - w) / 2f, 200 - h + k * (h / 6f), w, h / 6f + 1, new Color(0.04f, 0.12f + 0.02f * k, 0.12f, 1f));
            }
        }
        ui.rect(0, 196, Const.W, 74, new Color(0.05f, 0.16f, 0.1f, 1f));
        // village lights in the distance
        for (int i = 0; i < 6; i++) ui.rect(40 + i * 14, 186 - (i % 2) * 3, 3, 3, new Color(1f, 0.85f, 0.4f, 1f), 0.7f + 0.3f * (float) Math.sin(t * 3 + i));
        // the lantern
        float flick = 0.55f + 0.08f * (float) Math.sin(t * 7f) + 0.04f * (float) Math.sin(t * 19f);
        ui.tex(game.assets.glow, Const.W / 2f - 80, 80, 160, 160, 1f, 0.8f, 0.45f, flick);
        ui.tex(game.assets.lantern, Const.W / 2f - 12, 98 + (float) Math.sin(t * 2f) * 2f, 24, 30, 1f, 1f, 1f, 1f);
        ui.rect(0, 0, Const.W, Const.H, Ui.BLACK, Math.max(0f, 0.35f - t * 0.3f));
    }

    @Override public void show() {}
    @Override public void resize(int w, int h) {}
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {}
}
