#!/bin/bash
set -e

echo "================================================"
echo "  FakeDetect AI - Build Script (Linux/macOS)"
echo "================================================"

# Check Java
command -v javac >/dev/null 2>&1 || { echo "ERROR: javac not found. Install JDK 17+"; exit 1; }
echo "Java: $(java -version 2>&1 | head -1)"

# Check H2 JAR
if [ ! -f "lib/h2.jar" ]; then
    echo ""
    echo "ERROR: lib/h2.jar not found!"
    echo "Download it with:"
    echo "  wget -O lib/h2.jar https://repo1.maven.org/maven2/com/h2database/h2/2.2.224/h2-2.2.224.jar"
    echo "  or: curl -L -o lib/h2.jar https://repo1.maven.org/maven2/com/h2database/h2/2.2.224/h2-2.2.224.jar"
    exit 1
fi

# Clean output
rm -rf out && mkdir -p out/production

echo "[1/3] Compiling source files..."
find src/main/java -name "*.java" > out/sources.txt
javac -cp "lib/h2.jar" -d out/production @out/sources.txt
echo "      Compilation successful!"

echo "[2/3] Creating manifest..."
cat > out/manifest.txt << EOF
Main-Class: Main
Class-Path: lib/h2.jar
EOF

echo "[3/3] Building JAR..."
jar cfm FakeReviewDetector.jar out/manifest.txt -C out/production .

echo ""
echo "================================================"
echo "  BUILD SUCCESSFUL!"
echo "  Run with: ./run.sh  OR  java -cp 'lib/h2.jar:out/production' Main"
echo "================================================"
