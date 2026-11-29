package com.lanternbeyond;

import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/** The playable game: exploration, dialogue, battle, menu and ending, driven by a small mode switch. */
public class GameScreen implements Screen {
    private enum Mode { EXPLORE, DIALOGUE, BATTLE, MENU, ENDING }
    private enum Fade { NONE, OUT, IN }

    public final LanternGame game;
    private final GameState s;
    private final World world;
    private final DialogueSystem dlg;
    private final Battle battle;
    private final MenuOverlay menu;
    private final Story story;
    private final OrthographicCamera worldCam = new OrthographicCamera(Const.W, Const.H);

    private Mode mode = Mode.EXPLORE;
    private Fade fade = Fade.IN;
    private float fadeA = 1f;
    private Runnable fadePending;
    private boolean introPending;
    private String banner = "";
    private float bannerT, endT;

    public GameScreen(LanternGame game, GameState state, boolean fresh) {
        this.game = game;
        this.s = state;
        world = new World(s, game.assets);
        dlg = new DialogueSystem(new DialogueSystem.Gate() {
            public boolean open() { return mode == Mode.DIALOGUE || mode == Mode.EXPLORE; }
        });
        battle = new Battle(s, game.assets);
        menu = new MenuOverlay(this, s);
        story = new Story(this, s, world);
        if (fresh) {
            world.setMap("forest");
            world.placePlayer(6, 17, 0);
            introPending = true;
        } else {
            world.setMap(s.map);
        }
        showBanner(world.cur.name);
    }

    // ------------------------------------------------------------------ API used by Story / menu
    public void startDialogue(Dialogue d) {
        dlg.start(d);
        if (mode == Mode.EXPLORE) mode = Mode.DIALOGUE;
    }

    public void startBattle(String[] kinds, String text, final Runnable onWin) {
        mode = Mode.BATTLE;
        battle.start(kinds, text, new Runnable() {
            public void run() {
                mode = Mode.EXPLORE;
                if (onWin != null) onWin.run();
                if (mode == Mode.EXPLORE && dlg.active()) mode = Mode.DIALOGUE;
            }
        });
    }

    public void showBanner(String text) { banner = text; bannerT = 2.5f; }

    public void showEnding() { mode = Mode.ENDING; endT = 0f; }

    public boolean saveNow() { return SaveManager.save(s); }

    public void autosave() { SaveManager.save(s); }

    public void closeMenu() { mode = Mode.EXPLORE; }

    private void transition(Runnable r) {
        if (fade != Fade.NONE) return;
        fade = Fade.OUT;
        fadePending = r;
    }

    // ------------------------------------------------------------------ loop
    @Override
    public void render(float dt) {
        dt = Math.min(dt, 0.05f);
        update(dt);
        draw(dt);
    }

    private void update(float dt) {
        if (fade == Fade.OUT) {
            fadeA += dt * 4f;
            if (fadeA >= 1f) {
                fadeA = 1f;
                if (fadePending != null) { Runnable r = fadePending; fadePending = null; r.run(); }
                fade = Fade.IN;
            }
        } else if (fade == Fade.IN) {
            fadeA -= dt * 4f;
            if (fadeA <= 0f) { fadeA = 0f; fade = Fade.NONE; }
        }
        if (bannerT > 0) bannerT -= dt;

        game.music.play(mode == Mode.BATTLE ? "battle" : mode == Mode.ENDING ? "title"
            : world.cur.id.equals("forest") ? "forest" : "village");
        Controls c = game.controls;
        switch (mode) {
            case EXPLORE: updateExplore(dt, c); break;
            case DIALOGUE:
                dlg.update(dt, c);
                if (mode == Mode.DIALOGUE && !dlg.active()) mode = Mode.EXPLORE;
                break;
            case BATTLE: battle.update(dt, c); break;
            case MENU: menu.update(dt, c); break;
            case ENDING:
                endT += dt;
                if (endT > 3f && (c.confirm() || c.tapAnywhere())) game.returnToTitle();
                break;
        }
    }

