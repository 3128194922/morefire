package com.morefire;

public final class FireColor {
    public static final int DEFAULT = 0xFF6A00;

    private FireColor() {
    }

    public static int parse(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Color cannot be null");
        }
        String normalized = value.trim();
        if (normalized.startsWith("#")) {
            normalized = normalized.substring(1);
        } else if (normalized.startsWith("0x") || normalized.startsWith("0X")) {
            normalized = normalized.substring(2);
        }
        if (normalized.length() != 6) {
            throw new IllegalArgumentException("Fire color must contain exactly six hexadecimal digits");
        }
        try {
            return Integer.parseInt(normalized, 16);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid fire color: " + value, exception);
        }
    }
}
