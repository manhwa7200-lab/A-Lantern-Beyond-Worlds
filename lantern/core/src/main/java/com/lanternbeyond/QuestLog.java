package com.lanternbeyond;

/** Text for the one demo quest. Objective is derived from game flags so it can never drift out of sync. */
public final class QuestLog {
    public static final String TITLE = "The Missing Supply Shipment";
    public static final String SUMMARY = "A shipment of magical ingredients vanished near the forest ruins. "
        + "Recover it and bring it back to Lyra at the Adventurers' Guild. Reward: 100 gold and 2 Herbs.";

    public static String objective(GameState s) {
        if (s.quest == QuestState.COMPLETED) return "Quest complete. Well done!";
        if (!s.has("village")) return "Find the settlement of Lantern Hollow (follow the path east).";
        switch (s.quest) {
            case NOT_ACCEPTED:
                return "Find work at the Adventurers' Guild (big building north of the plaza).";
            case ACCEPTED:
                return "Go back into the forest and find the old ruins (north branch of the path).";
            default:
                if (!s.has("barrierDown")) return "Help Nessa deal with the monsters.";
                if (!s.has("gotShipment")) return "Recover the shipment from the ruins.";
                return "Return the shipment to Lyra at the guild.";
        }
    }

    private QuestLog() {}
}
