package com.lanternbeyond;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Random;

/**
 * Round-based combat. Each round every living party member acts, then every living enemy.
 * Actions are resolved into a queue of messages; each message applies its effect when it is shown,
 * so HP bars change in step with the text.
 */
public class Battle {
    private enum Phase { MENU, SKILL, ITEM, TARGET_ENEMY, TARGET_ALLY, BUSY, WON, LOST }
    private enum Pending { ATTACK, SKILL, ITEM }

    private static class Msg {
        final String text; final Runnable fx;
        Msg(String text, Runnable fx) { this.text = text; this.fx = fx; }
    }

    private static class Popup {
        float x, y, t; String s; Color c;
    }

    private static final String[] COMMANDS = { "Attack", "Defend", "Skill", "Item" };

    private final GameState s;
    private final Assets a;
    private final Random rng = new Random();
    private final ArrayList<Fighter> party = new ArrayList<Fighter>();
    private final ArrayList<Fighter> enemies = new ArrayList<Fighter>();
    private final ArrayList<Fighter> order = new ArrayList<Fighter>();
    private final ArrayDeque<Msg> msgs = new ArrayDeque<Msg>();
    private final ArrayList<Popup> popups = new ArrayList<Popup>();
    private final ArrayList<String> itemList = new ArrayList<String>();
    private final ArrayList<String> rewardLines = new ArrayList<String>();

    private boolean active;
    private Phase phase = Phase.BUSY;
    private Pending pending = Pending.ATTACK;
    private Phase backPhase = Phase.MENU;
    private Fighter cur;
    private Skill pendingSkill;
    private String pendingItem;
    private int orderIdx, cursor, sub, target;
    private Msg curMsg;
    private float msgT, time, noticeT;
    private String notice = "";
    private String[] encounter;
    private Runnable onWin;

    public Battle(GameState s, Assets a) { this.s = s; this.a = a; }

    public boolean active() { return active; }

    public void start(String[] kinds, String banner, Runnable onWin) {
        this.encounter = kinds;
        this.onWin = onWin;
        party.clear();
        party.addAll(s.party());
        enemies.clear();
        int slimes = 0, rabbits = 0;
        for (String k : kinds) if (k.equals("rabbit")) rabbits++; else slimes++;
        int si = 0, ri = 0;
        for (String k : kinds) {
            if (k.equals("lotion")) enemies.add(Fighter.enemy("lotion", ""));
            else if (k.equals("rabbit")) enemies.add(Fighter.enemy("rabbit", rabbits > 1 ? " " + (char) ('A' + ri++) : ""));
            else enemies.add(Fighter.enemy("slime", slimes > 1 ? " " + (char) ('A' + si++) : ""));
        }
        for (Fighter f : party) { f.defending = false; f.flash = 0; }
        order.clear();
        orderIdx = 0;
        msgs.clear();
        popups.clear();
        curMsg = null;
        time = 0;
        active = true;
        phase = Phase.BUSY;
        queue(banner, null);
    }

    // ------------------------------------------------------------------ flow
    private void queue(String text, Runnable fx) { msgs.addLast(new Msg(text, fx)); }

    private boolean allDead(ArrayList<Fighter> l) {
        for (Fighter f : l) if (f.alive()) return false;
        return true;
    }

    private void advance() {
        if (allDead(enemies)) { win(); return; }
        if (allDead(party)) { phase = Phase.LOST; return; }
        while (true) {
            if (orderIdx >= order.size()) {
                order.clear();
                orderIdx = 0;
                for (Fighter f : party) if (f.alive()) order.add(f);
                for (Fighter f : enemies) if (f.alive()) order.add(f);
            }
            Fighter f = order.get(orderIdx++);
            if (!f.alive()) continue;
            cur = f;
            f.defending = false;
            if (f.party) {
                phase = Phase.MENU;
                cursor = 0;
            } else {
                enemyAct(f);
                phase = Phase.BUSY;
            }
            return;
        }
    }

