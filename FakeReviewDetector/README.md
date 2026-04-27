# 🔍 FakeDetect AI — Fake Review Detection System
### A Complete Java OOP Project with Swing GUI, H2/MySQL Database, JUnit Tests & Git/GitHub Workflow

---

## 📁 Project Structure

```
FakeReviewDetector/
├── src/main/java/
│   ├── Main.java                          ← Application Entry Point
│   ├── model/
│   │   ├── User.java                      ← User entity (Encapsulation, Enums)
│   │   ├── Review.java                    ← Review entity (Builder Pattern)
│   │   └── DetectionResult.java          ← Result entity (Enums, Collections)
│   ├── dao/
│   │   ├── UserDAO.java                   ← User DB operations (JDBC)
│   │   ├── ReviewDAO.java                 ← Review DB operations (JDBC)
│   │   └── DetectionResultDAO.java       ← Result DB operations (JDBC)
│   ├── service/
│   │   ├── ReviewAnalysisService.java    ← Core NLP detection algorithms
│   │   └── SessionManager.java           ← Login session (Singleton)
│   ├── gui/
│   │   ├── AppTheme.java                 ← Colors, fonts, UI factory methods
│   │   ├── MainFrame.java                ← JFrame window (CardLayout nav)
│   │   ├── LoginPanel.java               ← Login screen (animated bg)
│   │   ├── RegisterPanel.java            ← Register screen (live validation)
│   │   └── DashboardPanel.java           ← Main app (analyze, history, manage)
│   ├── util/
│   │   ├── DatabaseConnection.java       ← Singleton DB connection (H2/MySQL)
│   │   └── PasswordUtil.java             ← SHA-256 hashing, validation
│   └── test/
│       └── FakeReviewDetectorTests.java  ← 27 unit tests (no JUnit jar needed)
├── lib/
│   └── DOWNLOAD_H2_JAR.txt               ← Instructions to get H2 JAR
├── sql/
│   └── schema.sql                         ← MySQL schema + sample data
├── build.bat                              ← Windows build script
├── build.sh                               ← Linux/macOS build script
├── run.bat                                ← Windows run script
├── run.sh                                 ← Linux/macOS run script
├── .gitignore                             ← Git ignore rules
└── README.md                              ← This file
```

---

## 🚀 Quick Start (3 Steps)

### Step 1 — Get the H2 Database JAR
Download H2 (embedded database, no MySQL setup needed):
```
https://repo1.maven.org/maven2/com/h2database/h2/2.2.224/h2-2.2.224.jar
```
Save it as: `FakeReviewDetector/lib/h2.jar`

### Step 2 — Compile
**Windows:**
```cmd
build.bat
```
**Linux/macOS:**
```bash
chmod +x build.sh && ./build.sh
```

### Step 3 — Run
**Windows:**
```cmd
run.bat
```
**Linux/macOS:**
```bash
./run.sh
```

---

## 🔑 Default Login Credentials

| Username | Password   | Role    |
|----------|-----------|---------|
| admin    | Admin@123  | ADMIN   |
| analyst1 | Admin@123  | ANALYST |

> You can also register a new account from the login screen.

---

## 🏗️ OOP Concepts Used

| Concept             | Where Used                                      |
|---------------------|-------------------------------------------------|
| **Encapsulation**   | All model classes (User, Review, DetectionResult) |
| **Inheritance**     | All GUI panels extend JPanel                    |
| **Polymorphism**    | Custom TableCellRenderer, paintComponent()      |
| **Abstraction**     | DAO layer abstracts SQL from business logic     |
| **Singleton**       | DatabaseConnection, SessionManager             |
| **Builder Pattern** | Review.Builder for fluent object creation       |
| **DAO Pattern**     | UserDAO, ReviewDAO, DetectionResultDAO          |
| **MVC Pattern**     | Model (model/), View (gui/), Controller (service/) |
| **Strategy Pattern**| ReviewAnalysisService (pluggable analysis)      |
| **Observer Pattern**| DocumentListener for live password strength    |
| **Inner Classes**   | ResultTableRenderer, Review.Builder             |
| **Enums**           | User.Role, DetectionResult.ConfidenceLevel     |
| **Generics**        | List<Review>, Optional<User>, SwingWorker       |
| **Lambda/Streams**  | Event handlers, Runnable loadData              |

---

## 🧪 Running Tests (27 Unit Tests)

```bash
# Compile tests
javac -cp lib/h2.jar:out/production -d out/production \
  src/main/java/test/FakeReviewDetectorTests.java

# Run tests
java -cp lib/h2.jar:out/production test.FakeReviewDetectorTests
```

