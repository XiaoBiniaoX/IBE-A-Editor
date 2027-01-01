@echo off
setlocal
if not exist "%~dp0Temp" mkdir "%~dp0Temp"
set "TEMP=%~dp0Temp"
set "TMP=%TEMP%"
rem Windows Java reads Gradle worker @argfiles in the system code page.
set "_JAVA_OPTIONS=%_JAVA_OPTIONS% -Dfile.encoding=COMPAT"
set "JAVA_HOME=C:\BinApps\Java\jdk25"
set "NFRT_ASSET_ROOT=%USERPROFILE%\.gradle\caches\neoformruntime\assets"
if defined GRADLE_USER_HOME set "NFRT_ASSET_ROOT=%GRADLE_USER_HOME%\caches\neoformruntime\assets"
set "IBE_GRADLE_ARGS=%*"
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0build-timeout.ps1"
exit /b %errorlevel%
