package dao;

import model.Review;
import util.DatabaseConnection;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * ReviewDAO using pure file-based storage. No external JAR needed.
 */
public class ReviewDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();
    private static final String HEADER =
        "review_id,product_name,reviewer_name,review_text,rating,review_date,source_platform,submitted_by,created_at";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public int saveReview(Review review) {
        try {
            String id = db.nextId("review_id");
            review.setReviewId(Integer.parseInt(id));
            String row = id + ","
                + DatabaseConnection.esc(review.getProductName()) + ","
                + DatabaseConnection.esc(review.getReviewerName()) + ","
                + DatabaseConnection.esc(review.getReviewText()) + ","
                + review.getRating() + ","
                + (review.getReviewDate() != null ? review.getReviewDate().toString() : "") + ","
                + DatabaseConnection.esc(review.getSourcePlatform()) + ","
                + review.getSubmittedBy() + ","
                + DatabaseConnection.getNow();
            db.appendRow(DatabaseConnection.REVIEWS_FILE, row);
            return review.getReviewId();
        } catch (Exception e) {
            System.err.println("[ReviewDAO] Save error: " + e.getMessage());
            return -1;
        }
    }

    public List<Review> getAllReviews() {
        List<Review> list = new ArrayList<>();
        List<String[]> rows = db.readAll(DatabaseConnection.REVIEWS_FILE);
        // reverse so newest first
        Collections.reverse(rows);
        for (String[] row : rows) {
            if (row.length >= 9) list.add(mapRow(row));
        }
        return list;
    }

    public List<Review> searchByProduct(String query) {
        List<Review> list = new ArrayList<>();
        for (String[] row : db.readAll(DatabaseConnection.REVIEWS_FILE)) {
            if (row.length >= 9 &&
                DatabaseConnection.unesc(row[1]).toLowerCase().contains(query.toLowerCase())) {
                list.add(mapRow(row));
            }
        }
        return list;
    }

    public Review getById(int reviewId) {
        for (String[] row : db.readAll(DatabaseConnection.REVIEWS_FILE)) {
            if (row.length >= 9 && row[0].trim().equals(String.valueOf(reviewId))) {
                return mapRow(row);
            }
        }
        return null;
    }

    public int getTotalReviews() {
        return db.readAll(DatabaseConnection.REVIEWS_FILE).size();
    }

    public boolean deleteReview(int reviewId) {
        // Delete from reviews
        List<String[]> all = db.readAll(DatabaseConnection.REVIEWS_FILE);
        List<String> updated = new ArrayList<>();
        boolean found = false;
        for (String[] row : all) {
            if (row[0].trim().equals(String.valueOf(reviewId))) { found = true; continue; }
            updated.add(String.join(",", row));
        }
        db.writeAll(DatabaseConnection.REVIEWS_FILE, HEADER, updated);

        // Also delete related results
        List<String[]> results = db.readAll(DatabaseConnection.RESULTS_FILE);
        List<String> updatedResults = new ArrayList<>();
        for (String[] row : results) {
            if (!row[1].trim().equals(String.valueOf(reviewId)))
                updatedResults.add(String.join(",", row));
        }
        db.writeAll(DatabaseConnection.RESULTS_FILE,
            "result_id,review_id,analyzed_by,fake_score,is_fake,confidence_level,analysis_method,flags,analyzed_at",
            updatedResults);
        return found;
    }

    private Review mapRow(String[] row) {
        Review r = new Review();
        r.setReviewId(Integer.parseInt(row[0].trim()));
        r.setProductName(DatabaseConnection.unesc(row[1].trim()));
        r.setReviewerName(DatabaseConnection.unesc(row[2].trim()));
        r.setReviewText(DatabaseConnection.unesc(row[3].trim()));
        try { r.setRating(Integer.parseInt(row[4].trim())); } catch (Exception ignored) {}
        try { if (!row[5].trim().isEmpty()) r.setReviewDate(LocalDate.parse(row[5].trim())); }
        catch (Exception ignored) {}
        r.setSourcePlatform(DatabaseConnection.unesc(row[6].trim()));
        try { r.setSubmittedBy(Integer.parseInt(row[7].trim())); } catch (Exception ignored) {}
        try {
            if (row.length > 8 && !row[8].trim().isEmpty())
                r.setCreatedAt(LocalDateTime.parse(row[8].trim(), FMT));
        } catch (Exception ignored) {}
        return r;
    }
}
