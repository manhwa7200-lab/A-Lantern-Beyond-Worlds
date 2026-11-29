package com.lanternbeyond;

public enum QuestState {
    NOT_ACCEPTED("Not accepted"), ACCEPTED("Accepted"), IN_PROGRESS("In progress"), COMPLETED("Completed");

    public final String label;
    QuestState(String label) { this.label = label; }
}
