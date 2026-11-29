package com.lanternbeyond;

import static com.lanternbeyond.Dialogue.d;
import static com.lanternbeyond.Dialogue.opt;

/**
 * Prologue: The Worst First Day. All scripted content (NPCs, dialogue, quest logic, exits) lives here,
 * separate from the engine classes, so later chapters can add their own Story-style classes.
 */
public class Story {
    private final GameScreen g;
    private final GameState st;
    private final World w;

    public Story(GameScreen g, GameState st, World w) {
        this.g = g; this.st = st; this.w = w;
        buildExits();
        buildTriggers();
        buildForest();
        buildVillage();
        buildGuild();
    }

    private boolean questAtLeast(QuestState q) { return st.quest.ordinal() >= q.ordinal(); }

    // ======================================================================= layout
    private void buildExits() {
        w.exits.add(new World.Exit("forest", 39, 17, 1, 2, "village", 1, 12, 2));
        w.exits.add(new World.Exit("village", 0, 12, 1, 2, "forest", 38, 17, 1));
        w.exits.add(new World.Exit("village", 17, 8, 2, 1, "guild", 7, 9, 3));
        w.exits.add(new World.Exit("guild", 7, 10, 2, 1, "village", 17, 9, 0));
    }

    private void buildTriggers() {
        w.triggers.add(new World.Trigger("village", 0, 10, 8, 5, s -> !s.has("village"), new Runnable() {
            public void run() { st.set("village"); g.startDialogue(villageArrival()); }
        }));
        w.triggers.add(new World.Trigger("guild", 4, 6, 8, 4, s -> !s.has("guildSeen"), new Runnable() {
            public void run() { st.set("guildSeen"); g.startDialogue(d().narrate("The guild hall smells of old wood, spilled ale and poor decisions.")); }
        }));
        w.triggers.add(new World.Trigger("forest", 24, 12, 8, 5,
            s -> questAtLeast(QuestState.ACCEPTED) && !s.has("metNessa"), new Runnable() {
            public void run() { g.startDialogue(nessaScene()); }
        }));
    }

    private void buildForest() {
        w.entities.add(new Entity("sign", "forest", 16, 16).onTalk(() -> d()
            .narrate("Wooden signpost: 'LANTERN HOLLOW - EAST. Please do not feed the slimes.'")
            .say("Theo", "In the novel this sign was a plot point. Hidden message, secret door, the works. Here it just points east.")));
        w.entities.add(new Entity("shrooms", "forest", 11, 17).onTalk(() -> d()
            .say("Theo", "Glowing blue mushrooms. Beautiful. According to chapter four, also probably deadly.")));
        w.entities.add(new Entity("barrier", "forest", 25, 11).size(7, 1).when(s -> !s.has("barrierDown")).onTalk(() -> {
            if (!questAtLeast(QuestState.ACCEPTED))
                return d().say("Theo", "A violet wall of magic, humming. Humming is never good news. I'll stay on this side, thanks.");
            return d().say("Theo", "The barrier is still flickering. Whatever is behind it is not happy about it.");
        }));
        w.entities.add(new Entity("slimeDeco1", "forest", 27, 8).art("slime").when(s -> !s.has("barrierDown")).onTalk(() -> d()
            .say("Theo", "Slimes, bouncing against the barrier like it owes them money.")));
        w.entities.add(new Entity("slimeDeco2", "forest", 31, 7).art("slime").when(s -> !s.has("barrierDown")));
        w.entities.add(new Entity("rabbitDeco", "forest", 30, 5).art("rabbit").when(s -> !s.has("barrierDown")).onTalk(() -> d()
            .say("Theo", "That rabbit has thorns. Real ones. I refuse to acknowledge it.")));
        w.entities.add(new Entity("nessa", "forest", 28, 13).npc("nessa", 3)
            .when(s -> questAtLeast(QuestState.ACCEPTED) && !s.nessaInParty)
            .onTalk(() -> nessaScene()));
        w.entities.add(new Entity("crate", "forest", 29, 4).onTalk(() -> crate()));
        // optional side scene in the starting clearing (only once Nessa is travelling with you)
        w.entities.add(new Entity("lotionSlime", "forest", 9, 19).art("lotion")
            .when(s -> s.nessaInParty && !s.has("lotionDone")).onTalk(() -> lotionScene()));
    }

