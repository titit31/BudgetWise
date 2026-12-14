package com.budgetwise.entity;

public enum Role {
    ROLE_STUDENT,
    ROLE_ADMIN;

    public String getSimpleName() {
        return this.name().replace("ROLE_", "");
    }
}
