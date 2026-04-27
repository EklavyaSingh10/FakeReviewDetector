package test;

import model.DetectionResult;
import model.Review;
import model.User;
import service.ReviewAnalysisService;
import util.PasswordUtil;

import java.time.LocalDate;
import java.util.Arrays;

/**
 * Unit Tests for the Fake Review Detection System.
 * Simulates JUnit 5 test structure.
 * Run with: javac + java, or in IDE with JUnit 5 on classpath.
 *
 * OOP Concepts: Test class, Static methods, Assertions
 */
public class FakeReviewDetectorTests {
    private static int passed = 0;
    private static int failed = 0;
    private static ReviewAnalysisService analysisService = new ReviewAnalysisService();

    // ===================== Test Runner =====================
    public static void main(String[] args) {
        System.out.println("╔════════════════════════════════════════════╗");
        System.out.println("║    RUNNING UNIT TESTS — FakeDetect AI      ║");
        System.out.println("╚════════════════════════════════════════════╝\n");

        // PasswordUtil Tests
        runTest("testHashPasswordNotNull",         FakeReviewDetectorTests::testHashPasswordNotNull);
        runTest("testHashPasswordConsistency",     FakeReviewDetectorTests::testHashPasswordConsistency);
        runTest("testVerifyPasswordCorrect",       FakeReviewDetectorTests::testVerifyPasswordCorrect);
        runTest("testVerifyPasswordWrong",         FakeReviewDetectorTests::testVerifyPasswordWrong);
        runTest("testValidEmail",                  FakeReviewDetectorTests::testValidEmail);
        runTest("testInvalidEmail",                FakeReviewDetectorTests::testInvalidEmail);
        runTest("testStrongPassword",              FakeReviewDetectorTests::testStrongPassword);
        runTest("testWeakPassword",                FakeReviewDetectorTests::testWeakPassword);
        runTest("testPasswordStrengthVeryStrong",  FakeReviewDetectorTests::testPasswordStrengthVeryStrong);
        runTest("testPasswordStrengthWeak",        FakeReviewDetectorTests::testPasswordStrengthWeak);

        // User Model Tests
        runTest("testUserDefaultRole",             FakeReviewDetectorTests::testUserDefaultRole);
        runTest("testUserEquality",                FakeReviewDetectorTests::testUserEquality);
        runTest("testUserToString",                FakeReviewDetectorTests::testUserToString);

        // Review Model / Builder Tests
        runTest("testReviewBuilderBasic",          FakeReviewDetectorTests::testReviewBuilderBasic);
        runTest("testReviewBuilderRating",         FakeReviewDetectorTests::testReviewBuilderRating);

        // DetectionResult Tests
        runTest("testDetectionResultFakeTrue",     FakeReviewDetectorTests::testDetectionResultFakeTrue);
        runTest("testDetectionResultAddFlag",      FakeReviewDetectorTests::testDetectionResultAddFlag);
        runTest("testDetectionResultFlagsString",  FakeReviewDetectorTests::testDetectionResultFlagsString);

        // ReviewAnalysisService Tests
        runTest("testObviousFakeReviewDetected",   FakeReviewDetectorTests::testObviousFakeReviewDetected);
        runTest("testGenuineReviewNotFake",        FakeReviewDetectorTests::testGenuineReviewNotFake);
        runTest("testExclamationScoreHigh",        FakeReviewDetectorTests::testExclamationScoreHigh);
        runTest("testShortReviewFlaggedHigher",    FakeReviewDetectorTests::testShortReviewFlaggedHigher);
        runTest("testFakeScoreRange0to100",        FakeReviewDetectorTests::testFakeScoreRange0to100);
        runTest("testVerdictTextFake",             FakeReviewDetectorTests::testVerdictTextFake);
        runTest("testVerdictTextGenuine",          FakeReviewDetectorTests::testVerdictTextGenuine);

        // Summary
        System.out.println("\n╔════════════════════════════════════════════╗");
        System.out.printf ("║  Results: %d passed, %d failed out of %d total  ║%n",
                passed, failed, passed + failed);
        System.out.println("╚════════════════════════════════════════════╝");
        if (failed == 0) System.out.println("\n✅ ALL TESTS PASSED!");
        else System.out.println("\n❌ " + failed + " test(s) FAILED.");
    }

    private static void runTest(String name, Runnable test) {
        try {
            test.run();
            System.out.printf("  ✅ PASS  %s%n", name);
            passed++;
        } catch (AssertionError | Exception e) {
            System.out.printf("  ❌ FAIL  %s — %s%n", name, e.getMessage());
            failed++;
        }
    }

    // ===================== PasswordUtil Tests =====================
    static void testHashPasswordNotNull() {
        String hash = PasswordUtil.hashPassword("Hello123!");
        assertNotNull(hash, "Hash should not be null");
        assertTrue(hash.length() == 64, "SHA-256 hex should be 64 chars");
    }

