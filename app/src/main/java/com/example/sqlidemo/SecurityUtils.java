package com.example.sqlidemo;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.regex.Pattern;

public class SecurityUtils {

    // Patterns commonly used in SQL injection attacks (used for DETECTION / LOGGING only)
    private static final Pattern SQLI = Pattern.compile(
            "(?i)(--|;|/\\*|'|\\bor\\b\\s+\\S+\\s*=|\\bunion\\b|\\bdrop\\b|\\bdelete\\b|\\bselect\\b)");

    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : d) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static boolean looksLikeInjection(String s) {
        return s != null && SQLI.matcher(s).find();
    }

    /** returns 0 (very weak) to 4 (strong) */
    public static int passwordStrength(String p) {
        if (p == null || p.isEmpty()) return 0;
        int score = 0;
        if (p.length() >= 8) score++;
        if (p.matches(".*[a-z].*") && p.matches(".*[A-Z].*")) score++;
        if (p.matches(".*\\d.*")) score++;
        if (p.matches(".*[^A-Za-z0-9].*")) score++;
        if (p.length() < 6) score = Math.min(score, 1);
        return score;
    }

    public static String strengthLabel(int s) {
        switch (s) {
            case 0:
            case 1: return "Weak";
            case 2: return "Fair";
            case 3: return "Good";
            default: return "Strong";
        }
    }
}
