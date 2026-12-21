@echo off
setlocal enabledelayedexpansion

REM Builds WallpaperHelper.apk directly from the Android SDK command-line tools.
REM Requirements: JDK 11+ (JAVA_HOME) and Android SDK with platforms\android-28 and build-tools\28.0.3+ (or 34.0.0).

if "%ANDROID_HOME%"=="" set "ANDROID_HOME=%LOCALAPPDATA%\Android\Sdk"
set "PLATFORM=%ANDROID_HOME%\platforms\android-28\android.jar"

REM Pick the first installed build-tools folder
for /f "delims=" %%D in ('dir /b /ad /o-n "%ANDROID_HOME%\build-tools"') do (
    set "BUILD_TOOLS=%ANDROID_HOME%\build-tools\%%D"
    goto :found_bt
)
:found_bt

if not exist "%PLATFORM%" (
    echo [ERROR] android-28 platform not found at %PLATFORM%
    echo Install via: sdkmanager "platforms;android-28" "build-tools;34.0.0"
    exit /b 1
)

if not exist "%BUILD_TOOLS%\aapt2.exe" (
    echo [ERROR] Build-Tools not found under %ANDROID_HOME%\build-tools
    exit /b 1
)

set "OUT=%~dp0build_out"
if exist "%OUT%" rmdir /s /q "%OUT%"
mkdir "%OUT%\classes"
mkdir "%OUT%\dex"

echo [1/6] Linking AndroidManifest.xml with aapt2...
"%BUILD_TOOLS%\aapt2.exe" link ^
  -o "%OUT%\unaligned.apk" ^
  --manifest "%~dp0app\src\main\AndroidManifest.xml" ^
  -I "%PLATFORM%" ^
  --min-sdk-version 28 ^
  --target-sdk-version 28 ^
  --version-code 1 ^
  --version-name 1.0 || exit /b 1

echo [2/6] Compiling Java sources...
javac -source 1.8 -target 1.8 -bootclasspath "%PLATFORM%" -d "%OUT%\classes" ^
  "%~dp0app\src\main\java\com\example\wallpaper\WallpaperHelper.java" ^
  "%~dp0app\src\main\java\com\example\wallpaper\WallpaperReceiver.java" || exit /b 1

echo [3/6] Converting bytecode to classes.dex with d8...
call "%BUILD_TOOLS%\d8.bat" --min-api 28 --lib "%PLATFORM%" --output "%OUT%\dex" ^
  "%OUT%\classes\com\example\wallpaper\WallpaperHelper.class" ^
  "%OUT%\classes\com\example\wallpaper\WallpaperHelper$Result.class" ^
  "%OUT%\classes\com\example\wallpaper\WallpaperReceiver.class" || exit /b 1

echo [4/6] Adding classes.dex to APK...
jar uf "%OUT%\unaligned.apk" -C "%OUT%\dex" classes.dex || exit /b 1

echo [5/6] Aligning APK...
"%BUILD_TOOLS%\zipalign.exe" -f -p 4 "%OUT%\unaligned.apk" "%OUT%\aligned.apk" || exit /b 1

echo [6/6] Signing with debug keystore...
set "KS=%USERPROFILE%\.android\debug.keystore"
if not exist "%KS%" (
    keytool -genkeypair -v -keystore "%KS%" -storepass android -alias androiddebugkey -keypass android ^
      -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Android Debug,O=Android,C=US" || exit /b 1
)

call "%BUILD_TOOLS%\apksigner.bat" sign --ks "%KS%" --ks-pass pass:android --key-pass pass:android ^
  --out "%~dp0WallpaperHelper.apk" "%OUT%\aligned.apk" || exit /b 1

echo.
echo [SUCCESS] Built %~dp0WallpaperHelper.apk
echo Copy it next to Windows\BlueStacksAutoWallpaper\BlueStacksAutoWallpaper.csproj to embed in the EXE.
endlocal
