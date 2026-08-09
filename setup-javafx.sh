#!/bin/bash
echo "=== Downloading JavaFX SDK ==="
mkdir -p /home/bobi/javafx-sdk
cd /home/bobi/javafx-sdk
if [ ! -f "javafx-sdk-21.0.2/lib/javafx.web.jar" ]; then
    curl -sL "https://download2.gluonhq.com/openjfx/21.0.2/openjfx-21.0.2_linux-x64_bin-sdk.zip" -o javafx-sdk.zip
    unzip -q javafx-sdk.zip
    echo "JavaFX SDK downloaded!"
else
    echo "JavaFX SDK already installed."
fi
