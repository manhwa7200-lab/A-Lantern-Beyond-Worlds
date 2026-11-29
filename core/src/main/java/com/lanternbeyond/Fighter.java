package com.lanternbeyond;

/** Stats container for party members and enemies. */
public class Fighter {
    public String id, name;
    public boolean party;
    public int maxHp, hp, maxMp, mp, atk, def, mag;
    public int expReward, goldReward;
    public String dropItem;
    public float dropChance;
    public Skill[] skills = new Skill[0];
    // runtime-only battle state
    public boolean defending;
    public float flash;

    public boolean alive() { return hp > 0; }

    public int heal(int n) {
        int before = hp;
        hp = Math.min(maxHp, hp + n);
        return hp - before;
    }

    public int healMp(int n) {
        int before = mp;
        mp = Math.min(maxMp, mp + n);
        return mp - before;
    }

    public static Fighter hero() {
        Fighter f = new Fighter();
        f.id = "protagonist"; f.name = "Theo"; f.party = true;
        f.maxHp = f.hp = 45; f.maxMp = f.mp = 10;
        f.atk = 9; f.def = 4; f.mag = 3;
        f.skills = new Skill[] {
            new Skill("Lantern Flash", "Dazzle every enemy with lantern light.", 3, 0.8f, false, true)
        };
        return f;
    }

    public static Fighter nessa() {
        Fighter f = new Fighter();
        f.id = "nessa"; f.name = "Nessa"; f.party = true;
        f.maxHp = f.hp = 30; f.maxMp = f.mp = 24;
        f.atk = 3; f.def = 2; f.mag = 10;
        f.skills = new Skill[] {
            new Skill("Spark", "A crackling bolt at one enemy.", 4, 1.7f, true, false)
        };
        return f;
    }

    public static Fighter enemy(String kind, String suffix) {
        Fighter f = new Fighter();
        f.id = kind; f.party = false;
        if (kind.equals("rabbit")) {
            f.name = "Thorn Rabbit" + suffix;
            f.maxHp = f.hp = 15; f.atk = 11; f.def = 0; f.mag = 0;
            f.expReward = 8; f.goldReward = 12;
            f.dropItem = "tonic"; f.dropChance = 0.2f;
        } else if (kind.equals("lotion")) {
            f.name = "Lotion Slime";
            f.maxHp = f.hp = 16; f.atk = 6; f.def = 0; f.mag = 0;
            f.expReward = 7; f.goldReward = 10;
            f.dropItem = "lotion"; f.dropChance = 1f;
        } else {
            f.id = "slime";
            f.name = "Forest Slime" + suffix;
            f.maxHp = f.hp = 19; f.atk = 9; f.def = 1; f.mag = 0;
            f.expReward = 6; f.goldReward = 8;
            f.dropItem = "herb"; f.dropChance = 0.3f;
        }
        return f;
    }
}
