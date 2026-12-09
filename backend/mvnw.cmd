@echo off
rem Minimal Maven Wrapper (only-script) for Windows
setlocal
set "BASEDIR=%~dp0"
for /f "usebackq tokens=1,* delims==" %%A in ("%BASEDIR%.mvn\wrapper\maven-wrapper.properties") do if "%%A"=="distributionUrl" set "DIST_URL=%%B"
for %%F in ("%DIST_URL%") do set "DIST_ZIP=%%~nxF"
set "DIST_NAME=%DIST_ZIP:-bin.zip=%"
if "%MAVEN_USER_HOME%"=="" set "MAVEN_USER_HOME=%USERPROFILE%\.m2"
set "WRAPPER_HOME=%MAVEN_USER_HOME%\wrapper\dists\%DIST_NAME%"
set "MAVEN_HOME=%WRAPPER_HOME%\%DIST_NAME%"
if not exist "%MAVEN_HOME%\bin\mvn.cmd" (
  echo Downloading %DIST_URL%
  powershell -NoProfile -Command "New-Item -ItemType Directory -Force -Path %WRAPPER_HOME% | Out-Null; Invoke-WebRequest -Uri %DIST_URL% -OutFile %WRAPPER_HOME%\%DIST_ZIP%; Expand-Archive -Force %WRAPPER_HOME%\%DIST_ZIP% %WRAPPER_HOME%; Remove-Item %WRAPPER_HOME%\%DIST_ZIP%"
  if errorlevel 1 exit /b 1
)
set "MAVEN_PROJECTBASEDIR=%BASEDIR:~0,-1%"
"%MAVEN_HOME%\bin\mvn.cmd" %*
