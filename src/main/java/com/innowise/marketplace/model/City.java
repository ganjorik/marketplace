package com.innowise.marketplace.model;

public enum City {
    MINSK("Минск"),
    BREST("Брест"),
    VITEBSK("Витебск"),
    GOMEL("Гомель"),
    GRODNO("Гродно"),
    MOGILEV("Могилёв");

    private final String displayName;

    City(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}