package com.aijunction.optimization.model;

public enum Direction {
    NORTH,
    EAST,
    SOUTH,
    WEST;

    public static Direction fromValue(String value) {
        if (value == null || value.isBlank()) {
            return NORTH;
        }
        return Direction.valueOf(value.trim().toUpperCase());
    }
}