    static void testHashPasswordConsistency() {
        String h1 = PasswordUtil.hashPassword("test");
        String h2 = PasswordUtil.hashPassword("test");
        assertEquals(h1, h2, "Same password should produce same hash");
    }

    static void testVerifyPasswordCorrect() {
        String hash = PasswordUtil.hashPassword("Admin@123");
        assertTrue(PasswordUtil.verifyPassword("Admin@123", hash), "Correct password should verify");
    }

    static void testVerifyPasswordWrong() {
        String hash = PasswordUtil.hashPassword("Admin@123");
        assertFalse(PasswordUtil.verifyPassword("wrongpass", hash), "Wrong password should not verify");
    }

    static void testValidEmail() {
        assertTrue(PasswordUtil.isValidEmail("user@example.com"), "Valid email should pass");
        assertTrue(PasswordUtil.isValidEmail("test.user+tag@domain.co"), "Complex valid email should pass");
    }

    static void testInvalidEmail() {
        assertFalse(PasswordUtil.isValidEmail("notanemail"), "No domain should fail");
        assertFalse(PasswordUtil.isValidEmail("@nodomain.com"), "No user should fail");
        assertFalse(PasswordUtil.isValidEmail(null), "Null should fail");
    }

    static void testStrongPassword() {
        assertTrue(PasswordUtil.isStrongPassword("Admin@123"), "Strong password should pass");
        assertTrue(PasswordUtil.isStrongPassword("Secure#Pass9!"), "Complex password should pass");
    }

    static void testWeakPassword() {
        assertFalse(PasswordUtil.isStrongPassword("password"), "No uppercase/digit/special should fail");
        assertFalse(PasswordUtil.isStrongPassword("short"), "Too short should fail");
        assertFalse(PasswordUtil.isStrongPassword(null), "Null should fail");
    }

    static void testPasswordStrengthVeryStrong() {
        String strength = PasswordUtil.getPasswordStrength("SuperSecure@1234");
        assertEquals("Very Strong", strength, "Should be Very Strong");
    }

    static void testPasswordStrengthWeak() {
        String strength = PasswordUtil.getPasswordStrength("abc");
        assertEquals("Too Short", strength, "3-char should be Too Short");
    }

    // ===================== User Model Tests =====================
    static void testUserDefaultRole() {
        User u = new User();
        assertEquals(User.Role.VIEWER, u.getRole(), "Default role should be VIEWER");
        assertTrue(u.isActive(), "Default user should be active");
    }

    static void testUserEquality() {
        User u1 = new User();
        u1.setUserId(1);
        u1.setUsername("alice");
        User u2 = new User();
        u2.setUserId(1);
        u2.setUsername("alice");
        assertEquals(u1, u2, "Users with same ID and username should be equal");
    }

    static void testUserToString() {
        User u = new User("bob", "b@x.com", "hash", "Bob Smith", User.Role.ANALYST);
        u.setUserId(5);
        String s = u.toString();
        assertTrue(s.contains("bob"), "toString should contain username");
        assertTrue(s.contains("ANALYST"), "toString should contain role");
    }

    // ===================== Review Model Tests =====================
    static void testReviewBuilderBasic() {
        Review r = new Review.Builder()
            .productName("Test Product")
            .reviewText("This is a test review")
            .rating(4)
            .build();
        assertEquals("Test Product", r.getProductName(), "Product name should match");
        assertEquals(4, r.getRating(), "Rating should be 4");
        assertNotNull(r.getCreatedAt(), "Created at should be set");
    }

    static void testReviewBuilderRating() {
        Review r = new Review.Builder().productName("P").reviewText("T").rating(5).build();
        assertEquals(5, r.getRating(), "Rating 5 should be set");
    }

    // ===================== DetectionResult Tests =====================
    static void testDetectionResultFakeTrue() {
        DetectionResult dr = new DetectionResult(1, 75.0, true,
            DetectionResult.ConfidenceLevel.HIGH, "Test");
        assertTrue(dr.isFake(), "isFake should be true");
        assertEquals(75.0, dr.getFakeScore(), "Fake score should be 75.0");
    }

    static void testDetectionResultAddFlag() {
        DetectionResult dr = new DetectionResult();
        dr.addFlag("Excessive exclamation marks");
        assertEquals(1, dr.getFlags().size(), "Should have 1 flag");
        assertEquals("Excessive exclamation marks", dr.getFlags().get(0), "Flag text should match");
    }

    static void testDetectionResultFlagsString() {
        DetectionResult dr = new DetectionResult();
        dr.addFlag("Flag A");
        dr.addFlag("Flag B");
        String s = dr.getFlagsAsString();
        assertTrue(s.contains("Flag A"), "Flags string should contain Flag A");
        assertTrue(s.contains("Flag B"), "Flags string should contain Flag B");
    }

