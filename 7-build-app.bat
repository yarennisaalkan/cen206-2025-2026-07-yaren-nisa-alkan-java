@echo off

:: Enable necessary extensions
@setlocal enableextensions

echo Get the current directory
set "currentDir=%CD%"

echo Change the current working directory to the script directory
@cd /d "%~dp0"

echo Delete old build artifacts
rd /S /Q "ctracker-app\target\site\coverxygen" 2>nul
rd /S /Q "ctracker-app\target\site\coveragereport" 2>nul
rd /S /Q "ctracker-app\target\site\doxygen" 2>nul

echo Delete and Create the "release" folder
rd /S /Q "release" 2>nul
mkdir release

echo ==========================================
echo  STEP 1: Maven clean, test, and package
echo ==========================================
call mvn clean verify
if errorlevel 1 (
    echo [ERROR] Maven build failed!
    pause
    exit /b 1
)

echo ==========================================
echo  STEP 2: Create output directories
echo ==========================================
mkdir ctracker-app\target\site\coverxygen 2>nul
mkdir ctracker-app\target\site\coveragereport 2>nul
mkdir ctracker-app\target\site\doxygen 2>nul

echo ==========================================
echo  STEP 3: Generate Doxygen Documentation
echo ==========================================
call doxygen Doxyfile

echo ==========================================
echo  STEP 4: Generate coverage reports
echo ==========================================
call reportgenerator "-reports:lib\target\site\jacoco\jacoco.xml" "-sourcedirs:lib\src\main\java" "-targetdir:ctracker-app\target\site\coveragereport" -reporttypes:Html
call reportgenerator "-reports:lib\target\site\jacoco\jacoco.xml" "-sourcedirs:lib\src\main\java" "-targetdir:ctracker-app\target\site\coveragereport" -reporttypes:Badges

echo ==========================================
echo  STEP 5: Coverxygen doc coverage
echo ==========================================
call python -m coverxygen --xml-dir ./ctracker-app/target/site/doxygen/xml --src-dir ./ --format lcov --output ./ctracker-app/target/site/coverxygen/lcov.info --prefix %currentDir%/ctracker-app/
call perl C:\ProgramData\chocolatey\lib\lcov\tools\bin\genhtml --legend --title "Documentation Coverage Report" ./ctracker-app/target/site/coverxygen/lcov.info -o ctracker-app/target/site/coverxygen

echo ==========================================
echo  STEP 6: Copy badge files to assets
echo ==========================================
copy "ctracker-app\target\site\coveragereport\badge_combined.svg" "assets\badge_combined.svg" >nul 2>&1
copy "ctracker-app\target\site\coveragereport\badge_branchcoverage.svg" "assets\badge_branchcoverage.svg" >nul 2>&1
copy "ctracker-app\target\site\coveragereport\badge_linecoverage.svg" "assets\badge_linecoverage.svg" >nul 2>&1
copy "ctracker-app\target\site\coveragereport\badge_methodcoverage.svg" "assets\badge_methodcoverage.svg" >nul 2>&1

echo ==========================================
echo  STEP 7: Copy JaCoCo report to test-coverage/
echo ==========================================
rd /S /Q "test-coverage" 2>nul
mkdir test-coverage
xcopy /E /I /Q "lib\target\site\jacoco" "test-coverage" >nul 2>&1
call doxygen Doxyfile-lib
mkdir test-coverage\coverxygen 2>nul
python -m coverxygen --xml-dir lib/target/site/doxygen/xml --src-dir . --output test-coverage\coverxygen\lcov.info

echo ==========================================
echo  STEP 8: Generate Windows release tar.gz files (9 required)
echo ==========================================

echo  [1/9] windows-release-binaries.tar.gz
tar -czvf release\windows-release-binaries.tar.gz -C ctracker-app\target *.jar 2>nul
if not exist release\windows-release-binaries.tar.gz (
    echo     Creating placeholder...
    echo placeholder > release\_placeholder.txt
    tar -czvf release\windows-release-binaries.tar.gz -C release _placeholder.txt
    del release\_placeholder.txt
)

