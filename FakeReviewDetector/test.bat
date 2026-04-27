@echo off
echo ================================================
echo   FakeDetect AI - Running Unit Tests
echo ================================================
if exist "out\production" (
    java -cp "lib\h2.jar;out\production" test.FakeReviewDetectorTests
) else (
    echo Build first with build.bat
    pause
)