    private void win() {
        int exp = 0, gold = 0;
        rewardLines.clear();
        for (Fighter e : enemies) {
            exp += e.expReward;
            gold += e.goldReward;
            if (e.dropItem != null && rng.nextFloat() < e.dropChance) {
                s.inv.add(e.dropItem, 1);
                rewardLines.add("Found: " + Items.get(e.dropItem).name);
            }
        }
        s.gold += gold;
        rewardLines.add(0, "EXP +" + exp + "    Gold +" + gold);
        rewardLines.addAll(s.addExp(exp));
        for (Fighter f : party) if (!f.alive()) f.hp = 1;
        phase = Phase.WON;
    }

    private void lose() {
        // Restore everyone and retry the same encounter.
        for (Fighter f : s.party()) { f.hp = f.maxHp; f.mp = f.maxMp; }
        start(encounter, "The party gets back up for another try!", onWin);
    }

    // ------------------------------------------------------------------ actions
    private int roll(Fighter att, Fighter def, float mult, boolean magic) {
        float raw = (magic ? att.mag : att.atk) * mult;
        float guard = magic ? def.def * 0.2f : def.def * 0.5f;
        if (def.defending) guard *= 2f;
        float dmg = raw - guard + rng.nextInt(4) - 1;
        if (rng.nextFloat() < 0.1f) dmg *= 1.5f;
        if (def.defending) dmg *= 0.5f;
        return Math.max(1, Math.round(dmg));
    }

    private void damage(final Fighter d, final int dmg) {
        d.hp = Math.max(0, d.hp - dmg);
        d.flash = 0.35f;
        popup(d, String.valueOf(dmg), Ui.RED);
        if (d.hp == 0) msgs.addFirst(new Msg(d.name + (d.party ? " collapses!" : " is defeated!"), null));
    }

    private void popup(Fighter f, String text, Color c) {
        Popup p = new Popup();
        float[] pos = pos(f);
        p.x = pos[0] + pos[2] / 2f; p.y = pos[1]; p.s = text; p.c = c;
        popups.add(p);
    }

    private void doAttack(final Fighter att, final Fighter def) {
        final int dmg = roll(att, def, 1f, false);
        queue(att.name + " attacks " + def.name + "!  (" + dmg + ")", new Runnable() { public void run() { damage(def, dmg); } });
        phase = Phase.BUSY;
    }

    private void doDefend(final Fighter f) {
        queue(f.name + " braces behind the lantern! Defence up.", new Runnable() {
            public void run() { f.defending = true; if (f.healMp(3) > 0) popup(f, "+3 MP", Ui.BLUE); }
        });
        phase = Phase.BUSY;
    }

    private void doSkill(final Fighter att, final Skill sk, final Fighter tgt) {
        att.mp -= sk.cost;
        if (sk.all) {
            queue(att.name + " uses " + sk.name + "! It hits every enemy!", new Runnable() {
                public void run() {
                    for (Fighter e : enemies) if (e.alive()) damage(e, roll(att, e, sk.power, sk.magic));
                }
            });
        } else {
            final int dmg = roll(att, tgt, sk.power, sk.magic);
            queue(att.name + " casts " + sk.name + " on " + tgt.name + "!  (" + dmg + ")", new Runnable() { public void run() { damage(tgt, dmg); } });
        }
        phase = Phase.BUSY;
    }

    private void doItem(final Fighter user, final String id, final Fighter tgt) {
        final Items.Def def = Items.get(id);
        s.inv.remove(id, 1);
        queue(user.name + " uses " + def.name + " on " + tgt.name + ".", new Runnable() {
            public void run() {
                if (def.kind == Items.HEAL_HP) { int n = tgt.heal(def.amount); popup(tgt, "+" + n + " HP", Ui.GREEN); }
                else { int n = tgt.healMp(def.amount); popup(tgt, "+" + n + " MP", Ui.BLUE); }
            }
        });
        phase = Phase.BUSY;
    }

