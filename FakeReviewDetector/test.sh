#!/bin/bash
echo "================================================"
echo "  FakeDetect AI - Running Unit Tests"
echo "================================================"
if [ -d "out/production" ]; then
    java -cp "lib/h2.jar:out/production" test.FakeReviewDetectorTests
else
    echo "Build first with ./build.sh"
fi
