@echo off
setlocal

if exist out rmdir /s /q out
mkdir out
if not exist lib mkdir lib

javac -encoding UTF-8 -cp "lib\*" -d out src\main\java\com\mycompany\loansystem\*.java
if errorlevel 1 exit /b %errorlevel%

java -cp "out;lib\*" com.mycompany.loansystem.Main
