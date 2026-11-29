package com.lanternbeyond;

import java.util.ArrayList;

/**
 * A scripted conversation built with a fluent API:
 * <pre>d().say("Theo", "Hi").choice("Nessa", "Well?", opt("Yes", effect, reply), opt("No", null, null)).run(action)</pre>
 * A "run" entry executes code when reached. A battle or ending started from a run entry pauses
 * the rest of the dialogue until it is over.
 */
public class Dialogue {
    public static class Option {
        public final String label;
        public final Runnable effect;
        public final Dialogue reply;
        Option(String label, Runnable effect, Dialogue reply) { this.label = label; this.effect = effect; this.reply = reply; }
    }

    public static class Entry {
        public String speaker, text;
        public Option[] options;
        public Runnable fx;
    }

    public final ArrayList<Entry> entries = new ArrayList<Entry>();

    public static Dialogue d() { return new Dialogue(); }

    public static Option opt(String label, Runnable effect, Dialogue reply) { return new Option(label, effect, reply); }

    public Dialogue say(String speaker, String text) {
        Entry e = new Entry(); e.speaker = speaker; e.text = text; entries.add(e); return this;
    }

    public Dialogue narrate(String text) { return say(null, text); }

    public Dialogue run(Runnable r) {
        Entry e = new Entry(); e.fx = r; entries.add(e); return this;
    }

    public Dialogue choice(String speaker, String prompt, Option... options) {
        Entry e = new Entry(); e.speaker = speaker; e.text = prompt; e.options = options; entries.add(e); return this;
    }
}
