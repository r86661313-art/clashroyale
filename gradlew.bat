@rem Gradle wrapper script (minimal)
@if "%DEBUG%"=="" @echo off
setlocal
if defined GRADLE_OPTS goto haveOpts
set GRADLE_OPTS=
:haveOpts
gradle %*
