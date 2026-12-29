@echo off
setlocal
set "APP_HOME=%~dp0"
set "WRAPPER_DIR=%APP_HOME%gradle\wrapper"
set "WRAPPER_JAR=%WRAPPER_DIR%\gradle-wrapper.jar"
set "TEMP_JAR=%WRAPPER_JAR%.download"
set "WRAPPER_URL=https://raw.githubusercontent.com/gradle/gradle/v9.6.0/gradle/wrapper/gradle-wrapper.jar"
set "EXPECTED_SHA256=497c8c2a7e5031f6aa847f88104aa80a93532ec32ee17bdb8d1d2f67a194a9c7"

powershell -NoProfile -ExecutionPolicy Bypass -Command "$ErrorActionPreference='Stop'; $jar=$env:WRAPPER_JAR; $temp=$env:TEMP_JAR; $url=$env:WRAPPER_URL; $expected=$env:EXPECTED_SHA256; New-Item -ItemType Directory -Force -Path (Split-Path $jar) | Out-Null; if (Test-Path $jar) { $actual=(Get-FileHash -Algorithm SHA256 -Path $jar).Hash.ToLowerInvariant(); if ($actual -ne $expected) { Remove-Item -Force $jar } }; if (-not (Test-Path $jar)) { Invoke-WebRequest -Uri $url -OutFile $temp; $actual=(Get-FileHash -Algorithm SHA256 -Path $temp).Hash.ToLowerInvariant(); if ($actual -ne $expected) { Remove-Item -Force $temp -ErrorAction SilentlyContinue; throw 'O arquivo baixado não corresponde ao SHA-256 oficial do Gradle.' }; Move-Item -Force $temp $jar }"
if errorlevel 1 exit /b 1

if defined JAVA_HOME (
    set "JAVA_EXE=%JAVA_HOME%\bin\java.exe"
) else (
    set "JAVA_EXE=java.exe"
)

"%JAVA_EXE%" %JAVA_OPTS% %GRADLE_OPTS% -Dorg.gradle.appname=gradlew -classpath "%WRAPPER_JAR%" org.gradle.wrapper.GradleWrapperMain %*
set "EXIT_CODE=%ERRORLEVEL%"
endlocal & exit /b %EXIT_CODE%