    private void buildVillage() {
        w.entities.add(new Entity("guard", "village", 2, 11).npc("guard", 2).onTalk(() -> guard()));
        w.entities.add(new Entity("oldwoman", "village", 10, 10).npc("oldwoman", 0).onTalk(() -> d()
            .say("Maribel", "Oh, you look like you were dead and put back together by someone in a hurry, dear.")
            .say("Theo", "That is uncomfortably accurate.")
            .say("Maribel", "The inn's stew is lovely. It costs money, naturally. Everything does. It's a conspiracy.")));
        w.entities.add(new Entity("child", "village", 11, 17).npc("child", 1).onTalk(() -> d()
            .say("Pip", "Are you a real adventurer? You look like a man who lost his horse.")
            .choice("Pip", "Well? Are you?",
                opt("I'm a legendary hero.", null, d()
                    .say("Pip", "Legendary heroes don't walk like their back hurts.")
                    .say("Theo", "Children are the harshest critics.")),
                opt("I'm a bit lost, honestly.", null, d()
                    .say("Pip", "Honesty! Very rare in adventurers. The guild is the big building north of the plaza.")))));
        w.entities.add(new Entity("merchant", "village", 28, 16).npc("merchant", 0).onTalk(() -> d()
            .say("Odo", "Everything is sold out except regret and mild disappointment. Come back with gold!")
            .say("Theo", "Business is booming, I see.")));
        w.entities.add(new Entity("innkeeper", "village", 29, 9).npc("innkeeper", 2).onTalk(() -> innkeeper()));
        w.entities.add(new Entity("inndoor", "village", 30, 8).onTalk(() -> d()
            .narrate("The Sleeping Lantern Inn. A sign on the door reads: 'Ring the bell. Or knock. Or talk to Berta.'")));
        w.entities.add(new Entity("housedoor", "village", 5, 9).onTalk(() -> d()
            .narrate("The door is locked. A note reads: 'Gone to find my missing cat. Please do not feed the slimes.'")));
        w.entities.add(new Entity("innsign", "village", 32, 9).onTalk(() -> d()
            .narrate("'BEDS: 5 gold. BREAKFAST: 2 gold. COMPLAINTS: handled by the floor.'")));
    }

    private void buildGuild() {
        w.entities.add(new Entity("lyra", "guild", 6, 3).npc("lyra", 0).onTalk(() -> lyra()));
        w.entities.add(new Entity("board", "guild", 11, 2).size(3, 1).onTalk(() -> board()));
        w.entities.add(new Entity("adventurer", "guild", 3, 7).npc("adventurer", 2).onTalk(() -> d()
            .say("Grizzled adventurer", "I fought a dragon once. Turned out to be a goose. Still counts.")
            .say("Theo", "It really doesn't, but I admire the commitment.")));
    }

    // ======================================================================= scenes
    /** Optional comedy scene: slapstick only. A Lotion Slime ruins Nessa's composure and hair. */
    private Dialogue lotionScene() {
        return d()
            .narrate("A pearly, glossy slime is sunbathing on a mossy rock. It smells faintly of lavender.")
            .say("Nessa", "Oh! A Lotion Slime! Completely harmless, famously smooth, and the natural enemy of hairstyles, outfits and dignity.")
            .say("Theo", "Why do you know that?")
            .say("Nessa", "Field research. Don't ask. Stay back, I'll just take a quick sample...")
            .narrate("Nessa leans in. The Lotion Slime sneezes.")
            .narrate("SPLORT! Nessa is coated in glossy, lavender-scented goop. Her hat slides off and her spellbook sticks firmly to her hand.")
            .say("Nessa", "Do. Not. Say. Anything.")
            .choice("Theo", "Say something anyway?",
                opt("\"Your hair has never looked so shiny.\"", new Runnable() {
                    public void run() { st.rel.add("nessa", 1); }
                }, d().say("Nessa", "Is that a compliment or an insult? ...I'm writing it down either way.")),
                opt("\"I'll hold your hat.\"", new Runnable() {
                    public void run() { st.rel.add("nessa", 2); }
                }, d().say("Nessa", "...Thank you. That was actually kind. Keep it away from the slime.")),
                opt("Say nothing, but visibly try not to laugh.", null, d()
                    .say("Nessa", "I can SEE you shaking, Theo.")))
            .say("Nessa", "Right. I'm going to Spark this thing until it learns respect.")
            .run(new Runnable() {
                public void run() {
                    g.startBattle(new String[] { "lotion" }, "The Lotion Slime wobbles smugly!", new Runnable() {
                        public void run() { g.startDialogue(afterLotion()); }
                    });
                }
            });
    }

