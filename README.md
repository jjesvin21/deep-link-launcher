# Deep Link Launcher

A lightning-fast, Raycast-style floating launcher for managing and triggering Deep Links. 

The Deep Link Launcher sits quietly in your system tray and waits for you to summon it. It reads your clipboard automatically, injecting the copied value into customizable URL templates. Perfect for quickly opening tickets, user profiles, or specific search queries without touching your mouse.

## Features

- **Global Hotkey:** Press `Alt + Space` anytime to summon the floating launcher.
- **Smart Clipboard Injection:** Automatically reads your clipboard text and drops it into `{value}` placeholders in your URL templates.
- **Lightning Fast Search:** Instantly filter through your link aliases using fuzzy search.
- **Settings Dashboard:** Manage, edit, and categorize your shortcuts (`Alt + Shift + S` or via the System Tray).
- **Silent Background Operation:** Minimizes to the system tray, consuming minimal resources.

## Screenshots

| Launcher View | Settings Dashboard |
|---|---|
| ![Launcher View](docs/launcher.png) | ![Settings View](docs/settings.png) |

*(Note: Please place the screenshots provided in the `docs/` folder as `launcher.png` and `settings.png`)*

## Installation

### Windows

1. Download the latest `deep-link-launcher-windows-portable.zip` from the [Releases](#) tab.
2. Extract the `.zip` file into a directory of your choice (e.g., `C:\tools\deep-link-launcher`).
3. Double-click `launch.bat` inside the folder to start the app.
4. *Tip:* Right-click `launch.bat` and select **Send to > Desktop (create shortcut)** for easy access.

### Linux

Linux portable packages (`.tar.gz` or `.zip`) are available.
1. Download `deep-link-launcher-linux-portable.tar.gz` from the [Releases](#) tab.
2. Extract the archive into your preferred directory (e.g., `~/tools/deep-link-launcher`).
3. Run the launch script from your terminal: `./launch.sh`
4. *Tip:* You can create a `.desktop` entry pointing to `launch.sh` to add the app to your system menu.

### Build from Source

**Requirements:**
- Java 17+ (JDK)
- Maven

```bash
# Clone the repository
git clone https://github.com/yourusername/deep-link-launcher.git
cd deep-link-launcher

# Build the fat jar
mvn clean package

# Run locally
mvn javafx:run
```

## Creating Installers Locally

We use `jpackage` (included in JDK 14+) to bundle the Java runtime and application into native installers. First, ensure you have run `mvn clean package`.

**Windows (PowerShell):**
```powershell
.\build-windows-installer.ps1
```

**Linux (Bash):**
```bash
./build-linux-installer.sh
```
*(Note: To build Linux installers, you must run the build script on a Linux machine or WSL).*

## Usage

1. **Add a Link**: Open the settings (`Alt + Shift + S`) and add a new template. 
   - *Example:* Alias: `yt`, Template: `https://www.youtube.com/results?search_query={value}`
2. **Copy Text**: Highlight and copy some text from any app.
3. **Launch**: Press `Alt + Space`, type `yt`, and hit `Enter`. The browser will open YouTube directly searching for your copied text!

## License

MIT License. Feel free to fork and customize!
