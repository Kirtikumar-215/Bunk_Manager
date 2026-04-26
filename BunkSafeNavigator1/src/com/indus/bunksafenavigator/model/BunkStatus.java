package com.indus.bunksafenavigator.model;

public enum BunkStatus {
    SAFE("Safe"),
    WARNING("Warning"),
    DANGER("Danger");

    private final String label;

    BunkStatus(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
