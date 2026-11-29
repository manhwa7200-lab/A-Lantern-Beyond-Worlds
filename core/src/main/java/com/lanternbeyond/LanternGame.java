package com.lanternbeyond;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.viewport.FitViewport;

/** Entry point shared by the desktop and Android launchers. */
public class LanternGame extends Game {
    public SpriteBatch batch;
    public Assets assets;
    public Ui ui;
    public Controls controls;
    public Jukebox music;
    public OrthographicCamera uiCam;
    public FitViewport viewport;
    private final boolean touchUi;

    /** @param touchUi show and use the on-screen d-pad/buttons (true on Android). */
    public LanternGame(boolean touchUi) { this.touchUi = touchUi; }

    @Override
    public void create() {
        batch = new SpriteBatch();
        assets = new Assets();
        uiCam = new OrthographicCamera();
        viewport = new FitViewport(Const.W, Const.H, uiCam);
        controls = new Controls(viewport, touchUi);
        ui = new Ui(batch, assets);
        music = new Jukebox();
        setScreen(new TitleScreen(this));
    }

    @Override
    public void resize(int width, int height) {
        viewport.update(width, height, true);
        super.resize(width, height);
    }

    @Override
    public void render() {
        controls.update();
        Gdx.gl.glClearColor(0f, 0f, 0f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);
        viewport.apply();
        batch.setProjectionMatrix(uiCam.combined);
        super.render();
    }

    public void returnToTitle() {
        Screen old = getScreen();
        setScreen(new TitleScreen(this));
        if (old != null) old.dispose();
    }

    @Override
    public void dispose() {
        super.dispose();
        if (music != null) music.dispose();
        if (assets != null) assets.dispose();
        if (batch != null) batch.dispose();
    }
}
