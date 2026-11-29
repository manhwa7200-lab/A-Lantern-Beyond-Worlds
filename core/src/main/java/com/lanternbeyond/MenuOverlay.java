package com.lanternbeyond;

import java.util.ArrayList;

/** Pause menu: Status, Items, Quest, System (save / title). */
public class MenuOverlay {
    private static final String[] TABS = { "Status", "Items", "Quest", "System" };

    private final GameScreen g;
    private final GameState s;
    private int tab, cursor;
    private String msg = "";
    private float msgT;

    public MenuOverlay(GameScreen g, GameState s) { this.g = g; this.s = s; }

    public void open() { tab = 0; cursor = 0; msg = ""; msgT = 0; }

    private void say(String m) { msg = m; msgT = 2f; }

    public void update(float dt, Controls c) {
        if (msgT > 0) msgT -= dt;
        if (c.cancel() || c.pressed(Controls.MENU)) { g.closeMenu(); return; }
        int old = tab;
        if (c.pressed(Controls.LEFT)) tab = (tab + 3) % 4;
        if (c.pressed(Controls.RIGHT)) tab = (tab + 1) % 4;
        for (int i = 0; i < 4; i++) if (c.tapIn(Const.COL_X + i * 71, 10, 71, 18)) tab = i;
        if (tab != old) { cursor = 0; msg = ""; }

        if (tab == 1) {
            ArrayList<String> ids = s.inv.ids();
            if (ids.isEmpty()) return;
            cursor = Math.min(cursor, ids.size() - 1);
            if (c.pressed(Controls.UP)) cursor = (cursor + ids.size() - 1) % ids.size();
            if (c.pressed(Controls.DOWN)) cursor = (cursor + 1) % ids.size();
            boolean ok = c.confirm();
            int tap = c.tapRow(Const.COL_X + 10, 44, Const.COL_W - 20, 15, ids.size());
            if (tap >= 0) { cursor = tap; ok = true; }
            if (ok) useItem(ids.get(cursor));
        } else if (tab == 3) {
            if (c.pressed(Controls.UP)) cursor = (cursor + 2) % 3;
            if (c.pressed(Controls.DOWN)) cursor = (cursor + 1) % 3;
            boolean ok = c.confirm();
            int tap = c.tapRow(Const.COL_X + 10, 44, Const.COL_W - 20, 18, 3);
            if (tap >= 0) { cursor = tap; ok = true; }
            if (ok) {
                if (cursor == 0) say(g.saveNow() ? "Game saved." : "Saving failed.");
                else if (cursor == 1) g.game.returnToTitle();
                else { g.game.music.toggle(); say(g.game.music.isEnabled() ? "Music on." : "Music off."); }
            }
        }
    }

    private void useItem(String id) {
        Items.Def d = Items.get(id);
        if (d == null || d.kind == Items.KEY) { say("That can't be used right now."); return; }
        for (Fighter f : s.party()) {
            if (!f.alive()) continue;
            if (d.kind == Items.HEAL_HP && f.hp < f.maxHp) {
                int n = f.heal(d.amount);
                s.inv.remove(id, 1);
                say(f.name + " recovered " + n + " HP.");
                return;
            }
            if (d.kind == Items.HEAL_MP && f.mp < f.maxMp) {
                int n = f.healMp(d.amount);
                s.inv.remove(id, 1);
                say(f.name + " recovered " + n + " MP.");
                return;
            }
        }
        say("It would have no effect.");
    }

    public void render(Ui ui) {
        float x = Const.COL_X, w = Const.COL_W;
        ui.panel(x, 6, w, 258);
        for (int i = 0; i < 4; i++) {
            if (i == tab) ui.rect(x + 4 + i * 71, 26, 66, 2, Ui.GOLD);
            ui.center(TABS[i], x + 4 + i * 71 + 33, 13, i == tab ? Ui.WHITE : Ui.DIM);
        }
        if (tab == 0) drawStatus(ui, x);
        else if (tab == 1) drawItems(ui, x);
        else if (tab == 2) drawQuest(ui, x, w);
        else drawSystem(ui, x);
        if (msgT > 0) ui.center(msg, x + w / 2f, 244, Ui.GREEN);
    }

