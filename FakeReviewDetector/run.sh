#!/bin/bash
echo "Starting FakeDetect AI..."
if [ -f "FakeReviewDetector.jar" ]; then
    java -jar FakeReviewDetector.jar
elif [ -d "out/production" ]; then
    java -cp "lib/h2.jar:out/production" Main
else
    echo "Please run ./build.sh first!"
    exit 1
fi
