package com.lanternbeyond;

import com.badlogic.gdx.graphics.Color;

import java.util.ArrayDeque;
import java.util.ArrayList;

/** Runs a Dialogue: typewriter text, choices, and "run" entries. */
public class DialogueSystem {
    /** Returns false when something (a battle, the ending) took over and dialogue must wait. */
    public interface Gate { boolean open(); }

    private final ArrayDeque<Dialogue.Entry> queue = new ArrayDeque<Dialogue.Entry>();
    private final Gate gate;
    private Dialogue.Entry cur;
    private float t;
    private int sel;

    public DialogueSystem(Gate gate) { this.gate = gate; }

    public boolean active() { return cur != null || !queue.isEmpty(); }

    /** Inserts a dialogue at the front of the queue (so it can be started from inside another one). */
    public void start(Dialogue d) {
        ArrayList<Dialogue.Entry> l = d.entries;
        for (int i = l.size() - 1; i >= 0; i--) queue.addFirst(l.get(i));
    }

    private void next() {
        cur = null;
        while (!queue.isEmpty()) {
            Dialogue.Entry e = queue.pollFirst();
            if (e.text == null) {
                if (e.fx != null) e.fx.run();
                if (!gate.open()) return;
                continue;
            }
            cur = e;
            t = 0;
            sel = 0;
            return;
        }
    }

    public void update(float dt, Controls c) {
        if (cur == null) next();
        if (cur == null) return;
        t += dt;
        int len = cur.text.length();
        boolean shown = (int) (t * 55f) >= len;
        if (cur.options != null && shown) {
            Dialogue.Option[] o = cur.options;
            if (c.pressed(Controls.UP)) sel = (sel + o.length - 1) % o.length;
            if (c.pressed(Controls.DOWN)) sel = (sel + 1) % o.length;
            int tap = c.tapRow(optX(), optY(o.length), optW(), 13, o.length);
            boolean ok = c.confirm();
            if (tap >= 0) { sel = tap; ok = true; }
            if (ok) {
                Dialogue.Option ch = o[sel];
                cur = null;
                if (ch.effect != null) ch.effect.run();
                if (ch.reply != null) start(ch.reply);
                if (gate.open()) next();
            }
            return;
        }
        if (c.confirm() || c.tapAnywhere()) {
            if (!shown) t = 9999f;
            else next();
        }
    }

    private float optX() { return Const.COL_X + 40; }
    private float optW() { return Const.COL_W - 40; }
    private float optY(int n) { return 186 - n * 13 - 8; }

    public void render(Ui ui) {
        if (cur == null) return;
        float bx = Const.COL_X, by = 188, bw = Const.COL_W, bh = 76;
        ui.panel(bx, by, bw, bh);
        Color nameColor = Ui.TEXT;
        if (cur.speaker != null) {
            if (cur.speaker.equals("Theo")) nameColor = Ui.TEAL;
            else if (cur.speaker.equals("Nessa")) nameColor = Ui.PINK;
            else nameColor = Ui.GOLD;
            float nw = ui.width(cur.speaker) + 14;
            ui.panel(bx + 8, by - 11, nw, 14);
            ui.text(cur.speaker, bx + 15, by - 10, nameColor);
        }
        int n = Math.min(cur.text.length(), (int) (t * 55f));
        ui.wrap(cur.text.substring(0, n), bx + 10, by + 8, bw - 20, cur.speaker == null ? Ui.DIM : Ui.TEXT);
        boolean shown = n >= cur.text.length();
        if (cur.options != null && shown) {
            Dialogue.Option[] o = cur.options;
            float ox = optX(), ow = optW(), oy = optY(o.length);
            ui.panel(ox, oy - 4, ow, o.length * 13 + 8);
            for (int i = 0; i < o.length; i++) {
                if (i == sel) ui.cursor(ox + 4, oy + i * 13 + 2);
                ui.text(o[i].label, ox + 12, oy + i * 13, i == sel ? Ui.WHITE : Ui.TEXT);
            }
        } else if (shown && ((int) (t * 3f)) % 2 == 0) {
            ui.rect(bx + bw - 16, by + bh - 12, 7, 1, Ui.GOLD);
            ui.rect(bx + bw - 15, by + bh - 11, 5, 1, Ui.GOLD);
            ui.rect(bx + bw - 14, by + bh - 10, 3, 1, Ui.GOLD);
            ui.rect(bx + bw - 13, by + bh - 9, 1, 1, Ui.GOLD);
        }
    }
}
