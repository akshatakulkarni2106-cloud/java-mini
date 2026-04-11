package com.college.util;

import java.util.*;
import java.util.regex.*;

/**
 * ╔══════════════════════════════════════════════════════════╗
 * ║              GenuineChecker — Complaint Validator        ║
 * ║  Determines whether a complaint is real, meaningful,     ║
 * ║  and safe to process in the college grievance system.    ║
 * ╚══════════════════════════════════════════════════════════╝
 *
 * <p>Features:
 * <ul>
 *   <li>Length &amp; character validation</li>
 *   <li>Gibberish / keyboard-mash detection</li>
 *   <li>Spam / fake keyword filtering</li>
 *   <li>Profanity / offensive language flag</li>
 *   <li>Repetition &amp; duplicate-word detection</li>
 *   <li>SQL-injection / XSS pattern guard</li>
 *   <li>Sentiment scoring (Positive / Neutral / Negative)</li>
 *   <li>Detailed {@link ValidationResult} with reason breakdown</li>
 * </ul>
 *
 * @author  College Grievance Team
 * @version 2.0
 */
public final class GenuineChecker {

    // ─────────────────────────────────────────────────────────
    //  Constants
    // ─────────────────────────────────────────────────────────

    private static final int    MIN_LENGTH          = 10;
    private static final int    MAX_LENGTH          = 2_000;
    private static final double MIN_VOWEL_RATIO     = 0.20;
    private static final double MAX_REPEAT_RATIO    = 0.60;
    private static final int    MIN_UNIQUE_WORDS    = 3;

    /** Words that strongly indicate a fake / test submission. */
    private static final Set<String> FAKE_KEYWORDS = Set.of(
            "fake", "test", "testing", "asdf", "qwerty", "dummy",
            "sample", "lorem", "ipsum", "placeholder", "abc", "xyz"
    );

    /** Basic profanity list — extend as needed. */
    private static final Set<String> PROFANITY_KEYWORDS = Set.of(
            "idiot", "stupid", "moron", "dumb", "hate", "kill"
    );

    /** Patterns that could indicate injection attacks. */
    private static final List<Pattern> INJECTION_PATTERNS = List.of(
            Pattern.compile("(?i)(select|insert|update|delete|drop|truncate)\\s+\\w+"),
            Pattern.compile("(?i)<\\s*script[^>]*>"),
            Pattern.compile("(?i)(--|;|/\\*|\\*/)"),
            Pattern.compile("(?i)(exec|execute|xp_|sp_)\\s*\\(")
    );

    /** Positive-sentiment indicator words. */
    private static final Set<String> POSITIVE_WORDS = Set.of(
            "please", "kindly", "request", "appreciate", "thank",
            "urgent", "important", "resolve", "help", "issue", "concern"
    );

    /** Negative-sentiment indicator words. */
    private static final Set<String> NEGATIVE_WORDS = Set.of(
            "terrible", "worst", "horrible", "disgusting", "unacceptable",
            "ridiculous", "useless", "failure", "incompetent", "pathetic"
    );

    // ─────────────────────────────────────────────────────────
    //  Private constructor — utility class, no instantiation
    // ─────────────────────────────────────────────────────────

    private GenuineChecker() {
        throw new UnsupportedOperationException("Utility class");
    }

    // ─────────────────────────────────────────────────────────
    //  Public API
    // ─────────────────────────────────────────────────────────

    /**
     * Quick boolean check — {@code true} if the complaint passes all rules.
     *
     * @param complaint raw complaint text
     * @return {@code true} if genuine
     */
    public static boolean isGenuine(String complaint) {
        return validate(complaint).isValid();
    }

