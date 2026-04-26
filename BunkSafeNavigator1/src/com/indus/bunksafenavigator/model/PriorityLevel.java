package com.indus.bunksafenavigator.model;

public enum PriorityLevel {
    HIGH("High", 3),
    MEDIUM("Medium", 2),
    LOW("Low", 1);

    private final String displayName;
    private final int rank;

    PriorityLevel(String displayName, int rank) {
        this.displayName = displayName;
        this.rank = rank;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getRank() {
        return rank;
    }

    public static PriorityLevel fromString(String value) {
        for (PriorityLevel level : values()) {
            if (level.name().equalsIgnoreCase(value) || level.displayName.equalsIgnoreCase(value)) {
                return level;
            }
        }
        return MEDIUM;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