    // ===================== ReviewAnalysisService Tests =====================
    static void testObviousFakeReviewDetected() {
        Review fake = new Review.Builder()
            .productName("Product X")
            .reviewText("AMAZING!!! BEST EVER!!! BUY NOW!!! INCREDIBLE!!! PERFECT PERFECT PERFECT!!!")
            .rating(5).submittedBy(1).build();
        fake.setReviewId(999);
        DetectionResult result = analysisService.analyzeReview(fake, 1);
        assertTrue(result.isFake(), "Obvious fake review should be detected as fake");
        assertTrue(result.getFakeScore() > 50, "Fake score should be > 50 for obvious fake");
    }

    static void testGenuineReviewNotFake() {
        Review genuine = new Review.Builder()
            .productName("Sony Headphones")
            .reviewText("Good noise cancellation but the ear cushions can get uncomfortable after 2-3 hours of use. " +
                        "The battery life is excellent at around 28-30 hours. " +
                        "Sound quality is impressive with balanced bass and clear highs. " +
                        "Build quality feels premium but the headband could be more comfortable.")
            .rating(4).submittedBy(1).build();
        genuine.setReviewId(998);
        DetectionResult result = analysisService.analyzeReview(genuine, 1);
        assertFalse(result.isFake(), "Detailed genuine review should not be flagged as fake");
    }

    static void testExclamationScoreHigh() {
        Review r = new Review.Builder()
            .productName("P").reviewText("Wow!!! Amazing!!! Best!!! Love it!!! Must buy!!!").rating(5)
            .submittedBy(1).build();
        r.setReviewId(997);
        DetectionResult dr = analysisService.analyzeReview(r, 1);
        assertTrue(dr.getFakeScore() > 30, "Heavy exclamations should increase score > 30");
    }

    static void testShortReviewFlaggedHigher() {
        Review short1 = new Review.Builder()
            .productName("P").reviewText("Good.").rating(5).submittedBy(1).build();
        short1.setReviewId(996);
        DetectionResult dr1 = analysisService.analyzeReview(short1, 1);

        Review long1 = new Review.Builder()
            .productName("P")
            .reviewText("The product arrived on time and the packaging was intact. " +
                        "Setup was straightforward. Performance is consistent under typical workloads.")
            .rating(5).submittedBy(1).build();
        long1.setReviewId(995);
        DetectionResult dr2 = analysisService.analyzeReview(long1, 1);
        assertTrue(dr1.getFakeScore() >= dr2.getFakeScore(), "Short review should score >= longer detailed review");
    }

    static void testFakeScoreRange0to100() {
        Review r = new Review.Builder()
            .productName("X").reviewText("Best ever!!! Amazing!!! Perfect!!! BUY NOW!!! BEST BEST BEST!!!")
            .rating(5).submittedBy(1).build();
        r.setReviewId(994);
        DetectionResult dr = analysisService.analyzeReview(r, 1);
        assertTrue(dr.getFakeScore() >= 0 && dr.getFakeScore() <= 100,
            "Fake score must be between 0 and 100");
    }

    static void testVerdictTextFake() {
        DetectionResult dr = new DetectionResult(1, 80.0, true, DetectionResult.ConfidenceLevel.HIGH, "test");
        String verdict = ReviewAnalysisService.getVerdictText(dr);
        assertTrue(verdict.contains("FAKE"), "Fake verdict should contain FAKE");
    }

    static void testVerdictTextGenuine() {
        DetectionResult dr = new DetectionResult(1, 15.0, false, DetectionResult.ConfidenceLevel.LOW, "test");
        String verdict = ReviewAnalysisService.getVerdictText(dr);
        assertEquals("GENUINE", verdict, "Score < 25 should return GENUINE");
    }

    // ===================== Assertion Helpers =====================
    static void assertEquals(Object expected, Object actual, String message) {
        if (!expected.equals(actual))
            throw new AssertionError(message + " — expected: " + expected + ", got: " + actual);
    }

    static void assertEquals(double expected, double actual, String message) {
        if (Math.abs(expected - actual) > 0.0001)
            throw new AssertionError(message + " — expected: " + expected + ", got: " + actual);
    }

    static void assertEquals(int expected, int actual, String message) {
        if (expected != actual)
            throw new AssertionError(message + " — expected: " + expected + ", got: " + actual);
    }

    static void assertTrue(boolean condition, String message) {
        if (!condition) throw new AssertionError("assertTrue failed: " + message);
    }

    static void assertFalse(boolean condition, String message) {
        if (condition) throw new AssertionError("assertFalse failed: " + message);
    }

    static void assertNotNull(Object obj, String message) {
        if (obj == null) throw new AssertionError("assertNotNull failed: " + message);
    }
}
