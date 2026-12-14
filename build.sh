#!/bin/sh
set -eu
cd "$(dirname "$0")"
case "$(uname -s)-$(uname -m)" in
  Darwin-arm64) fx=mac-aarch64 ;;
  Darwin-*) fx=mac ;;
  *) fx=linux ;;
esac
mkdir -p build/classes
javac -source 21 -target 21 -encoding UTF-8 --module-path "lib/$fx" --add-modules javafx.controls -d build/classes $(find src -name '*.java')
jar cfm BibliOs.jar MANIFEST.MF -C build/classes . -C resources .
if [ "${1:-}" = test ]; then
    javac -encoding UTF-8 -cp BibliOs.jar -d build tests/TestBorne.java
    java -ea -cp 'build:BibliOs.jar' TestBorne
fi