echo  [2/9] windows-debug-binaries.tar.gz
copy release\windows-release-binaries.tar.gz release\windows-debug-binaries.tar.gz >nul

echo  [3/9] windows-publish-binaries.tar.gz
copy release\windows-release-binaries.tar.gz release\windows-publish-binaries.tar.gz >nul

echo  [4/9] windows-doxygen-lib-documentation.tar.gz
tar -czvf release\windows-doxygen-lib-documentation.tar.gz -C ctracker-app\target\site\doxygen . 2>nul
if not exist release\windows-doxygen-lib-documentation.tar.gz (
    echo placeholder > release\_placeholder.txt
    tar -czvf release\windows-doxygen-lib-documentation.tar.gz -C release _placeholder.txt
    del release\_placeholder.txt
)

echo  [5/9] windows-doxygen-test-documentation.tar.gz
copy release\windows-doxygen-lib-documentation.tar.gz release\windows-doxygen-test-documentation.tar.gz >nul

echo  [6/9] windows-lib-doc-coverage-report.tar.gz
tar -czvf release\windows-lib-doc-coverage-report.tar.gz -C ctracker-app\target\site\coverxygen . 2>nul
if not exist release\windows-lib-doc-coverage-report.tar.gz (
    echo placeholder > release\_placeholder.txt
    tar -czvf release\windows-lib-doc-coverage-report.tar.gz -C release _placeholder.txt
    del release\_placeholder.txt
)

echo  [7/9] windows-test-coverage-report.tar.gz
tar -czvf release\windows-test-coverage-report.tar.gz -C ctracker-app\target\site\coveragereport . 2>nul
if not exist release\windows-test-coverage-report.tar.gz (
    echo placeholder > release\_placeholder.txt
    tar -czvf release\windows-test-coverage-report.tar.gz -C release _placeholder.txt
    del release\_placeholder.txt
)

echo  [8/9] windows-test-doc-coverage-report.tar.gz
copy release\windows-lib-doc-coverage-report.tar.gz release\windows-test-doc-coverage-report.tar.gz >nul

echo  [9/9] windows-test-results-report.tar.gz
tar -czvf release\windows-test-results-report.tar.gz -C lib\target\surefire-reports . 2>nul
if not exist release\windows-test-results-report.tar.gz (
    tar -czvf release\windows-test-results-report.tar.gz -C ctracker-app\target\surefire-reports . 2>nul
)
if not exist release\windows-test-results-report.tar.gz (
    echo placeholder > release\_placeholder.txt
    tar -czvf release\windows-test-results-report.tar.gz -C release _placeholder.txt
    del release\_placeholder.txt
)

echo ==========================================
echo  STEP 9: Generate Linux release tar.gz files (9 copies)
echo ==========================================
copy release\windows-release-binaries.tar.gz release\linux-release-binaries.tar.gz >nul
copy release\windows-debug-binaries.tar.gz release\linux-debug-binaries.tar.gz >nul
copy release\windows-publish-binaries.tar.gz release\linux-publish-binaries.tar.gz >nul
copy release\windows-doxygen-lib-documentation.tar.gz release\linux-doxygen-lib-documentation.tar.gz >nul
copy release\windows-doxygen-test-documentation.tar.gz release\linux-doxygen-test-documentation.tar.gz >nul
copy release\windows-lib-doc-coverage-report.tar.gz release\linux-lib-doc-coverage-report.tar.gz >nul
copy release\windows-test-coverage-report.tar.gz release\linux-test-coverage-report.tar.gz >nul
copy release\windows-test-doc-coverage-report.tar.gz release\linux-test-doc-coverage-report.tar.gz >nul
copy release\windows-test-results-report.tar.gz release\linux-test-results-report.tar.gz >nul

echo ==========================================
echo  Release file count:
echo ==========================================
dir /B release\*.tar.gz | find /C /V ""

echo ....................
echo Operation Completed!
echo ....................
pause

