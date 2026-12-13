@echo off
cd /d "%~dp0.."
where javac >nul 2>nul
if errorlevel 1 (
  echo Java JDK not found. Install a JDK, then try again.
  pause
  exit /b 1
)
if exist out rmdir /s /q out
echo Compiling...
javac -sourcepath . -d out tests\CustomerTypeTest.java tests\RulesAndQueueTest.java tests\DataStoreTest.java tests\FullFlowTest.java
if errorlevel 1 (
  echo Compile failed.
  pause
  exit /b 1
)
for %%T in (CustomerTypeTest RulesAndQueueTest DataStoreTest FullFlowTest) do (
  echo.
  echo ===== %%T =====
  java -cp out %%T
)
pause