    private Dialogue afterLotion() {
        return d()
            .say("Nessa", "...My skin has never been this smooth. I hate that I like it.")
            .say("Theo", "Should I write 'lotion' in the field notes?")
            .say("Nessa", "You may write 'Nessa won'. Underline it twice.")
            .run(new Runnable() {
                public void run() { st.set("lotionDone"); g.autosave(); }
            });
    }

    /** Scene 1: The Awakening. */
    public Dialogue intro() {
        return d()
            .say("Theo", "...Ow. Everything hurts. Wasn't I just crossing the road, reading a book?")
            .narrate("Glowing blue mushrooms drift lazily past. Somewhere nearby, a tree is quietly judging you.")
            .say("Theo", "Glowing mushrooms. Ancient trees. A clearing with suspiciously good lighting.")
            .say("Theo", "This is the Whispering Glade. Chapter one of 'The Crown of Seven Kingdoms'. The hero wakes up right here!")
            .say("Theo", "Which means I am NOT the hero, because there is no dramatic music. Just me, a headache and a bird that sounds sarcastic.")
            .narrate("You check your belongings: a cheap teal cloak, a battered vest, a short sword, a small brass lantern, and a satchel containing two herbs and one tonic.")
            .say("Theo", "In the novel, a nameless background character wakes up in this clearing in chapter two. He gets eaten. Off-screen. In a footnote.")
            .say("Theo", "Fine. New plan. One: survive. Two: earn money. Three: avoid anything dangerous. How hard can it be?")
            .say("Theo", "Lantern Hollow should be east of here. The novel gave it exactly one paragraph, but it has a guild. Guilds have jobs. Safe, boring jobs.")
            .narrate("Tip: Move with WASD / arrow keys or the on-screen D-pad. Press Z / Enter or the A button to talk. Tab or the menu button opens the menu.");
    }

    /** Scene 2: arrival at Lantern Hollow. */
    private Dialogue villageArrival() {
        return d()
            .narrate("Lantern Hollow. Chimney smoke, crooked rooftops, and a surprising number of lamp posts.")
            .say("Theo", "It's real. The novel spent one paragraph on this place and it somehow has a pond.")
            .say("Theo", "Money first. The Adventurers' Guild should be the big building north of the plaza.");
    }

    private Dialogue guard() {
        if (st.quest == QuestState.COMPLETED)
            return d().say("Guard Aldric", "Heard you cleared the barrier mess. Folks are using 'Theo' and 'disaster' in the same sentence. Congratulations!");
        if (questAtLeast(QuestState.ACCEPTED))
            return d().say("Guard Aldric", "Off to the forest? Stay on the path. And away from anything glowing, humming, or on fire.");
        return d()
            .say("Guard Aldric", "Welcome to Lantern Hollow! Please keep all monsters outside. They never RSVP.")
            .say("Theo", "Noted.")
            .say("Guard Aldric", "The guild is the big building north of the plaza. You can't miss it. People miss it constantly, but you shouldn't.");
    }

