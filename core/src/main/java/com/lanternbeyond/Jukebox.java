package com.lanternbeyond;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Disposable;

import java.util.HashMap;

/**
 * Looping background music. Tracks are looked up as assets/music/<name>.ogg (then .mp3, .wav).
 * To use your own music just replace those files (same names). Missing files = silence, never a crash.
 */
public class Jukebox implements Disposable {
    private static final String[] EXT = { "ogg", "mp3", "wav" };

    private final HashMap<String, Music> tracks = new HashMap<String, Music>();
    private String current;
    private boolean enabled = true;
    private final float volume = 0.45f;

    public boolean isEnabled() { return enabled; }

    public void play(String name) {
        if (name == null || name.equals(current)) return;
        stopCurrent();
        current = name;
        if (enabled) start(name);
    }

    public void toggle() {
        enabled = !enabled;
        if (enabled) { if (current != null) start(current); }
        else stopCurrent();
    }

    private void stopCurrent() {
        if (current == null) return;
        Music m = tracks.get(current);
        if (m != null) m.stop();
    }

    private void start(String name) {
        Music m = load(name);
        if (m == null) return;
        m.setLooping(true);
        m.setVolume(volume);
        m.play();
    }

    private Music load(String name) {
        if (tracks.containsKey(name)) return tracks.get(name);
        Music m = null;
        for (String ext : EXT) {
            try {
                FileHandle f = Gdx.files.internal("music/" + name + "." + ext);
                if (f.exists()) { m = Gdx.audio.newMusic(f); break; }
            } catch (Exception e) {
                Gdx.app.error("Jukebox", "Could not load music " + name, e);
            }
        }
        tracks.put(name, m);
        return m;
    }

    @Override
    public void dispose() {
        for (Music m : tracks.values()) if (m != null) m.dispose();
        tracks.clear();
    }
}
