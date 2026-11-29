package com.lanternbeyond;

/** A combat skill. Damage = (atk or mag) * power, minus a share of the target's defence. */
public class Skill {
    public final String name, desc;
    public final int cost;
    public final float power;
    public final boolean magic, all;

    public Skill(String name, String desc, int cost, float power, boolean magic, boolean all) {
        this.name = name; this.desc = desc; this.cost = cost; this.power = power; this.magic = magic; this.all = all;
    }
}
