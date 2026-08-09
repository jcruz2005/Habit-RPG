#!/bin/bash
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
JAR_FILE="$SCRIPT_DIR/habit-tracker-0.1.0.jar"
JAVAFX_DIR="$SCRIPT_DIR/javafx-sdk-21.0.2"

echo "=== Habit Tracker RPG ==="

if [ ! -f "$JAR_FILE" ]; then
    echo "Error: JAR not found at $JAR_FILE"
    exit 1
fi

# If already running, just open browser
if lsof -ti:8080 &> /dev/null; then
    echo "App already running at http://localhost:8080"
    exit 0
fi

echo "Starting application..."
if [ -d "$JAVAFX_DIR" ]; then
    exec java \
      --module-path "$JAVAFX_DIR/lib" \
      --add-modules javafx.controls,javafx.web \
      -jar "$JAR_FILE"
else
    exec java -jar "$JAR_FILE"
fi
