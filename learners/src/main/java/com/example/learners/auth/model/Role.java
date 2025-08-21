package com.example.learners.auth.model;

public enum Role {
    ADMIN("Admin"),
    LEARNER("Learner");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return this.displayName;
    }
}