    private void enemyAct(final Fighter e) {
        ArrayList<Fighter> alive = new ArrayList<Fighter>();
        for (Fighter f : party) if (f.alive()) alive.add(f);
        if (alive.isEmpty()) return;
        final Fighter t = alive.get(rng.nextInt(alive.size()));
        if ((e.id.equals("slime") || e.id.equals("lotion")) && rng.nextFloat() < 0.25f) {
            queue(e.id.equals("lotion") ? e.name + " glistens smugly. Nothing happens." : e.name + " jiggles ominously. Nothing happens.", null);
            return;
        }
        boolean dash = e.id.equals("rabbit") && rng.nextFloat() < 0.25f;
        final int dmg = roll(e, t, dash ? 1.4f : 1f, false);
        String text = dash ? e.name + " lunges with a Thorn Dash at " + t.name + "!  (" + dmg + ")"
                           : e.name + " attacks " + t.name + "!  (" + dmg + ")";
        queue(text, new Runnable() { public void run() { damage(t, dmg); } });
    }

    private ArrayList<String> usableItems() {
        ArrayList<String> l = new ArrayList<String>();
        for (String id : s.inv.ids()) {
            Items.Def d = Items.get(id);
            if (d != null && d.kind != Items.KEY) l.add(id);
        }
        return l;
    }

    private int firstAlive(ArrayList<Fighter> l, int from, int dir) {
        int n = l.size();
        for (int i = 0; i < n; i++) {
            int k = ((from + dir * i) % n + n) % n;
            if (l.get(k).alive()) return k;
        }
        return 0;
    }

    private void setNotice(String t) { notice = t; noticeT = 1.4f; }

    // ------------------------------------------------------------------ layout
    /** x, y, w, h of a fighter on screen (y down). */
    private float[] pos(Fighter f) {
        int i = enemies.indexOf(f);
        if (i >= 0) return new float[] { 36 + i * 72, 62 + ((i & 1) == 1 ? 30 : 0), 64, 64 };
        i = party.indexOf(f);
        return new float[] { 330 + i * 44, 92 + i * 30, 32, 48 };
    }

    // ------------------------------------------------------------------ update
    public void update(float dt, Controls c) {
        if (!active) return;
        time += dt;
        if (noticeT > 0) noticeT -= dt;
        for (Fighter f : party) if (f.flash > 0) f.flash -= dt;
        for (Fighter f : enemies) if (f.flash > 0) f.flash -= dt;
        for (int i = popups.size() - 1; i >= 0; i--) {
            popups.get(i).t += dt;
            if (popups.get(i).t > 0.9f) popups.remove(i);
        }

        boolean confirm = c.confirm();
        boolean cancel = c.cancel();

        if (curMsg == null && !msgs.isEmpty()) {
            curMsg = msgs.pollFirst();
            msgT = 0f;
            if (curMsg.fx != null) curMsg.fx.run();
        }
        if (curMsg != null) {
            msgT += dt;
            if (msgT > 1.0f || (msgT > 0.25f && (confirm || c.tapAnywhere()))) curMsg = null;
            return;
        }

        switch (phase) {
            case BUSY: advance(); break;
            case MENU: updateMenu(c, confirm); break;
            case SKILL: updateSkill(c, confirm, cancel); break;
            case ITEM: updateItem(c, confirm, cancel); break;
            case TARGET_ENEMY: updateTargetEnemy(c, confirm, cancel); break;
            case TARGET_ALLY: updateTargetAlly(c, confirm, cancel); break;
            case WON:
                if (confirm || c.tapAnywhere()) { active = false; if (onWin != null) onWin.run(); }
                break;
            case LOST:
                if (confirm || c.tapAnywhere()) lose();
                break;
        }
    }

    private void updateMenu(Controls c, boolean confirm) {
        if (c.pressed(Controls.UP)) cursor = (cursor + 3) % 4;
        if (c.pressed(Controls.DOWN)) cursor = (cursor + 1) % 4;
        int tap = c.tapRow(Const.COL_X + 4, 198, 100, 15, 4);
        if (tap >= 0) { cursor = tap; confirm = true; }
        if (c.cancel()) setNotice("There is no escaping this one!");
        if (!confirm) return;
        switch (cursor) {
            case 0:
                pending = Pending.ATTACK; backPhase = Phase.MENU; phase = Phase.TARGET_ENEMY;
                target = firstAlive(enemies, 0, 1);
                break;
            case 1: doDefend(cur); break;
            case 2: phase = Phase.SKILL; sub = 0; break;
            default:
                itemList.clear();
                itemList.addAll(usableItems());
                if (itemList.isEmpty()) setNotice("No usable items.");
                else { phase = Phase.ITEM; sub = 0; }
        }
    }

