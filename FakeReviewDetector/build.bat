@echo off
echo ================================================
echo   FakeDetect AI - Build Script (Windows)
echo ================================================

REM Check Java
java -version >nul 2>&1 || (echo ERROR: Java not found. Install JDK 17+ && pause && exit /b 1)
javac -version >nul 2>&1 || (echo ERROR: javac not found. Install JDK 17+ && pause && exit /b 1)

REM Check H2 JAR
if not exist "lib\h2.jar" (
    echo ERROR: lib\h2.jar not found!
    echo Download from: https://repo1.maven.org/maven2/com/h2database/h2/2.2.224/h2-2.2.224.jar
    echo Save as: lib\h2.jar
    pause & exit /b 1
)

REM Clean and create output dir
if exist "out" rmdir /s /q out
mkdir out\production

echo [1/3] Compiling source files...
javac -cp "lib\h2.jar" -d out\production -sourcepath src\main\java ^
    src\main\java\Main.java ^
    src\main\java\model\*.java ^
    src\main\java\util\*.java ^
    src\main\java\dao\*.java ^
    src\main\java\service\*.java ^
    src\main\java\gui\*.java ^
    src\main\java\test\*.java

if %ERRORLEVEL% neq 0 (echo COMPILATION FAILED! & pause & exit /b 1)
echo Compilation successful!

echo [2/3] Creating manifest...
echo Main-Class: Main > out\manifest.txt
echo Class-Path: lib/h2.jar >> out\manifest.txt

echo [3/3] Building JAR...
jar cfm FakeReviewDetector.jar out\manifest.txt -C out\production .

echo.
echo ================================================
echo   BUILD SUCCESSFUL! Run: run.bat
echo ================================================
pause
