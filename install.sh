#!/bin/bash
# Habit Tracker RPG - Installer

INSTALL_DIR="/opt/habit-rpg"
DESKTOP_FILE="habit-rpg.desktop"

echo "=== Habit Tracker RPG - Installer ==="
echo ""

if [ "$EUID" -ne 0 ]; then
    echo "Error: Run as root (sudo ./install.sh)"
    exit 1
fi

if ! command -v java &> /dev/null; then
    echo "Error: Java 21+ not found."
    exit 1
fi

echo "1. Building application..."
./mvnw clean package -DskipTests -q 2>&1
if [ $? -ne 0 ]; then
    echo "Build failed!"
    exit 1
fi

echo "2. Creating installation directory..."
mkdir -p "$INSTALL_DIR"

echo "3. copying files..."
cp target/habit-tracker-0.1.0.jar "$INSTALL_DIR/"
cp start.sh "$INSTALL_DIR/"
cp icon.png "$INSTALL_DIR/" 2>/dev/null || true
chmod +x "$INSTALL_DIR/start.sh"

JAVAFX_HOME="/home/bobi/javafx-sdk/javafx-sdk-21.0.2"
if [ -d "$JAVAFX_HOME" ]; then
    cp -r "$JAVAFX_HOME" "$INSTALL_DIR/"
fi

echo "4. Installing desktop shortcut..."
cp "$DESKTOP_FILE" /usr/share/applications/
chmod +x /usr/share/applications/"$DESKTOP_FILE"

if [ -d "$HOME/Desktop" ]; then
    cp "$DESKTOP_FILE" "$HOME/Desktop/"
    chmod +x "$HOME/Desktop/$DESKTOP_FILE"
fi

echo "5. Creating symlink..."
ln -sf "$INSTALL_DIR/start.sh" /usr/local/bin/habit-rpg

echo ""
echo "=== Installation Complete ==="
echo "Run: habit-rpg"
