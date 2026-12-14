@echo off
setlocal
cd /d "%~dp0"
if not exist build\classes mkdir build\classes
javac -source 21 -target 21 -encoding UTF-8 --module-path lib\win --add-modules javafx.controls -sourcepath src -implicit:class -d build\classes src\biblios\Main.java src\biblios\ApplicationBorne.java || exit /b 1
jar cfm BibliOs.jar MANIFEST.MF -C build\classes . -C resources . || exit /b 1
javac -encoding UTF-8 -cp BibliOs.jar -d build tests\TestBorne.java || exit /b 1
java -ea -cp "build;BibliOs.jar" TestBorne
