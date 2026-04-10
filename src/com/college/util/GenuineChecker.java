package com.college.util;

public class GenuineChecker {

    public static boolean isGenuine(String complaint) {

        if (complaint == null) return false;

        complaint = complaint.toLowerCase().trim();

        // ❌ Too short → fake
        if (complaint.length() < 10) {
            return false;
        }

        // ❌ Spam / fake keywords
        String[] fakeWords = {
            "timepass",
            "hello",
            "hi",
            "nothing",
            "test",
            "checking",
            "abc",
            "xyz"
        };

        for (String word : fakeWords) {
            if (complaint.contains(word)) {
                return false;
            }
        }

        // ❌ Only numbers or symbols
        if (complaint.matches("^[0-9@#$%^&*()_+=!]*$")) {
            return false;
        }

        // ✅ Otherwise genuine
        return true;
    }
}