#!/bin/bash
echo "╔══════════════════════════════════════╗"
echo "║     HR Manager Pro — Build & Run     ║"
echo "╚══════════════════════════════════════╝"

cd "$(dirname "$0")"
mkdir -p bin

echo "[1/2] Compilation..."
javac -encoding UTF-8 -d bin src/*.java
if [ $? -ne 0 ]; then
    echo "ERREUR : Compilation échouée."
    exit 1
fi

echo "[2/2] Lancement..."
java -Dfile.encoding=UTF-8 -cp bin Main
