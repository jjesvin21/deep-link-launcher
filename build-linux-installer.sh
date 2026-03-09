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

# Create a simple output distribution
echo "Creating portable distribution..."
DIST_DIR="installers/deep-link-launcher-portable-linux"
mkdir -p "$DIST_DIR"
cp "$JAR_FILE" "$DIST_DIR/"

# Create a bash launch script
cat << 'EOF' > "$DIST_DIR/launch.sh"
#!/usr/bin/env bash
SCRIPT_DIR="$(dirname "$(readlink -f "$0")")"
JAR_FILE=$(ls "$SCRIPT_DIR"/deep-link-launcher-*.jar | head -n 1)
java -jar "$JAR_FILE"
EOF

chmod +x "$DIST_DIR/launch.sh"

# Zip it up
echo "Zipping the portable distribution..."
cd installers || exit 1
# Ensure zip is available in WSL/Git Bash environment
if command -v zip &> /dev/null; then
    zip -r "deep-link-launcher-linux-portable.zip" "deep-link-launcher-portable-linux"
else
    # Fallback to tar.gz if zip isn't installed
    tar -czvf "deep-link-launcher-linux-portable.tar.gz" "deep-link-launcher-portable-linux"
fi
rm -rf "deep-link-launcher-portable-linux"
cd ..

echo "Linux Portable build complete! Check the installers/ directory."