    private Dialogue innkeeper() {
        if (st.quest == QuestState.COMPLETED) {
            return d()
                .say("Berta", "The famous shipment-savers! Rest for free tonight. Mostly because Nessa already owes me for the broken window.")
                .choice("Berta", "Want a rest?",
                    opt("Yes, please.", new Runnable() {
                        public void run() {
                            for (Fighter f : st.party()) { f.hp = f.maxHp; f.mp = f.maxMp; }
                            g.showBanner("HP and MP fully restored.");
                        }
                    }, d().narrate("You sleep like a log. A very nervous log. HP and MP restored.")),
                    opt("Maybe later.", null, null));
        }
        if (questAtLeast(QuestState.ACCEPTED))
            return d()
                .say("Berta", "Heard you took the shipment job. Come back with coin and I'll find you a bed.")
                .say("Theo", "That's the first encouraging thing anyone has said today.");
        return d()
            .say("Berta", "Beds are 5 gold a night. Breakfast is 2. Dignity is free, but we're out.")
            .say("Theo", "I have zero gold.")
            .say("Berta", "Then the floor is also 5 gold.")
            .say("Theo", "Even the floor is expensive in this world.");
    }

    private Dialogue lyra() {
        if (!st.has("registered")) return lyraIntro();
        if (st.quest == QuestState.COMPLETED)
            return d().say("Lyra", "Anything else? No? Wonderful. Please keep your party's explosions to a minimum.");
        if (st.inv.has("shipment")) return lyraTurnIn();
        if (st.quest == QuestState.NOT_ACCEPTED)
            return d().say("Lyra", "The quest board is on your left, Theo. Please accept something before the paperwork becomes sentient.");
        return d().say("Lyra", "The shipment is still missing. Forest, north-east, near the old ruins. Try to come back alive. The forms for the alternative are tedious.");
    }

    private Dialogue lyraIntro() {
        return d()
            .say("Lyra", "Welcome to the Lantern Hollow Adventurers' Guild. Name, class, and last known occupation?")
            .say("Theo", "Theo. Class... undecided. Last occupation: dead.")
            .say("Lyra", "Excellent. We'll file you under 'Freelance'. Registration is free. Everything else costs money.")
            .run(new Runnable() { public void run() { st.set("registered"); } })
            .choice("Lyra", "Do you have any questions?",
                opt("What's the pay like?", null, d()
                    .say("Lyra", "Terrible, but reliable. Like a loyal horse that bites.")),
                opt("Any quests that aren't dangerous?", null, d()
                    .say("Lyra", "There's one on the board marked 'Easy'. Everything marked 'Easy' is merely 'marginally dangerous'.")
                    .say("Theo", "That is not as reassuring as you think it is.")),
                opt("Could I have a nap?", null, d()
                    .say("Lyra", "Guild policy forbids napping on the counter. The quest board is to your left.")))
            .say("Lyra", "Pick a quest from the board when you're ready. Talk to me afterwards.");
    }

    private Dialogue board() {
        if (st.quest == QuestState.COMPLETED)
            return d().narrate("The board is full of new notices, but you've had enough excitement for one day.");
        if (st.quest != QuestState.NOT_ACCEPTED)
            return d().narrate("Your quest, 'The Missing Supply Shipment', is already underway.");
        return d()
            .narrate("Quest board. 'Rat Cellar Cleanup - D rank'. 'Dragon Sighting (probably a goose) - C rank'. And a freshly pinned notice:")
            .narrate("THE MISSING SUPPLY SHIPMENT. Rank E. A shipment of magical ingredients vanished near the forest ruins. Danger: minimal. Reward: 100 gold.")
            .say("Theo", "'Danger: minimal.' I have read that exact phrase right before a chapter-ending cliffhanger.")
            .choice("Theo", "Take the quest?",
                opt("Accept the quest", new Runnable() {
                    public void run() {
                        st.quest = QuestState.ACCEPTED;
                        g.showBanner("Quest accepted: " + QuestLog.TITLE);
                        g.autosave();
                    }
                }, d()
                    .say("Theo", "I need money. Sensible, boring, minimal-danger money. Forest, here I come. Again.")),
                opt("Not yet", null, d()
                    .say("Theo", "Let me think about it. For a while. Possibly until it expires.")));
    }