Tests cover:
- PasswordUtil: hashing, verification, email/password validation
- User Model: default values, equality, toString
- Review Builder: field assignment, null safety
- DetectionResult: flags, fake score, toString
- ReviewAnalysisService: fake detection accuracy, score ranges

---

## 🗄️ Database Info

**Default (H2 Embedded)** — No setup needed! Runs in-memory automatically.

**MySQL (Optional)** — Edit `util/DatabaseConnection.java`:
```java
private static final String MYSQL_URL = "jdbc:mysql://localhost:3306/fake_review_db";
private static final String MYSQL_USER = "root";
private static final String MYSQL_PASS = "yourpassword";
```
Then run `sql/schema.sql` in MySQL Workbench.

---

## 📊 UML — Class Relationships

```
Main
 └─ MainFrame (JFrame)
     ├─ LoginPanel    ──uses──► UserDAO ──uses──► DatabaseConnection
     ├─ RegisterPanel ──uses──► UserDAO ──uses──► PasswordUtil
     └─ DashboardPanel
          ├─ uses ──► ReviewDAO
          ├─ uses ──► DetectionResultDAO
          ├─ uses ──► ReviewAnalysisService
          └─ uses ──► SessionManager (Singleton)

Model Layer:
  User ◄──── UserDAO
  Review ◄── ReviewDAO
  DetectionResult ◄── DetectionResultDAO
                   └── ReviewAnalysisService (creates)

Service Layer:
  SessionManager (Singleton) ──holds──► User
  ReviewAnalysisService ──analyzes──► Review ──produces──► DetectionResult
```

---

## 🔀 Git / GitHub Workflow

```bash
# 1. Initialize repository
git init
git remote add origin https://github.com/yourusername/FakeReviewDetector.git

# 2. First commit
git add .
git commit -m "feat: initial project setup with OOP structure"

# 3. Feature branch workflow
git checkout -b feature/login-panel
# ... make changes ...
git add src/main/java/gui/LoginPanel.java
git commit -m "feat(gui): add animated login panel with validation"
git push origin feature/login-panel

# 4. Merge via Pull Request on GitHub
git checkout main
git merge feature/login-panel

# Suggested Commit Message Format:
# feat(module): description      — new feature
# fix(module): description       — bug fix
# test(module): description      — test additions
# refactor(module): description  — code cleanup
# docs: description              — documentation
```

---

## 🏗️ Build & Artifactory Management

### Maven (pom.xml approach)
```xml
<dependencies>
  <dependency>
    <groupId>com.h2database</groupId>
    <artifactId>h2</artifactId>
    <version>2.2.224</version>
  </dependency>
  <dependency>
    <groupId>org.junit.jupiter</groupId>
    <artifactId>junit-jupiter</artifactId>
    <version>5.10.0</version>
    <scope>test</scope>
  </dependency>
</dependencies>
```

### Build JAR
```bash
# Create executable JAR
jar cfm FakeReviewDetector.jar manifest.txt -C out/production .
java -jar FakeReviewDetector.jar
```

---

## 🎨 GUI Features

- **Animated Login Page** — floating gradient orbs, smooth animation
- **Real-time Password Strength** — color-coded progress bar
- **Live Validation** — email format, password rules, duplicate checks
- **Dashboard Overview** — stat cards (total reviews, fake count, avg score)
- **Analyze Review** — full-form input, instant NLP analysis with colored verdict
- **Analysis History** — color-coded table (red=fake, green=genuine)
- **Manage Reviews** — search, view, delete reviews
- **Dark Cyber Theme** — deep navy + purple + cyan accent palette

---

## 📦 Detection Algorithms

The `ReviewAnalysisService` runs 7 weighted heuristic checks:

| Check                | Weight | Detects                              |
|---------------------|--------|--------------------------------------|
| Exclamation Marks    | 20%    | Excessive `!!!` usage                |
| CAPS Usage          | 15%    | ALL-CAPS words ratio                 |
| Superlatives        | 20%    | "Best ever", "Buy now", "Amazing"    |
| Repetition          | 15%    | Repeated words/phrases               |
| Review Length       | 10%    | Very short reviews lacking detail    |
| Rating Bias         | 10%    | 5★ with no detail                   |
| Vagueness           | 10%    | Generic words without specifics      |

**Score ≥ 55% → FAKE | Score < 55% → GENUINE**

---

*© 2024 FakeDetect AI — Academic Java OOP Project*