    private void updateExplore(float dt, Controls c) {
        if (fade != Fade.NONE) { world.move(dt, 0, 0); return; }
        if (introPending) {
            introPending = false;
            startDialogue(story.intro());
            return;
        }
        if (c.pressed(Controls.MENU)) { menu.open(); mode = Mode.MENU; return; }
        int dx = (c.down(Controls.RIGHT) ? 1 : 0) - (c.down(Controls.LEFT) ? 1 : 0);
        int dy = (c.down(Controls.DOWN) ? 1 : 0) - (c.down(Controls.UP) ? 1 : 0);
        if (dx != 0 && dy != 0) dy = 0;
        world.move(dt, dx, dy);

        if (c.confirm() || c.tapAnywhere()) {
            Entity e = world.findInteractable();
            if (e != null) {
                Dialogue d = e.talk.talk();
                if (d != null) { startDialogue(d); return; }
            }
        }
        final World.Exit ex = world.checkExit();
        if (ex != null) {
            transition(new Runnable() {
                public void run() {
                    world.setMap(ex.toMap);
                    world.placePlayer(ex.toX, ex.toY, ex.facing);
                    showBanner(world.cur.name);
                    autosave();
                }
            });
            return;
        }
        World.Trigger t = world.checkTrigger();
        if (t != null) t.action.run();
    }

    private void draw(float dt) {
        SpriteBatch b = game.batch;
        Ui ui = game.ui;
        if (mode == Mode.ENDING) { drawEnding(ui, b); return; }

        b.begin();
        if (mode != Mode.BATTLE) {
            world.render(b, worldCam, dt);
            b.setProjectionMatrix(game.uiCam.combined);
            drawHud(ui);
        } else {
            b.setProjectionMatrix(game.uiCam.combined);
            battle.render(ui);
        }
        if (mode == Mode.DIALOGUE) dlg.render(ui);
        if (mode == Mode.MENU) menu.render(ui);
        ui.touchControls(game.controls, mode == Mode.EXPLORE);
        if (fadeA > 0f) ui.rect(0, 0, Const.W, Const.H, Ui.BLACK, fadeA);
        b.setColor(1f, 1f, 1f, 1f);
        b.end();
    }

    private void drawHud(Ui ui) {
        if (mode == Mode.EXPLORE && s.quest != QuestState.COMPLETED) {
            String obj = QuestLog.objective(s);
            float h = ui.wrapHeight(obj, 150);
            ui.panel(4, 4, 164, h + 20);
            ui.text("OBJECTIVE", 10, 8, Ui.GOLD);
            ui.wrap(obj, 10, 20, 150, Ui.TEXT);
        }
        if (bannerT > 0 && mode != Mode.MENU) {
            float w = ui.width(banner) + 24;
            ui.panel(Const.W / 2f - w / 2f + 20, 28, w, 18);
            ui.center(banner, Const.W / 2f + 20, 32, Ui.WHITE);
        }
    }

    private void drawEnding(Ui ui, SpriteBatch b) {
        b.begin();
        ui.rect(0, 0, Const.W, Const.H, new Color(0.02f, 0.03f, 0.08f, 1f));
        float a = Math.min(1f, endT / 1.5f);
        float pulse = 0.55f + 0.1f * (float) Math.sin(endT * 3f);
        ui.tex(game.assets.glow, Const.W / 2f - 90, 40, 180, 180, 1f, 0.8f, 0.45f, pulse * a);
        ui.tex(game.assets.lantern, Const.W / 2f - 24, 62, 48, 60, 1f, 1f, 1f, a);
        if (endT > 1f) ui.bigCenter("DEMO COMPLETE", Const.W / 2f, 140, Ui.GOLD);
        if (endT > 2f) ui.center("A new adventure awaits.", Const.W / 2f, 172, Ui.TEXT);
        if (endT > 3f && ((int) (endT * 2)) % 2 == 0) ui.center("Press Confirm / tap to return to the title screen", Const.W / 2f, 236, Ui.DIM);
        b.setColor(1f, 1f, 1f, 1f);
        b.end();
    }

    // ------------------------------------------------------------------ Screen boilerplate
    @Override public void show() {}
    @Override public void resize(int w, int h) {}
    @Override public void pause() { if (mode == Mode.EXPLORE && fade == Fade.NONE) autosave(); }
    @Override public void resume() {}
    @Override public void hide() {}
    @Override public void dispose() {}
}