    private void updateSkill(Controls c, boolean confirm, boolean cancel) {
        int n = cur.skills.length;
        if (cancel) { phase = Phase.MENU; return; }
        if (c.pressed(Controls.UP)) sub = (sub + n - 1) % n;
        if (c.pressed(Controls.DOWN)) sub = (sub + 1) % n;
        int tap = c.tapRow(Const.COL_X + 4, skillY(n) + 4, 200, 15, n);
        if (tap >= 0) { sub = tap; confirm = true; }
        if (!confirm) return;
        Skill sk = cur.skills[sub];
        if (cur.mp < sk.cost) { setNotice("Not enough MP!"); return; }
        if (sk.all) { doSkill(cur, sk, null); return; }
        pendingSkill = sk; pending = Pending.SKILL; backPhase = Phase.SKILL; phase = Phase.TARGET_ENEMY;
        target = firstAlive(enemies, 0, 1);
    }

    private void updateItem(Controls c, boolean confirm, boolean cancel) {
        int n = itemList.size();
        if (cancel) { phase = Phase.MENU; return; }
        if (c.pressed(Controls.UP)) sub = (sub + n - 1) % n;
        if (c.pressed(Controls.DOWN)) sub = (sub + 1) % n;
        int tap = c.tapRow(Const.COL_X + 4, skillY(n) + 4, 200, 15, n);
        if (tap >= 0) { sub = tap; confirm = true; }
        if (!confirm) return;
        pendingItem = itemList.get(sub);
        pending = Pending.ITEM; backPhase = Phase.ITEM; phase = Phase.TARGET_ALLY;
        target = party.indexOf(cur);
    }

    private void updateTargetEnemy(Controls c, boolean confirm, boolean cancel) {
        if (cancel) { phase = backPhase; return; }
        if (c.pressed(Controls.LEFT) || c.pressed(Controls.UP)) target = firstAlive(enemies, target - 1, -1);
        if (c.pressed(Controls.RIGHT) || c.pressed(Controls.DOWN)) target = firstAlive(enemies, target + 1, 1);
        if (c.tapped) {
            for (int i = 0; i < enemies.size(); i++) {
                float[] p = pos(enemies.get(i));
                if (enemies.get(i).alive() && c.tapIn(p[0], p[1], p[2], p[3])) { target = i; confirm = true; }
            }
        }
        if (!confirm) return;
        Fighter t = enemies.get(target);
        if (pending == Pending.ATTACK) doAttack(cur, t); else doSkill(cur, pendingSkill, t);
    }

    private void updateTargetAlly(Controls c, boolean confirm, boolean cancel) {
        if (cancel) { phase = backPhase; return; }
        if (c.pressed(Controls.UP) || c.pressed(Controls.LEFT)) target = (target + party.size() - 1) % party.size();
        if (c.pressed(Controls.DOWN) || c.pressed(Controls.RIGHT)) target = (target + 1) % party.size();
        int tap = c.tapRow(statusX(), 196, statusW(), 30, party.size());
        if (tap >= 0) { target = tap; confirm = true; }
        if (!confirm) return;
        Fighter t = party.get(target);
        if (!t.alive()) { setNotice("Can't use that on a fallen ally."); return; }
        doItem(cur, pendingItem, t);
    }

    private float skillY(int n) { return 194 - n * 15 - 10; }
    private float statusX() { return Const.COL_X + 112; }
    private float statusW() { return Const.COL_W - 112; }

