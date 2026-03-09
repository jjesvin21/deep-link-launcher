#!/usr/bin/env pwsh

$ErrorActionPreference = "Stop"
Write-Host "Building Windows Installer for Deep Link Launcher..."

# Ensure we have the latest fat JAR
Write-Host "Running Maven package..."
& ".\maven\apache-maven-3.9.6\bin\mvn.cmd" clean package

# Locate jpackage
$jpackagePath = "C:\Program Files\Java\jdk-22\bin\jpackage.exe"
if (-not (Test-Path $jpackagePath)) {
    Write-Error "Could not find jpackage.exe at $jpackagePath. Please update the script to match your JDK path."
    exit 1
}

# Find the JAR file
$jarFile = Get-ChildItem -Path "target" -Filter "deep-link-launcher-*.jar" | Select-Object -First 1

if (-not $jarFile) {
    Write-Error "Could not find the built JAR in the target/ directory!"
    exit 1
}

Write-Host "Found JAR: $($jarFile.Name)"

# Remove old installer outputs if they exist
if (Test-Path "installers") {
    Remove-Item -Recurse -Force "installers"
}
New-Item -ItemType Directory -Force -Path "installers" | Out-Null

$version = $jarFile.Name -replace 'deep-link-launcher-', '' -replace '\.jar', ''

# Create a simple output distribution
Write-Host "Creating portable distribution..."
$distDir = "installers/deep-link-launcher-portable"
New-Item -ItemType Directory -Force -Path $distDir | Out-Null
Copy-Item $jarFile.FullName -Destination $distDir

# Create a launch script
$batContent = @"
@echo off
start javaw -jar $($jarFile.Name)
"@
Set-Content -Path "$distDir/launch.bat" -Value $batContent

# Zip it up
Write-Host "Zipping the portable distribution..."
Compress-Archive -Path $distDir -DestinationPath "installers/deep-link-launcher-windows-portable.zip" -Force
Remove-Item -Recurse -Force $distDir

Write-Host "Windows Portable build complete! Check the installers/ directory."
