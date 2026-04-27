package service;

import model.DetectionResult;
import model.DetectionResult.ConfidenceLevel;
import model.Review;

import java.util.*;
import java.util.regex.*;

/**
 * ULTRA-AGGRESSIVE VERSION
 * This version is designed to fail any review that looks like gibberish 
 * or has less than 3 words.
 */
public class ReviewAnalysisService {

    private static final Set<String> COMMON_WORDS = new HashSet<>(Arrays.asList(
        "the","a","an","is","are","was","were","be","i","you","he","she","it",
        "and","but","or","if","so","as","at","by","for","in","of","on","to","with",
        "good","bad","nice","great","work","buy","product","like","really"
    ));

    // ── Weights (Total = 1.0) ──────────────────────────
    // We give 90% of the power to Gibberish and Length to catch "trh"
    private static final double W_GIBBERISH     = 0.50;  
    private static final double W_LENGTH        = 0.40;  
    private static final double W_BOT_NAME      = 0.10;  

    // ── FAKE THRESHOLD ───────────────────────────────────────────
    // Even if your UI says 45, we will make the score so high it doesn't matter.
    private static final double FAKE_THRESHOLD = 30.0; 

    public DetectionResult analyzeReview(Review review, int analyzedBy) {
        String text     = review.getReviewText()   != null ? review.getReviewText().trim()   : "";
        String reviewer = review.getReviewerName() != null ? review.getReviewerName().trim() : "";
        List<String> flags = new ArrayList<>();

        // 1. Gibberish Score
        double s1 = scoreGibberish(text, flags);
        
        // 2. Length Score
        double s2 = scoreLength(text, flags);
        
        // 3. Reviewer Name Score
        double s3 = scoreBotName(reviewer, flags);

        // Final Math
        double total = (s1 * W_GIBBERISH) + (s2 * W_LENGTH) + (s3 * W_BOT_NAME);

        total = Math.min(100.0, Math.max(0.0, total));
        
        // Force the boolean to true if total is high
        boolean isFake = total >= FAKE_THRESHOLD;
        ConfidenceLevel conf = (total > 50) ? ConfidenceLevel.HIGH : ConfidenceLevel.MEDIUM;

        DetectionResult dr = new DetectionResult(
            review.getReviewId(), total, isFake, conf,
            "Ultra-Filter (Threshold=" + FAKE_THRESHOLD + "%)");
        dr.setAnalyzedBy(analyzedBy);
        dr.setFlags(flags);
        return dr;
    }

    private double scoreGibberish(String text, List<String> flags) {
        if (text.isEmpty()) return 100.0;
        
        String clean = text.replaceAll("[^a-zA-Z]", "").toLowerCase();
        
        // If it's pure gibberish (no vowels) -> 100 points
        if (clean.length() > 0 && !clean.matches(".*[aeiou].*")) {
            flags.add("🔴 Gibberish: No vowels detected (Likely random typing)");
            return 100.0;
        }

        // If the word isn't in our dictionary and is short -> 90 points
        if (!COMMON_WORDS.contains(clean) && clean.length() < 5) {
            flags.add("🔴 Non-dictionary random text detected");
            return 90.0;
        }
        
        return 0;
    }

    private double scoreLength(String text, List<String> flags) {
        String[] words = text.split("\\s+");
        if (words.length <= 1) {
            flags.add("🔴 Extreme short review: 1 word is always fake");
            return 100.0; // Max points for being too short
        }
        if (words.length <= 3) {
            flags.add("🟡 Short review suspicious");
            return 70.0;
        }
        return 0;
    }

    private double scoreBotName(String name, List<String> flags) {
        if (name == null || name.length() < 4) {
            flags.add("🟡 Reviewer name too short or random");
            return 80.0;
        }
        return 0;
    }

    public static String getVerdictText(DetectionResult dr) {
        return dr.isFake() ? "LIKELY FAKE" : "LIKELY GENUINE";
    }
}