    /** Scene 4 + 5: Nessa, the barrier and the first two fights. */
    private Dialogue nessaScene() {
        return d()
            .run(new Runnable() {
                public void run() {
                    st.set("metNessa");
                    st.quest = QuestState.IN_PROGRESS;
                    for (Entity e : w.entities) if (e.id.equals("nessa")) e.facing = 0;
                }
            })
            .say("Nessa", "You there! Are you an adventurer? Please say you're an adventurer.")
            .say("Theo", "Technically. I registered an hour ago. I'm mostly a rumour at this point.")
            .say("Nessa", "Perfect! No, terrible, but perfect! I'm Nessa, apprentice mage. I need help stabilising the barrier!")
            .say("Theo", "How unstable is it?")
            .say("Nessa", "Theoretically?")
            .say("Theo", "That isn't a measurement!")
            .say("Nessa", "Theoretically it should hold for another hour. Practically, it started humming ten minutes ago and the slimes noticed.")
            .say("Theo", "I'm here for the guild's missing shipment. Please tell me it isn't behind the barrier.")
            .say("Nessa", "...It is behind the barrier. With the slimes. And possibly some rabbits. The barrier was an accident, by the way.")
            .say("Nessa", "I was testing a containment spell. It contained everything except my dignity.")
            .say("Theo", "Of course it did. Of course.")
            .narrate("A crack runs through the barrier. Two Forest Slimes ooze out through the gap!")
            .say("Nessa", "Behind you! Fight! I'll back you up with Spark! Probably!")
            .narrate("Tip: Attack hits one enemy. Defend reduces damage and restores a little MP. Skill uses MP. Item heals the party.")
            .run(new Runnable() {
                public void run() {
                    st.nessaInParty = true;
                    g.startBattle(new String[] { "slime", "slime" }, "Two Forest Slimes block the way!", new Runnable() {
                        public void run() { g.startDialogue(afterBattleOne()); }
                    });
                }
            });
    }

    private Dialogue afterBattleOne() {
        return d()
            .say("Theo", "Okay. That was disgusting. And weirdly satisfying.")
            .say("Nessa", "Nice work! You didn't even faint!")
            .choice("Nessa", "...You didn't run, though. Honestly, I expected you to run.",
                opt("I thought about it. For ten solid seconds.", new Runnable() {
                    public void run() { st.rel.add("nessa", 2); }
                }, d().say("Nessa", "Ha! Honest. I like honest. Ten seconds is practically heroic around here.")),
                opt("Running is for people with a plan. I only have a lantern.", new Runnable() {
                    public void run() { st.rel.add("nessa", 1); }
                }, d().say("Nessa", "A man and his lantern against the world. Fine, I respect that.")),
                opt("Don't flatter yourself. I got stuck.", null, d()
                    .say("Nessa", "Stuck. Sure. Let's call it 'tactical rooting'.")))
            .run(new Runnable() {
                public void run() { for (Fighter f : st.party()) f.heal(20); }
            })
            .narrate("Nessa mutters a quick healing chant. It only partially explodes. The party recovers some HP.")
            .narrate("The barrier crackles again. Two Thorn Rabbits and another slime hurl themselves through the gap!")
            .say("Theo", "Thorn Rabbits? Is that a real thing? The novel never mentioned thorn rabbits!")
            .say("Nessa", "Footnote on page 212. Keep fighting!")
            .run(new Runnable() {
                public void run() {
                    g.startBattle(new String[] { "rabbit", "slime", "rabbit" }, "Thorn Rabbits and a Slime attack!", new Runnable() {
                        public void run() { g.startDialogue(afterBattleTwo()); }
                    });
                }
            });
    }

