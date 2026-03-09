#!/usr/bin/env bash
set -e

echo "Building Linux Package for Deep Link Launcher..."

# Ensure we have the latest fat JAR
echo "Running Maven package..."
./maven/apache-maven-3.9.6/bin/mvn clean package

# Find the JAR file
JAR_FILE=$(ls target/deep-link-launcher-*.jar | head -n 1)

if [ -z "$JAR_FILE" ]; then
    echo "Error: Could not find the built JAR in the target/ directory!"
    exit 1
fi

echo "Found JAR: $JAR_FILE"
JAR_BASENAME=$(basename "$JAR_FILE")
VERSION=$(echo "$JAR_BASENAME" | sed -e 's/deep-link-launcher-//g' -e 's/\.jar//g')

# Remove old installer outputs if they exist
mkdir -p installers

# Run jpackage to create a Linux .deb or .rpm
# Make sure jpackage is on the PATH (requires JDK 14+)
jpackage \
    --type deb \
    --dest installers \
    --name "deep-link-launcher" \
    --app-version "$VERSION" \
    --input target \
    --main-jar "$JAR_BASENAME" \
    --main-class "com.quicklinks.launcher.Main" \
    --linux-shortcut \
    --java-options "-Djava.awt.headless=false"

echo "Linux package build complete! Check the installers/ directory."
