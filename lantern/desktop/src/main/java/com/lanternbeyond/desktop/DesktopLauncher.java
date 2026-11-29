package com.lanternbeyond.desktop;

import com.badlogic.gdx.backends.lwjgl3.Lwjgl3Application;
import com.badlogic.gdx.backends.lwjgl3.Lwjgl3ApplicationConfiguration;
import com.lanternbeyond.LanternGame;

public class DesktopLauncher {
    public static void main(String[] args) {
        boolean touch = false;
        for (String a : args) if (a.equals("--touch")) touch = true; // show on-screen controls for testing
        Lwjgl3ApplicationConfiguration cfg = new Lwjgl3ApplicationConfiguration();
        cfg.setTitle("A Lantern Beyond Worlds");
        cfg.setWindowedMode(960, 540);
        cfg.setWindowSizeLimits(480, 270, -1, -1);
        cfg.useVsync(true);
        cfg.setForegroundFPS(60);
        new Lwjgl3Application(new LanternGame(touch), cfg);
    }
}
