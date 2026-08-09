#!/bin/bash
SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
JAR_FILE="$SCRIPT_DIR/habit-tracker-0.1.0.jar"

echo "=== Habit Tracker RPG ==="

if [ ! -f "$JAR_FILE" ]; then
    echo "Error: JAR not found at $JAR_FILE"
    exit 1
fi

# If already running, just open browser
if lsof -ti:8080 &> /dev/null; then
    echo "App already running. Opening browser..."
    xdg-open http://localhost:8080
    exit 0
fi

echo "Starting application..."
java -jar "$JAR_FILE" &
APP_PID=$!

echo "Waiting for server..."
for i in $(seq 1 30); do
    if curl -s http://localhost:8080/login > /dev/null 2>&1; then
        echo "Server ready! Opening browser..."
        xdg-open http://localhost:8080 &
        break
    fi
    sleep 1
done

# Keep script alive while app runs
wait $APP_PID