    private void drawStatus(Ui ui, float x) {
        ArrayList<Fighter> party = s.party();
        for (int i = 0; i < party.size(); i++) {
            Fighter f = party.get(i);
            float y0 = 36 + i * 66;
            Assets.CharSheet sh = ui.a.sheet(f.id);
            ui.img(sh.f[0][0], x + 12, y0 + 2, 32, 48);
            ui.text(f.name + "   Lv " + s.level, x + 56, y0, Ui.GOLD);
            ui.bar(x + 56, y0 + 14, 150, 5, f.hp / (float) f.maxHp, Ui.GREEN);
            ui.text("HP " + f.hp + "/" + f.maxHp, x + 212, y0 + 11, Ui.TEXT);
            ui.bar(x + 56, y0 + 25, 150, 5, f.mp / (float) Math.max(1, f.maxMp), Ui.BLUE);
            ui.text("MP " + f.mp + "/" + f.maxMp, x + 212, y0 + 22, Ui.TEXT);
            ui.text("ATK " + f.atk + "   DEF " + f.def + "   MAG " + f.mag, x + 56, y0 + 36, Ui.DIM);
            if (f.skills.length > 0) ui.text("Skill: " + f.skills[0].name, x + 56, y0 + 48, Ui.DIM);
        }
        float y = 36 + party.size() * 66 + 4;
        ui.text("Gold: " + s.gold, x + 12, y, Ui.TEXT);
        ui.text("EXP: " + s.exp + " / " + s.expToNext(), x + 110, y, Ui.TEXT);
        if (s.nessaInParty) {
            int aff = s.rel.affinity("nessa");
            ui.text("Bond with Nessa: " + Relationships.stage(aff) + " (" + aff + ")", x + 12, y + 14, Ui.PINK);
        }
    }

    private void drawItems(Ui ui, float x) {
        ArrayList<String> ids = s.inv.ids();
        ui.text("Inventory", x + 12, 34, Ui.GOLD);
        if (ids.isEmpty()) { ui.text("You are carrying nothing.", x + 14, 48, Ui.DIM); return; }
        for (int i = 0; i < ids.size(); i++) {
            Items.Def d = Items.get(ids.get(i));
            if (i == cursor) ui.cursor(x + 12, 44 + i * 15 + 2);
            ui.text(d.name + "  x" + s.inv.count(d.id), x + 22, 44 + i * 15, i == cursor ? Ui.WHITE : Ui.TEXT);
        }
        if (cursor < ids.size()) ui.text(Items.get(ids.get(cursor)).desc, x + 12, 200, Ui.DIM);
        ui.text("Confirm: use on the first party member who needs it.", x + 12, 214, Ui.DIM);
    }

    private void drawQuest(Ui ui, float x, float w) {
        ui.text("Quest log", x + 12, 34, Ui.GOLD);
        if (s.quest == QuestState.NOT_ACCEPTED) {
            ui.wrap("No active quests. " + QuestLog.objective(s), x + 12, 52, w - 24, Ui.TEXT);
            return;
        }
        ui.text(QuestLog.TITLE, x + 12, 52, Ui.WHITE);
        ui.text("Status: " + s.quest.label, x + 12, 66, s.quest == QuestState.COMPLETED ? Ui.GREEN : Ui.TEAL);
        ui.wrap(QuestLog.SUMMARY, x + 12, 86, w - 24, Ui.TEXT);
        ui.text("Objective:", x + 12, 140, Ui.GOLD);
        ui.wrap(QuestLog.objective(s), x + 12, 154, w - 24, Ui.TEXT);
    }

    private void drawSystem(Ui ui, float x) {
        String[] items = { "Save Game", "Return to Title", ui.a != null && g.game.music.isEnabled() ? "Music: On" : "Music: Off" };
        for (int i = 0; i < 3; i++) {
            if (i == cursor) ui.cursor(x + 12, 44 + i * 18 + 2);
            ui.text(items[i], x + 22, 44 + i * 18, i == cursor ? Ui.WHITE : Ui.TEXT);
        }
        ui.wrap("The game also saves automatically at key moments. Unsaved progress is lost when returning to the title.", x + 12, 110, Const.COL_W - 24, Ui.DIM);
    }
}
