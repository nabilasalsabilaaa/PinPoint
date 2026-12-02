@echo off
REM ============================================================================
REM Skrip CLI Pengujian Matriks Perangkat (Firebase Test Lab - Google Cloud SDK)
REM Pastikan sudah login: gcloud auth login && gcloud config set project <PROJECT_ID>
REM ============================================================================

set APP_APK=..\..\PinPoint_frontend\app\build\outputs\apk\debug\app-debug.apk
set TEST_APK=..\..\PinPoint_frontend\app\build\outputs\apk\androidTest\debug\app-debug-androidTest.apk

gcloud firebase test android run ^
  --type instrumentation ^
  --app "%APP_APK%" ^
  --test "%TEST_APK%" ^
  --device model=Pixel2,version=28,locale=id,orientation=portrait ^
  --device model=MediumPhone.arm,version=30,locale=id,orientation=portrait ^
  --device model=oriole,version=33,locale=id,orientation=portrait ^
  --timeout 10m
