package dao;

import model.DetectionResult;
import util.DatabaseConnection;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * DetectionResultDAO using pure file-based storage. No external JAR needed.
 */
public class DetectionResultDAO {
    private final DatabaseConnection db = DatabaseConnection.getInstance();
    private static final String HEADER =
        "result_id,review_id,analyzed_by,fake_score,is_fake,confidence_level,analysis_method,flags,analyzed_at";
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public boolean saveResult(DetectionResult result) {
        try {
            String id = db.nextId("result_id");
            result.setResultId(Integer.parseInt(id));
            String row = id + ","
                + result.getReviewId() + ","
                + result.getAnalyzedBy() + ","
                + String.format("%.2f", result.getFakeScore()) + ","
                + result.isFake() + ","
                + result.getConfidenceLevel().name() + ","
                + DatabaseConnection.esc(result.getAnalysisMethod()) + ","
                + DatabaseConnection.esc(result.getFlagsAsString()) + ","
                + DatabaseConnection.getNow();
            db.appendRow(DatabaseConnection.RESULTS_FILE, row);
            return true;
        } catch (Exception e) {
            System.err.println("[ResultDAO] Save error: " + e.getMessage());
            return false;
        }
    }

    public List<DetectionResult> getAllResults() {
        List<DetectionResult> list = new ArrayList<>();
        List<String[]> rows = db.readAll(DatabaseConnection.RESULTS_FILE);
        Collections.reverse(rows);
        for (String[] row : rows) {
            if (row.length >= 9) list.add(mapRow(row));
        }
        return list;
    }

    public int getTotalAnalyzed() {
        return db.readAll(DatabaseConnection.RESULTS_FILE).size();
    }

    public int getFakeCount() {
        int count = 0;
        for (String[] row : db.readAll(DatabaseConnection.RESULTS_FILE)) {
            if (row.length >= 5 && "true".equalsIgnoreCase(row[4].trim())) count++;
        }
        return count;
    }

    public double getAverageFakeScore() {
        List<String[]> rows = db.readAll(DatabaseConnection.RESULTS_FILE);
        if (rows.isEmpty()) return 0.0;
        double sum = 0;
        for (String[] row : rows) {
            try { sum += Double.parseDouble(row[3].trim()); } catch (Exception ignored) {}
        }
        return sum / rows.size();
    }

    private DetectionResult mapRow(String[] row) {
        DetectionResult dr = new DetectionResult();
        try { dr.setResultId(Integer.parseInt(row[0].trim())); } catch (Exception ignored) {}
        try { dr.setReviewId(Integer.parseInt(row[1].trim())); } catch (Exception ignored) {}
        try { dr.setAnalyzedBy(Integer.parseInt(row[2].trim())); } catch (Exception ignored) {}
        try { dr.setFakeScore(Double.parseDouble(row[3].trim())); } catch (Exception ignored) {}
        dr.setFake("true".equalsIgnoreCase(row[4].trim()));
        try { dr.setConfidenceLevel(DetectionResult.ConfidenceLevel.valueOf(row[5].trim())); }
        catch (Exception e) { dr.setConfidenceLevel(DetectionResult.ConfidenceLevel.LOW); }
        dr.setAnalysisMethod(DatabaseConnection.unesc(row[6].trim()));
        String flags = DatabaseConnection.unesc(row[7].trim());
        if (!flags.isEmpty()) {
            dr.setFlags(new ArrayList<>(Arrays.asList(flags.split("; "))));
        }
        try {
            if (!row[8].trim().isEmpty())
                dr.setAnalyzedAt(LocalDateTime.parse(row[8].trim(), FMT));
        } catch (Exception ignored) {}
        return dr;
    }
}