    // ------------------------------------------------------------------ render
    public void render(Ui ui) {
        if (!active) return;
        drawBackground(ui);

        for (int i = 0; i < enemies.size(); i++) {
            Fighter e = enemies.get(i);
            if (!e.alive()) continue;
            float[] p = pos(e);
            float bob = (float) Math.sin(time * 3 + i) * 2f;
            boolean hit = e.flash > 0 && ((int) (e.flash * 30)) % 2 == 0;
            TextureRegion r = a.enemy(e.id);
            ui.rect(p[0] + 8, p[1] + 58, 48, 6, Ui.BLACK, 0.3f);
            ui.img(r, p[0], p[1] + bob, p[2], p[3], hit ? Ui.RED : Ui.WHITE);
            if (phase == Phase.TARGET_ENEMY && target == i) {
                ui.marker(p[0] + 32, p[1] - 8 + (time * 6 % 2 < 1 ? 0 : 2));
            }
        }
        for (int i = 0; i < party.size(); i++) {
            Fighter f = party.get(i);
            float[] p = pos(f);
            Assets.CharSheet sh = a.sheet(f.id);
            ui.rect(p[0] - 2, p[1] + 44, 36, 6, Ui.BLACK, 0.3f);
            boolean hit = f.flash > 0 && ((int) (f.flash * 30)) % 2 == 0;
            Color tint = !f.alive() ? Ui.DIM : (hit ? Ui.RED : Ui.WHITE);
            float lift = (f == cur && phase != Phase.BUSY && f.alive()) ? -4 : 0;
            ui.img(sh.f[1][0], p[0], p[1] + lift + (f.alive() ? 0 : 10), p[2], p[3], tint);
            if (phase == Phase.TARGET_ALLY && target == i) ui.marker(p[0] + 16, p[1] - 10);
        }
        for (Popup p : popups) {
            float yy = p.y - p.t * 24f;
            ui.text(p.s, p.x - ui.width(p.s) / 2f + 1, yy + 1, Ui.BLACK);
            ui.text(p.s, p.x - ui.width(p.s) / 2f, yy, p.c);
        }

        // banner
        String banner = null;
        if (curMsg != null) banner = curMsg.text;
        else if (noticeT > 0) banner = notice;
        else if (phase == Phase.TARGET_ENEMY) banner = "Target: " + enemies.get(target).name;
        else if (phase == Phase.TARGET_ALLY) banner = "Use on: " + party.get(target).name;
        else if (phase == Phase.MENU && cur != null) banner = "What will " + cur.name + " do?";
        if (banner != null) {
            float w = Math.min(Const.W - 130, ui.width(banner) + 24);
            ui.panel(Const.W / 2f - w / 2f, 10, w, 22);
            ui.center(banner, Const.W / 2f, 16, Ui.TEXT);
        }

        // bottom panels
        float px = Const.COL_X, py = 196, ph = 68;
        ui.panel(px, py, 108, ph);
        for (int i = 0; i < 4; i++) {
            boolean on = phase == Phase.MENU && cursor == i;
            if (on) ui.cursor(px + 6, py + 7 + i * 15 + 2);
            ui.text(COMMANDS[i], px + 15, py + 6 + i * 15, phase == Phase.MENU ? (on ? Ui.WHITE : Ui.TEXT) : Ui.DIM);
        }
        ui.panel(statusX(), py, statusW(), ph);
        for (int i = 0; i < party.size(); i++) {
            Fighter f = party.get(i);
            float ry = py + 6 + i * 30;
            boolean act = f == cur && (phase == Phase.MENU || phase == Phase.SKILL || phase == Phase.ITEM || phase == Phase.TARGET_ENEMY);
            ui.text(f.name, statusX() + 8, ry, act ? Ui.GOLD : (f.alive() ? Ui.TEXT : Ui.DIM));
            ui.right("HP " + f.hp + "/" + f.maxHp, statusX() + statusW() - 8, ry, Ui.TEXT);
            ui.bar(statusX() + 8, ry + 11, statusW() - 16, 4, f.hp / (float) f.maxHp, Ui.GREEN);
            ui.bar(statusX() + 8, ry + 17, statusW() - 16, 4, f.mp / (float) Math.max(1, f.maxMp), Ui.BLUE);
            ui.right("MP " + f.mp + "/" + f.maxMp, statusX() + statusW() - 8, ry + 17 - 1, Ui.DIM);
        }

        if (phase == Phase.SKILL) {
            int n = cur.skills.length;
            float sy = skillY(n);
            ui.panel(px, sy, 210, n * 15 + 10);
            for (int i = 0; i < n; i++) {
                Skill sk = cur.skills[i];
                boolean can = cur.mp >= sk.cost;
                if (i == sub) ui.cursor(px + 6, sy + 7 + i * 15 + 2);
                ui.text(sk.name + "  (" + sk.cost + " MP)", px + 15, sy + 6 + i * 15, can ? (i == sub ? Ui.WHITE : Ui.TEXT) : Ui.DIM);
            }
            ui.text(cur.skills[sub].desc, px + 4, sy - 12, Ui.DIM);
        } else if (phase == Phase.ITEM) {
            int n = itemList.size();
            float sy = skillY(n);
            ui.panel(px, sy, 210, n * 15 + 10);
            for (int i = 0; i < n; i++) {
                Items.Def d = Items.get(itemList.get(i));
                if (i == sub) ui.cursor(px + 6, sy + 7 + i * 15 + 2);
                ui.text(d.name + "  x" + s.inv.count(d.id), px + 15, sy + 6 + i * 15, i == sub ? Ui.WHITE : Ui.TEXT);
            }
            ui.text(Items.get(itemList.get(sub)).desc, px + 4, sy - 12, Ui.DIM);
        }

        if (phase == Phase.WON) {
            float h = 40 + rewardLines.size() * 13;
            ui.panel(Const.W / 2f - 120, 60, 240, h);
            ui.center("VICTORY!", Const.W / 2f, 68, Ui.GOLD);
            for (int i = 0; i < rewardLines.size(); i++)
                ui.center(rewardLines.get(i), Const.W / 2f, 88 + i * 13, Ui.TEXT);
            ui.center("Press Confirm", Const.W / 2f, 60 + h - 14, Ui.DIM);
        } else if (phase == Phase.LOST) {
            ui.panel(Const.W / 2f - 130, 70, 260, 70);
            ui.center("DEFEATED...", Const.W / 2f, 80, Ui.RED);
            ui.wrap("Everything goes dark. Then, rather embarrassingly, you wake up and decide to try again.", Const.W / 2f - 118, 98, 236, Ui.TEXT);
            ui.center("Press Confirm", Const.W / 2f, 124, Ui.DIM);
        }

        float intro = Math.max(0f, 1f - time * 3f);
        if (intro > 0) ui.rect(0, 0, Const.W, Const.H, Ui.BLACK, intro);
    }

