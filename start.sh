#!/bin/bash
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
JAR_FILE="$SCRIPT_DIR/habit-tracker-0.1.0.jar"
JAVAFX_DIR="$SCRIPT_DIR/javafx-sdk-21.0.2"

echo "=== Habit Tracker RPG ==="

if [ ! -f "$JAR_FILE" ]; then
    echo "Error: JAR not found at $JAR_FILE"
    exit 1
fi

if lsof -ti:8080 &> /dev/null; then
    echo "App already running. Opening browser..."
    xdg-open http://localhost:8080 2>/dev/null || echo "Open http://localhost:8080"
    exit 0
fi

echo "Starting application..."
if [ -d "$JAVAFX_DIR" ]; then
    java --module-path "$JAVAFX_DIR/lib" --add-modules javafx.controls,javafx.web -jar "$JAR_FILE" &
else
    java -jar "$JAR_FILE" &
fi

APP_PID=$!
echo "Waiting for server..."
for i in $(seq 1 30); do
    if curl -s http://localhost:8080/login > /dev/null 2>&1; then
        echo "Server ready!"
        xdg-open http://localhost:8080 2>/dev/null || echo "Open http://localhost:8080"
        break
    fi
    sleep 1
done
wait $APP_PID
