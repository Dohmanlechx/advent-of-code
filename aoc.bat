@echo off
rem Builds the runner if needed, then starts it on the build's own JDK (never JAVA_HOME / PATH java).
setlocal
set "ROOT=%~dp0."
call "%ROOT%\gradlew.bat" -q -p "%ROOT%" :runner:installDist 1>&2 || exit /b 1
set /p AOCJAVA=<"%ROOT%\build\aoc-java"
"%AOCJAVA%" --enable-native-access=ALL-UNNAMED -cp "%ROOT%\runner\build\install\runner\lib\*" "-Daoc.root=%ROOT%" aoc.runner.MainKt %*
exit /b %ERRORLEVEL%