    private void drawBackground(Ui ui) {
        for (int i = 0; i < 12; i++) {
            float k = i / 11f;
            ui.rect(0, i * 10, Const.W, 11, new Color(0.08f + 0.22f * k, 0.16f + 0.3f * k, 0.28f + 0.2f * k, 1f));
        }
        ui.rect(380, 18, 22, 22, new Color(0.95f, 0.95f, 0.8f, 1f));
        ui.rect(384, 14, 14, 30, new Color(0.95f, 0.95f, 0.8f, 1f));
        for (int i = 0; i < 9; i++) {
            float x = i * 58 - 12;
            float h = 50 + (i * 37) % 30;
            for (int k = 0; k < 5; k++) {
                float w = 44 - k * 8;
                ui.rect(x + (44 - w) / 2f, 118 - h + k * (h / 5f), w, h / 5f + 1, new Color(0.05f, 0.18f + 0.02f * k, 0.12f, 1f));
            }
        }
        ui.rect(0, 112, Const.W, 90, new Color(0.14f, 0.36f, 0.2f, 1f));
        for (int i = 0; i < 14; i++) ui.rect(i * 36 + (i % 2) * 10, 120 + (i * 7) % 60, 18, 2, new Color(0.2f, 0.46f, 0.26f, 1f));
        ui.rect(0, 112, Const.W, 2, new Color(0.3f, 0.6f, 0.32f, 1f));
    }
}