    /**
     * Full validation with detailed feedback.
     *
     * @param complaint raw complaint text
     * @return a {@link ValidationResult} containing pass/fail status and reasons
     */
    public static ValidationResult validate(String complaint) {

        ValidationResult result = new ValidationResult();

        /* ── 1. Null / blank guard ──────────────────────────── */
        if (complaint == null || complaint.isBlank()) {
            return result.fail("Complaint is null or empty.");
        }

        String raw      = complaint.trim();
        String clean    = raw.toLowerCase();
        String[] words  = clean.split("\\s+");

        /* ── 2. Length bounds ───────────────────────────────── */
        if (raw.length() < MIN_LENGTH) {
            result.fail("Too short (minimum " + MIN_LENGTH + " characters).");
        } else if (raw.length() > MAX_LENGTH) {
            result.fail("Too long (maximum " + MAX_LENGTH + " characters).");
        }

        /* ── 3. Must contain actual letters ─────────────────── */
        if (!clean.matches(".*[a-zA-Z].*")) {
            result.fail("Contains no alphabetic characters.");
        }

        /* ── 4. Gibberish / keyboard-mash detection ─────────── */
        String gibberishReason = detectGibberish(clean);
        if (gibberishReason != null) {
            result.fail(gibberishReason);
        }

        /* ── 5. Fake / test keyword filter ──────────────────── */
        for (String word : words) {
            String stripped = word.replaceAll("[^a-z]", "");
            if (FAKE_KEYWORDS.contains(stripped)) {
                result.fail("Contains fake/test keyword: \"" + stripped + "\".");
                break;
            }
        }

        /* ── 6. Profanity / offensive language ──────────────── */
        for (String word : words) {
            String stripped = word.replaceAll("[^a-z]", "");
            if (PROFANITY_KEYWORDS.contains(stripped)) {
                result.flag("Contains potentially offensive word: \"" + stripped + "\".");
                break;
            }
        }

        /* ── 7. Excessive word repetition ───────────────────── */
        String repeatReason = detectRepetition(words);
        if (repeatReason != null) {
            result.fail(repeatReason);
        }

        /* ── 8. Minimum unique word count ───────────────────── */
        long uniqueWords = Arrays.stream(words)
                .map(w -> w.replaceAll("[^a-z]", ""))
                .filter(w -> !w.isEmpty())
                .distinct()
                .count();

        if (uniqueWords < MIN_UNIQUE_WORDS) {
            result.fail("Too few unique words (" + uniqueWords + " found, need at least " + MIN_UNIQUE_WORDS + ").");
        }

        /* ── 9. Injection / XSS guard ───────────────────────── */
        for (Pattern p : INJECTION_PATTERNS) {
            if (p.matcher(raw).find()) {
                result.fail("Potentially malicious input detected.");
                break;
            }
        }

        /* ── 10. Sentiment scoring ───────────────────────────── */
        result.setSentiment(scoreSentiment(words));

        return result;
    }

    // ─────────────────────────────────────────────────────────
    //  Private helpers
    // ─────────────────────────────────────────────────────────

    /**
     * Returns a failure reason string if the text looks like gibberish,
     * or {@code null} if it looks fine.
     */
    private static String detectGibberish(String text) {
        int vowels  = 0;
        int letters = 0;

        for (char c : text.toCharArray()) {
            if (Character.isLetter(c)) {
                letters++;
                if ("aeiou".indexOf(c) >= 0) vowels++;
            }
        }

        if (letters == 0)  return "Text contains no letters.";
        if (vowels == 0)   return "No vowels found — likely gibberish.";

        double ratio = (double) vowels / letters;
        if (ratio < MIN_VOWEL_RATIO) {
            return String.format(
                "Vowel ratio too low (%.0f%%) — likely keyboard mash.", ratio * 100);
        }

        // Detect long unbroken consonant sequences (> 5 consonants in a row)
        if (text.matches(".*[^aeiou\\s\\d\\W]{6,}.*")) {
            return "Long consonant sequence detected — likely gibberish.";
        }

        return null; // all good
    }

    /**
     * Detects if a single word dominates the complaint (spam-repetition).
     */
    private static String detectRepetition(String[] words) {
        if (words.length == 0) return null;

        Map<String, Integer> freq = new HashMap<>();
        for (String w : words) {
            String stripped = w.replaceAll("[^a-z]", "");
            if (!stripped.isEmpty()) {
                freq.merge(stripped, 1, Integer::sum);
            }
        }

        for (Map.Entry<String, Integer> entry : freq.entrySet()) {
            double ratio = (double) entry.getValue() / words.length;
            if (ratio > MAX_REPEAT_RATIO && words.length > 4) {
                return String.format(
                    "Word \"%s\" is repeated excessively (%.0f%% of words).",
                    entry.getKey(), ratio * 100);
            }
        }
        return null;
    }

    /**
     * Simple sentiment scorer based on keyword matching.
     */
    private static Sentiment scoreSentiment(String[] words) {
        int score = 0;
        for (String w : words) {
            String stripped = w.replaceAll("[^a-z]", "");
            if (POSITIVE_WORDS.contains(stripped)) score++;
            if (NEGATIVE_WORDS.contains(stripped)) score--;
        }
        if (score > 0)  return Sentiment.POSITIVE;
        if (score < 0)  return Sentiment.NEGATIVE;
        return Sentiment.NEUTRAL;
    }

