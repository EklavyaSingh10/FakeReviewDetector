package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Review entity representing a product review.
 * OOP Concepts: Encapsulation, Inheritance-ready, Builder pattern
 */
public class Review {
    private int reviewId;
    private String productName;
    private String reviewerName;
    private String reviewText;
    private int rating;
    private LocalDate reviewDate;
    private String sourcePlatform;
    private int submittedBy;
    private LocalDateTime createdAt;

    // Inner Builder class (Design Pattern)
    public static class Builder {
        private String productName;
        private String reviewerName;
        private String reviewText;
        private int rating;
        private LocalDate reviewDate;
        private String sourcePlatform;
        private int submittedBy;

        public Builder productName(String val) { this.productName = val; return this; }
        public Builder reviewerName(String val) { this.reviewerName = val; return this; }
        public Builder reviewText(String val) { this.reviewText = val; return this; }
        public Builder rating(int val) { this.rating = val; return this; }
        public Builder reviewDate(LocalDate val) { this.reviewDate = val; return this; }
        public Builder sourcePlatform(String val) { this.sourcePlatform = val; return this; }
        public Builder submittedBy(int val) { this.submittedBy = val; return this; }

        public Review build() {
            Review r = new Review();
            r.productName = this.productName;
            r.reviewerName = this.reviewerName;
            r.reviewText = this.reviewText;
            r.rating = this.rating;
            r.reviewDate = this.reviewDate;
            r.sourcePlatform = this.sourcePlatform;
            r.submittedBy = this.submittedBy;
            r.createdAt = LocalDateTime.now();
            return r;
        }
    }

    public Review() { this.createdAt = LocalDateTime.now(); }

    public int getReviewId() { return reviewId; }
    public void setReviewId(int reviewId) { this.reviewId = reviewId; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getReviewerName() { return reviewerName; }
    public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }
    public String getReviewText() { return reviewText; }
    public void setReviewText(String reviewText) { this.reviewText = reviewText; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
    public LocalDate getReviewDate() { return reviewDate; }
    public void setReviewDate(LocalDate reviewDate) { this.reviewDate = reviewDate; }
    public String getSourcePlatform() { return sourcePlatform; }
    public void setSourcePlatform(String sourcePlatform) { this.sourcePlatform = sourcePlatform; }
    public int getSubmittedBy() { return submittedBy; }
    public void setSubmittedBy(int submittedBy) { this.submittedBy = submittedBy; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Review)) return false;
        Review review = (Review) o;
        return reviewId == review.reviewId;
    }

    @Override
    public int hashCode() { return Objects.hash(reviewId); }

    @Override
    public String toString() {
        return "Review{id=" + reviewId + ", product='" + productName + "', rating=" + rating + "}";
    }
}
