package com.tourism.enums;

public enum UserRole {
    TOURIST("游客"),
    GUIDE("导游"),
    ADMIN("管理员");

    private final String description;

    UserRole(String description) {
        this.description = description;
    }

    public String getDescription() {
        return description;
    }
}
