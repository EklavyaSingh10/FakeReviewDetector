package util;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * Pure Java file-based data storage — NO external JAR needed at all.
 * Saves data to CSV files in a local "data/" folder.
 */
public class DatabaseConnection {

    public static final String DATA_DIR      = "data";
    public static final String USERS_FILE    = DATA_DIR + "/users.csv";
    public static final String REVIEWS_FILE  = DATA_DIR + "/reviews.csv";
    public static final String RESULTS_FILE  = DATA_DIR + "/results.csv";
    public static final String LOGS_FILE     = DATA_DIR + "/logs.csv";
    public static final String COUNTERS_FILE = DATA_DIR + "/counters.properties";

    private static DatabaseConnection instance;
    private Properties counters = new Properties();

    private DatabaseConnection() { initStorage(); }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) instance = new DatabaseConnection();
        return instance;
    }

    private void initStorage() {
        try {
            new File(DATA_DIR).mkdirs();
            createIfMissing(USERS_FILE,
                "user_id,username,email,password_hash,full_name,role,created_at,last_login,is_active");
            createIfMissing(REVIEWS_FILE,
                "review_id,product_name,reviewer_name,review_text,rating,review_date,source_platform,submitted_by,created_at");
            createIfMissing(RESULTS_FILE,
                "result_id,review_id,analyzed_by,fake_score,is_fake,confidence_level,analysis_method,flags,analyzed_at");
            createIfMissing(LOGS_FILE,
                "log_id,user_id,action,details,log_time");

            File cf = new File(COUNTERS_FILE);
            if (cf.exists()) {
                counters.load(new FileInputStream(cf));
            } else {
                counters.setProperty("user_id",   "0");
                counters.setProperty("review_id",  "0");
                counters.setProperty("result_id",  "0");
                counters.setProperty("log_id",     "0");
                saveCounters();
            }

            if (readAll(USERS_FILE).isEmpty()) insertDefaultData();
            System.out.println("[DB] File storage ready in: " + DATA_DIR + "/");
        } catch (Exception e) {
            System.err.println("[DB] Init error: " + e.getMessage());
        }
    }

    private void createIfMissing(String path, String header) throws IOException {
        File f = new File(path);
        if (!f.exists()) {
            PrintWriter pw = new PrintWriter(new FileWriter(f));
            pw.println(header);
            pw.close();
        }
    }

    private void insertDefaultData() {
        try {
            String hash = "e86f78a8a3caf0b60d8e74e5942aa6d86dc150cd3c03338aef25b7d2d7e3acc7";
            String now  = getNow();
            appendRow(USERS_FILE, nextId("user_id")
                + ",admin,admin@fakedetect.com," + hash + ",System Administrator,ADMIN," + now + ",,true");
            appendRow(USERS_FILE, nextId("user_id")
                + ",analyst1,analyst@fakedetect.com," + hash + ",John Analyst,ANALYST," + now + ",,true");

            appendRow(REVIEWS_FILE, nextId("review_id")
                + ",Sony WH-1000XM5,FakeJohn,"
                + esc("AMAZING!!! Best ever!!! BUY NOW!!! 5 STARS!!! Perfect!!!") + ",5,2024-01-15,Amazon,1," + now);
            appendRow(REVIEWS_FILE, nextId("review_id")
                + ",Sony WH-1000XM5,AudioPhile99,"
                + esc("Good noise cancellation but ear cushions get uncomfortable after 2 hours. Battery excellent at 30 hours.")
                + ",4,2024-01-20,Amazon,1," + now);
            appendRow(REVIEWS_FILE, nextId("review_id")
                + ",iPhone 15 Pro,TechLover,"
                + esc("This phone changed my life!!! INCREDIBLE!!! Greatest thing EVER!!!") + ",5,2024-02-01,Apple Store,1," + now);
            appendRow(REVIEWS_FILE, nextId("review_id")
                + ",iPhone 15 Pro,Sarah_M,"
                + esc("Camera improvements noticeable. Titanium frame feels premium. USB-C finally here.") + ",4,2024-02-10,Apple Store,1," + now);
            appendRow(REVIEWS_FILE, nextId("review_id")
                + ",Samsung Galaxy S24,BotUser123,"
                + esc("Perfect! Amazing! Buy now! Best product! Highly recommend! Excellent!") + ",5,2024-03-01,Flipkart,1," + now);
            appendRow(REVIEWS_FILE, nextId("review_id")
                + ",Samsung Galaxy S24,TechReviewer,"
                + esc("Good camera system. Battery life improved. Gets warm under heavy load.") + ",4,2024-03-05,Flipkart,1," + now);

            System.out.println("[DB] Default data inserted.");
        } catch (Exception e) {
            System.err.println("[DB] Default data error: " + e.getMessage());
        }
    }

    // ─── Public API ──────────────────────────────────────────────────────────

    public synchronized String nextId(String key) {
        int v = Integer.parseInt(counters.getProperty(key, "0")) + 1;
        counters.setProperty(key, String.valueOf(v));
        saveCounters();
        return String.valueOf(v);
    }

    public synchronized void appendRow(String file, String row) {
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(file, true));
            pw.println(row);
            pw.close();
        } catch (IOException e) {
            System.err.println("[DB] Write error: " + e.getMessage());
        }
    }

    public synchronized List<String[]> readAll(String file) {
        List<String[]> rows = new ArrayList<>();
        try {
            BufferedReader br = new BufferedReader(new FileReader(file));
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (!line.trim().isEmpty()) rows.add(parseLine(line));
            }
            br.close();
        } catch (IOException e) {
            System.err.println("[DB] Read error: " + e.getMessage());
        }
        return rows;
    }

    public synchronized void writeAll(String file, String header, List<String> rows) {
        try {
            PrintWriter pw = new PrintWriter(new FileWriter(file, false));
            pw.println(header);
            for (String row : rows) pw.println(row);
            pw.close();
        } catch (IOException e) {
            System.err.println("[DB] Overwrite error: " + e.getMessage());
        }
    }

    public static String esc(String val) {
        if (val == null) return "";
        return val.replace(",", "COMMA").replace("\n", " ").replace("\r", "");
    }

    public static String unesc(String val) {
        if (val == null) return "";
        return val.replace("COMMA", ",");
    }

    public static String[] parseLine(String line) {
        return line.split(",", -1);
    }

    public static String getNow() {
        return new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
    }

    private void saveCounters() {
        try {
            counters.store(new FileOutputStream(COUNTERS_FILE), "Counters");
        } catch (IOException e) {
            System.err.println("[DB] Counter save error: " + e.getMessage());
        }
    }

    public void closeConnection() {
        System.out.println("[DB] Storage closed.");
    }

    // kept for compile compatibility only
    public java.sql.Connection getConnection() { return null; }
}