    // ─────────────────────────────────────────────────────────
    //  Inner types
    // ─────────────────────────────────────────────────────────

    /** Sentiment classification of the complaint. */
    public enum Sentiment {
        POSITIVE, NEUTRAL, NEGATIVE
    }

    /**
     * Holds the outcome of a full validation run.
     *
     * <ul>
     *   <li>{@link #isValid()} — {@code true} if no failures were recorded.</li>
     *   <li>{@link #getFailures()} — list of hard-failure reasons.</li>
     *   <li>{@link #getFlags()} — list of soft warnings (complaint still accepted).</li>
     *   <li>{@link #getSentiment()} — detected sentiment.</li>
     *   <li>{@link #getSummary()} — human-readable one-liner.</li>
     * </ul>
     */
    public static final class ValidationResult {

        private final List<String> failures = new ArrayList<>();
        private final List<String> flags    = new ArrayList<>();
        private Sentiment sentiment         = Sentiment.NEUTRAL;

        /** Records a hard failure (marks complaint as invalid). */
        ValidationResult fail(String reason) {
            failures.add(reason);
            return this;
        }

        /** Records a soft flag (complaint may still be accepted). */
        void flag(String reason) {
            flags.add(reason);
        }

        void setSentiment(Sentiment s) {
            this.sentiment = s;
        }

        /** @return {@code true} if no failures were recorded */
        public boolean isValid() {
            return failures.isEmpty();
        }

        /** @return unmodifiable list of failure reasons */
        public List<String> getFailures() {
            return Collections.unmodifiableList(failures);
        }

        /** @return unmodifiable list of soft warnings */
        public List<String> getFlags() {
            return Collections.unmodifiableList(flags);
        }

        /** @return detected sentiment */
        public Sentiment getSentiment() {
            return sentiment;
        }

        /**
         * Human-readable summary line.
         *
         * @return e.g. "✅ Genuine complaint. Sentiment: NEGATIVE | ⚠ 1 flag(s)."
         */
        public String getSummary() {
            StringBuilder sb = new StringBuilder();
            if (isValid()) {
                sb.append("✅ Genuine complaint.");
            } else {
                sb.append("❌ Invalid complaint — ")
                  .append(failures.size()).append(" failure(s).");
            }
            sb.append(" Sentiment: ").append(sentiment).append(".");
            if (!flags.isEmpty()) {
                sb.append(" | ⚠ ").append(flags.size()).append(" flag(s).");
            }
            return sb.toString();
        }

        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("┌─ Validation Result ─────────────────────────────\n");
            sb.append("│  Valid     : ").append(isValid()   ? "YES ✅" : "NO ❌").append("\n");
            sb.append("│  Sentiment : ").append(sentiment).append("\n");

            if (!failures.isEmpty()) {
                sb.append("│  Failures  :\n");
                failures.forEach(f -> sb.append("│    ✗ ").append(f).append("\n"));
            }
            if (!flags.isEmpty()) {
                sb.append("│  Warnings  :\n");
                flags.forEach(f -> sb.append("│    ⚠ ").append(f).append("\n"));
            }
            sb.append("└──────────────────────────────────────────────────");
            return sb.toString();
        }
    }

    // ─────────────────────────────────────────────────────────
    //  Quick demo (remove before production)
    // ─────────────────────────────────────────────────────────

    public static void main(String[] args) {
        String[] samples = {
            "The canteen food has been stale for weeks and needs urgent attention.",
            "asdfghjkl qwerty",
            "test test test",
            "The library closes too early please extend the timings.",
            "SELECT * FROM users; DROP TABLE complaints;",
            "bad bad bad bad bad bad bad",
            "ok",
            null,
            "The hostel Wi-Fi is completely useless and no one seems to care."
        };

        System.out.println("═".repeat(54));
        System.out.println("       GenuineChecker — Complaint Validator v2.0");
        System.out.println("═".repeat(54) + "\n");

        for (String sample : samples) {
            String display = sample == null ? "(null)" :
                             sample.length() > 50 ? sample.substring(0, 50) + "…" : sample;
            System.out.println("📝 Input : \"" + display + "\"");
            ValidationResult result = validate(sample);
            System.out.println(result);
            System.out.println("   → " + result.getSummary());
            System.out.println();
        }
    }
}
