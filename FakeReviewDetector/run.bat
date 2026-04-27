@echo off
echo Starting FakeDetect AI...
if exist "FakeReviewDetector.jar" (
    java -jar FakeReviewDetector.jar
) else if exist "out\production" (
    java -cp "lib\h2.jar;out\production" Main
) else (
    echo Please run build.bat first!
    pause
)