    private Dialogue afterBattleTwo() {
        return d()
            .say("Theo", "Why do the rabbits have thorns? WHY? Who designed this ecosystem?")
            .say("Nessa", "Stand back. I can fix the barrier now. Spark... no, wrong spell. Right spell. Probably.")
            .narrate("Nessa releases a burst of light. The barrier shatters into glittering motes. Somewhere, a cooking pot catches fire.")
            .run(new Runnable() {
                public void run() {
                    st.set("barrierDown");
                    g.showBanner("The barrier is gone!");
                }
            })
            .say("Theo", "Your eyebrow is on fire.")
            .say("Nessa", "...It's a controlled fire.")
            .say("Theo", "It's your eyebrow.")
            .narrate("Nessa pats out the flames with great dignity.")
            .say("Nessa", "The shipment should be in the old ruins. I'm coming with you. I owe the guild a favour, and myself a new eyebrow.")
            .say("Theo", "Fine. But you stay on the far side of my lantern.")
            .run(new Runnable() { public void run() { g.autosave(); } });
    }

    private Dialogue crate() {
        if (!st.has("barrierDown"))
            return d().say("Theo", "A crate sitting in the ruins. Guarded by a violent purple wall. Hard pass.");
        if (st.has("gotShipment"))
            return d().narrate("The crate is empty now. A single Moonpetal leaf drifts out and sulks.");
        return d()
            .narrate("You open the crate. Moonpetal, Ember Salt and Whisper Moss, all neatly packed and not on fire.")
            .say("Theo", "Lighter than I expected for something that caused this much drama.")
            .run(new Runnable() {
                public void run() {
                    st.inv.add("shipment", 1);
                    st.set("gotShipment");
                    g.showBanner("Obtained: Supply Shipment");
                    g.autosave();
                }
            })
            .say("Nessa", "See? Intact. Mostly. Tell the guild I contributed. Loudly.")
            .say("Theo", "Back to Lantern Hollow. Quest done, no heroics, no explosions I'm responsible for.")
            .say("Nessa", "That's the spirit. Wrong, but the spirit.");
    }

    /** Scene 6: quest completion, Nessa joins, demo ending. */
    private Dialogue lyraTurnIn() {
        return d()
            .say("Lyra", "Moonpetal, Ember Salt, Whisper Moss. All present. Not on fire. Unusual for anything Nessa touched.")
            .say("Nessa", "I resent that. Accurately.")
            .say("Lyra", "Quest complete. Reward: 100 gold and two Herbs.")
            .run(new Runnable() {
                public void run() {
                    st.inv.remove("shipment", 1);
                    st.gold += 100;
                    st.inv.add("herb", 2);
                    st.quest = QuestState.COMPLETED;
                    g.showBanner("Quest complete: " + QuestLog.TITLE);
                }
            })
            .say("Theo", "Money. Real, spendable money. I could buy a bed. A sandwich. A tiny, safe life.")
            .say("Nessa", "Or you could keep me in your party. I'm told 'tiny and safe' is overrated.")
            .say("Lyra", "The guild won't let her work alone until she stops causing incidents. It's in the paperwork.")
            .choice("Nessa", "So? Do I get to join you?",
                opt("Welcome aboard. Keep the explosions away from my lantern.", new Runnable() {
                    public void run() { st.rel.add("nessa", 1); }
                }, d().say("Nessa", "Deal. No promises about the lantern, though.")),
                opt("I could use a mage who actually hits things.", new Runnable() {
                    public void run() { st.rel.add("nessa", 1); }
                }, d().say("Nessa", "Finally, someone with taste.")),
                opt("Do I have a choice?", null, d().say("Nessa", "No. But thank you for asking.")))
            .run(new Runnable() {
                public void run() { st.set("nessaJoined"); st.nessaInParty = true; }
            })
            .say("Lyra", "Party registered. I'll file the paperwork under 'Hazards'.")
            .run(new Runnable() { public void run() { if (st.rel.affinity("nessa") >= 2) g.startDialogue(warmLine()); } })
            .run(new Runnable() { public void run() { g.autosave(); } })
            .narrate("Nessa is now a permanent member of your party.")
            .say("Theo", "Perhaps this world wasn't going to follow the novel after all.")
            .run(new Runnable() { public void run() { g.showEnding(); } });
    }

    private Dialogue warmLine() {
        return d()
            .say("Nessa", "Also, Theo. Thank you for not running earlier. ...Don't make it weird.")
            .say("Theo", "I would never. (I'm absolutely going to make it weird.)");
    }
}
