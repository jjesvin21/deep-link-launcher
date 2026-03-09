package com.quicklinks.launcher.hotkey;

import com.github.kwhat.jnativehook.GlobalScreen;
import com.github.kwhat.jnativehook.NativeHookException;
import com.github.kwhat.jnativehook.keyboard.NativeKeyEvent;
import com.github.kwhat.jnativehook.keyboard.NativeKeyListener;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Listens for two global hotkeys using JNativeHook:
 * - Alt+Space → reads clipboard and shows the launcher bar
 * - Alt+Shift+S → opens the Settings window
 */
public class HotKeyListener implements NativeKeyListener {

    private final Runnable onLauncherHotkey;
    private final Runnable onSettingsHotkey;
    private volatile String lastClipboardValue = "";

    /** Cooldown to prevent rapid-fire hotkey triggers (milliseconds). */
    private static final long HOTKEY_COOLDOWN_MS = 300;
    private volatile long lastLauncherTriggerTime = 0;

    /**
     * @param onLauncherHotkey callback for Alt+Space (show launcher)
     * @param onSettingsHotkey callback for Alt+Shift+S (open settings)
     */
    public HotKeyListener(Runnable onLauncherHotkey, Runnable onSettingsHotkey) {
        this.onLauncherHotkey = onLauncherHotkey;
        this.onSettingsHotkey = onSettingsHotkey;
    }

    /**
     * Registers this listener with JNativeHook's GlobalScreen.
     * Suppresses the noisy JNativeHook logging to keep the console clean.
     */
    public void register() {
        Logger logger = Logger.getLogger(GlobalScreen.class.getPackage().getName());
        logger.setLevel(Level.WARNING);
        logger.setUseParentHandlers(false);

        try {
            GlobalScreen.registerNativeHook();
            GlobalScreen.addNativeKeyListener(this);
            System.out.println("[HotKeyListener] Registered — Alt+Space: launcher | Alt+Shift+S: settings.");
        } catch (NativeHookException e) {
            System.err.println("[HotKeyListener] Failed to register native hook: " + e.getMessage());
        }
    }

    /**
     * Unregisters the hook cleanly on app shutdown.
     */
    public void unregister() {
        try {
            GlobalScreen.removeNativeKeyListener(this);
            GlobalScreen.unregisterNativeHook();
            System.out.println("[HotKeyListener] Unregistered.");
        } catch (NativeHookException e) {
            System.err.println("[HotKeyListener] Failed to unregister native hook: " + e.getMessage());
        }
    }

    @Override
    public void nativeKeyPressed(NativeKeyEvent e) {
        boolean isAlt = (e.getModifiers() & NativeKeyEvent.ALT_MASK) != 0;
        boolean isShift = (e.getModifiers() & NativeKeyEvent.SHIFT_MASK) != 0;
        int key = e.getKeyCode();

        // Alt+Space → show launcher (with cooldown to prevent duplicate triggers)
        if (isAlt && !isShift && key == NativeKeyEvent.VC_SPACE) {
            long now = System.currentTimeMillis();
            if (now - lastLauncherTriggerTime < HOTKEY_COOLDOWN_MS) {
                System.out.println("[HotKeyListener] Alt+Space ignored (cooldown).");
                return;
            }
            lastLauncherTriggerTime = now;
            lastClipboardValue = readClipboard();
            javafx.application.Platform.runLater(onLauncherHotkey);
        }

        // Alt+Shift+S → open settings
        if (isAlt && isShift && key == NativeKeyEvent.VC_S) {
            javafx.application.Platform.runLater(onSettingsHotkey);
        }
    }

    @Override
    public void nativeKeyReleased(NativeKeyEvent e) {
        /* not used */ }

    @Override
    public void nativeKeyTyped(NativeKeyEvent e) {
        /* not used */ }

    /**
     * Reads the current plain-text content from the system clipboard.
     */
    private String readClipboard() {
        try {
            Object content = Toolkit.getDefaultToolkit()
                    .getSystemClipboard()
                    .getData(DataFlavor.stringFlavor);
            return content != null ? content.toString() : "";
        } catch (Exception e) {
            System.err.println("[HotKeyListener] Could not read clipboard: " + e.getMessage());
            return "";
        }
    }

    /**
     * Returns the last clipboard value captured when the launcher hotkey was
     * pressed.
     */
    public String getLastClipboardValue() {
        return lastClipboardValue;
    }
}
