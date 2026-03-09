package com.quicklinks.launcher.service;

import com.quicklinks.launcher.model.LinkEntry;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;

/**
 * Handles URL template resolution and OS-aware browser launching.
 */
public class URLService {

    private static final String PLACEHOLDER = "{value}";

    /**
     * Replaces {value} in the URL template with the actual clipboard content.
     *
     * @param entry          the link entry containing the URL template
     * @param clipboardValue the string copied from the clipboard
     * @return the final URL string with {value} substituted
     */
    public String buildURL(LinkEntry entry, String clipboardValue) {
        if (entry == null || entry.getUrlTemplate() == null) {
            throw new IllegalArgumentException("LinkEntry or URL template is null");
        }
        String value = (clipboardValue == null) ? "" : clipboardValue.trim();
        return entry.getUrlTemplate().replace(PLACEHOLDER, value);
    }

    /**
     * Opens the given URL in the default system browser.
     * Uses Desktop.browse() on Windows; falls back to xdg-open on Linux.
     *
     * @param url the fully resolved URL to open
     */
    public void openBrowser(String url) {
        String os = System.getProperty("os.name").toLowerCase();
        try {
            if (os.contains("win") && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
            } else if (os.contains("nux") || os.contains("nix")) {
                // Linux fallback using xdg-open
                Runtime.getRuntime().exec(new String[] { "xdg-open", url });
            } else if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
            } else {
                System.err.println("[URLService] Cannot open browser on this OS: " + os);
            }
        } catch (Exception e) {
            System.err.println("[URLService] Failed to open URL: " + url + " — " + e.getMessage());
        }
    }
}
