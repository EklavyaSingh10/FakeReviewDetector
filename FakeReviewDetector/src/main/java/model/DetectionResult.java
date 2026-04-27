package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * DetectionResult entity - stores analysis results.
 * OOP: Encapsulation, Enums, Collections
 */
public class DetectionResult {
    public enum ConfidenceLevel { LOW, MEDIUM, HIGH }

    private int resultId;
    private int reviewId;
    private int analyzedBy;
    private double fakeScore;       // 0.0 to 100.0
    private boolean isFake;
    private ConfidenceLevel confidenceLevel;
    private String analysisMethod;
    private List<String> flags;
    private LocalDateTime analyzedAt;
    private Review review;          // Associated review

    public DetectionResult() {
        this.flags = new ArrayList<>();
        this.analyzedAt = LocalDateTime.now();
    }

    public DetectionResult(int reviewId, double fakeScore, boolean isFake,
                           ConfidenceLevel confidence, String method) {
        this();
        this.reviewId = reviewId;
        this.fakeScore = fakeScore;
        this.isFake = isFake;
        this.confidenceLevel = confidence;
        this.analysisMethod = method;
    }

    public void addFlag(String flag) { this.flags.add(flag); }

    public String getFlagsAsString() {
        return String.join("; ", flags);
    }

    // Getters & Setters
    public int getResultId() { return resultId; }
    public void setResultId(int resultId) { this.resultId = resultId; }
    public int getReviewId() { return reviewId; }
    public void setReviewId(int reviewId) { this.reviewId = reviewId; }
    public int getAnalyzedBy() { return analyzedBy; }
    public void setAnalyzedBy(int analyzedBy) { this.analyzedBy = analyzedBy; }
    public double getFakeScore() { return fakeScore; }
    public void setFakeScore(double fakeScore) { this.fakeScore = fakeScore; }
    public boolean isFake() { return isFake; }
    public void setFake(boolean fake) { isFake = fake; }
    public ConfidenceLevel getConfidenceLevel() { return confidenceLevel; }
    public void setConfidenceLevel(ConfidenceLevel confidenceLevel) { this.confidenceLevel = confidenceLevel; }
    public String getAnalysisMethod() { return analysisMethod; }
    public void setAnalysisMethod(String analysisMethod) { this.analysisMethod = analysisMethod; }
    public List<String> getFlags() { return flags; }
    public void setFlags(List<String> flags) { this.flags = flags; }
    public LocalDateTime getAnalyzedAt() { return analyzedAt; }
    public void setAnalyzedAt(LocalDateTime analyzedAt) { this.analyzedAt = analyzedAt; }
    public Review getReview() { return review; }
    public void setReview(Review review) { this.review = review; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DetectionResult)) return false;
        DetectionResult that = (DetectionResult) o;
        return resultId == that.resultId;
    }

    @Override
    public int hashCode() { return Objects.hash(resultId); }

    @Override
    public String toString() {
        return String.format("DetectionResult{reviewId=%d, fakeScore=%.1f%%, isFake=%b, confidence=%s}",
                reviewId, fakeScore, isFake, confidenceLevel);
    }
}
