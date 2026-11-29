@echo off
rem Membangun LiveALifeYalevilleStories.exe dengan Visual Studio (jalankan dari "x64 Native Tools Command Prompt").
rem Pemakaian: build-launcher-msvc.bat [folder-keluaran]
setlocal
cd /d "%~dp0"
set OUT=%~1
if "%OUT%"=="" set OUT=.
if not exist "%OUT%" mkdir "%OUT%"
rc /nologo /fo "%OUT%\launcher.res" launcher.rc || exit /b 1
cl /nologo /O2 /W3 /DUNICODE /D_UNICODE launcher.c "%OUT%\launcher.res" /Fe"%OUT%\LiveALifeYalevilleStories.exe" /link /SUBSYSTEM:WINDOWS user32.lib shell32.lib shlwapi.lib || exit /b 1
del "%OUT%\launcher.res" 2>nul
del launcher.obj 2>nul
echo OK: %OUT%\LiveALifeYalevilleStories.exe
