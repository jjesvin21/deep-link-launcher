package com.quicklinks.launcher;

import com.quicklinks.launcher.hotkey.HotKeyListener;
import com.quicklinks.launcher.ui.LauncherController;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Rectangle2D;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import javax.imageio.ImageIO;
import javax.swing.SwingUtilities;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.net.URL;

/**
 * Main entry point for the Deep Link Launcher application.
 *
 * Lifecycle:
 * 1. System tray icon is created with "Settings" and "Quit" menu items.
 * 2. HotKeyListener is registered (Alt+Space).
 * 3. On Alt+Space: reads clipboard → shows the floating Launcher window.
 * 4. Settings window opens from the tray icon right-click menu.
 */
public class Main extends Application {

    private Stage launcherStage;
    private Stage settingsStage;
    private HotKeyListener hotKeyListener;

    public static void main(String[] args) {
        // CRITICAL: must be false so AWT (SystemTray, Clipboard) works alongside JavaFX
        System.setProperty("java.awt.headless", "false");
        // Allow JavaFX to keep running even when all windows are hidden
        Platform.setImplicitExit(false);
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) throws Exception {
        try {
            // Hide the default blank primary stage
            primaryStage.hide();

            // Build the two windows
            buildLauncherStage();
            buildSettingsStage();

            // Set up System Tray
            if (!SystemTray.isSupported()) {
                System.err.println("[Main] SystemTray not supported; running without tray icon.");
            } else {
                setupSystemTray();
            }

            // Wire the global hotkey → show launcher
            hotKeyListener = new HotKeyListener(
                    () -> showLauncher(), // Alt+Space → launcher
                    () -> showSettings() // Alt+Shift+S → settings
            );
            hotKeyListener.register();

            System.out.println("[Main] Deep Link Launcher is running. Press Alt+Space to activate.");

            // Always show Settings on startup so user can manage their links
            Platform.runLater(() -> {
                settingsStage.show();
                settingsStage.toFront();
            });
        } catch (Exception e) {
            System.err.println("[Main] STARTUP FAILED: " + e.getMessage());
            e.printStackTrace(System.err);
            throw e;
        }
    }

    // -------------------------------------------------------------------------
    // Launcher window
    // -------------------------------------------------------------------------

    private void buildLauncherStage() throws Exception {
        URL fxmlUrl = findResource("/com/quicklinks/launcher/launcher.fxml");
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();
        LauncherController controller = loader.getController();

        launcherStage = new Stage(StageStyle.TRANSPARENT);
        launcherStage.setAlwaysOnTop(true);
        launcherStage.setTitle("Deep Link Launcher");

        Scene scene = new Scene(root);
        scene.setFill(javafx.scene.paint.Color.TRANSPARENT);
        launcherStage.setScene(scene);
        launcherStage.setWidth(580);

        controller.setStage(launcherStage);
        controller.setOnOpenSettings(this::showSettings);

        // Store controller reference for refresh calls
        launcherStage.getProperties().put("controller", controller);

        // Close on focus lost
        launcherStage.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
            if (!isFocused)
                launcherStage.hide();
        });
    }

    private void showLauncher() {
        // IDEMPOTENCY FIX: If it's already visible, do absolutely nothing.
        // This prevents the window from flickering, stealing focus repeatedly,
        // or re-triggering events if the user holds or explicitly mashes Alt+Space.
        if (launcherStage != null && launcherStage.isShowing()) {
            return;
        }

        String clipboard = hotKeyListener.getLastClipboardValue();

        // Refresh the list and set clipboard value
        LauncherController controller = (LauncherController) launcherStage.getProperties().get("controller");
        if (controller != null)
            controller.refresh(clipboard);

        // Center on screen
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        launcherStage.setX((screen.getWidth() - launcherStage.getWidth()) / 2);
        launcherStage.setY(screen.getHeight() * 0.28);

        launcherStage.show();
        launcherStage.toFront();
        launcherStage.requestFocus();
    }

    // -------------------------------------------------------------------------
    // Settings window
    // -------------------------------------------------------------------------

    private void buildSettingsStage() throws Exception {
        URL fxmlUrl = findResource("/com/quicklinks/launcher/settings.fxml");
        FXMLLoader loader = new FXMLLoader(fxmlUrl);
        Parent root = loader.load();

        settingsStage = new Stage();
        settingsStage.setTitle("Deep Link Launcher — Settings");
        settingsStage.setScene(new Scene(root));
        settingsStage.setResizable(true);
        settingsStage.setMinWidth(600);
        settingsStage.setMinHeight(400);
    }

    /**
     * Resolves a classpath resource using multiple strategies:
     * 1. Class.getResource() (works in IDE)
     * 2. Context class loader (works in Maven plugin)
     * 3. System class loader (last resort)
     */
    private URL findResource(String path) {
        URL url = getClass().getResource(path);
        if (url == null) {
            url = Thread.currentThread().getContextClassLoader().getResource(
                    path.startsWith("/") ? path.substring(1) : path);
        }
        if (url == null) {
            url = ClassLoader.getSystemResource(
                    path.startsWith("/") ? path.substring(1) : path);
        }
        if (url == null) {
            throw new RuntimeException("[Main] Cannot find classpath resource: " + path +
                    ". Make sure 'mvn compile' has been run (target/classes must exist).");
        }
        System.out.println("[Main] Loaded resource: " + url);
        return url;
    }

    private void showSettings() {
        Platform.runLater(() -> {
            settingsStage.show();
            settingsStage.toFront();
        });
    }

    // -------------------------------------------------------------------------
    // System Tray
    // -------------------------------------------------------------------------

    private void setupSystemTray() throws Exception {
        // Use AWT on a dedicated thread to avoid EDT/JavaFX thread conflicts
        SwingUtilities.invokeLater(() -> {
            try {
                SystemTray tray = SystemTray.getSystemTray();
                Image icon = loadTrayIcon();

                PopupMenu popup = new PopupMenu();

                MenuItem settingsItem = new MenuItem("⚙ Settings");
                settingsItem.addActionListener(e -> showSettings());

                MenuItem quitItem = new MenuItem("✕ Quit");
                quitItem.addActionListener(e -> quitApp());

                popup.add(settingsItem);
                popup.addSeparator();
                popup.add(quitItem);

                TrayIcon trayIcon = new TrayIcon(icon, "Deep Link Launcher", popup);
                trayIcon.setImageAutoSize(true);
                trayIcon.addActionListener(e -> showSettings()); // double-click

                tray.add(trayIcon);
                System.out.println("[Main] System tray icon added.");
            } catch (AWTException e) {
                System.err.println("[Main] Failed to add tray icon: " + e.getMessage());
            }
        });
    }

    private Image loadTrayIcon() {
        try {
            URL iconUrl = getClass().getResource("/com/quicklinks/launcher/tray-icon.png");
            if (iconUrl != null) {
                return ImageIO.read(iconUrl);
            }
        } catch (Exception e) {
            System.err.println("[Main] Could not load tray icon, using fallback.");
        }
        // Programmatic fallback: draw a purple "⚡" on a 32x32 canvas
        BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = img.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setColor(new Color(124, 58, 237));
        g.fillRoundRect(0, 0, 32, 32, 10, 10);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Dialog", Font.BOLD, 18));
        g.drawString("⚡", 6, 24);
        g.dispose();
        return img;
    }

    private void quitApp() {
        if (hotKeyListener != null)
            hotKeyListener.unregister();
        Platform.exit();
        System.exit(0);
    }

    @Override
    public void stop() {
        quitApp();
    }
}
