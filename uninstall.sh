#!/bin/bash
echo "=== Habit Tracker RPG - Uninstaller ==="
if [ "$EUID" -ne 0 ]; then echo "Run as root (sudo ./uninstall.sh)"; exit 1; fi
pkill -f "habit-tracker-0.1.0.jar" 2>/dev/null
rm -rf /opt/habit-rpg
rm -f /usr/share/applications/habit-rpg.desktop
rm -f "$HOME/Desktop/habit-rpg.desktop" 2>/dev/null
rm -f /usr/local/bin/habit-rpg
echo "=== Uninstall Complete ==="
