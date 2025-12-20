package ru.nsu.fitkulin;

public enum Gender {
    MALE, FEMALE, UNKNOWN;

    public static Gender from(String raw) {
        if (raw == null) return UNKNOWN;
        String s = raw.trim().toLowerCase();
        if (s.isEmpty()) return UNKNOWN;

        if (s.equals("m") || s.equals("male") || s.equals("man") || s.equals("1")) return MALE;
        if (s.equals("f") || s.equals("female") || s.equals("woman") || s.equals("2")) return FEMALE;

        return UNKNOWN;
    }
}
