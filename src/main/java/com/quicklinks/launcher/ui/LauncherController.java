package com.quicklinks.launcher.ui;

import com.quicklinks.launcher.model.LinkEntry;
import com.quicklinks.launcher.service.ConfigService;
import com.quicklinks.launcher.service.URLService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.stage.Stage;

import java.util.List;

/**
 * Controller for the Raycast-style floating launcher bar.
 * Filters link entries as the user types and launches the URL on Enter.
 */
public class LauncherController {

    @FXML
    private TextField searchField;
    @FXML
    private ListView<LinkEntry> suggestionsView;
    @FXML
    private Label clipboardLabel;
    @FXML
    private Button settingsBtn;

    private ObservableList<LinkEntry> allLinks;
    private FilteredList<LinkEntry> filteredLinks;
    private URLService urlService;
    private ConfigService configService;
    private Stage stage;
    private String clipboardValue = "";
    private Runnable onOpenSettings;
    private boolean launching = false;

    @FXML
    public void initialize() {
        urlService = new URLService();
        configService = new ConfigService();

        allLinks = FXCollections.observableArrayList();
        filteredLinks = new FilteredList<>(allLinks, p -> true);
        suggestionsView.setItems(filteredLinks);

        // Filter as user types
        searchField.textProperty().addListener((obs, oldText, newText) -> {
            String query = newText.trim().toLowerCase();
            if (query.isEmpty()) {
                filteredLinks.setPredicate(p -> true);
            } else {
                filteredLinks.setPredicate(entry -> entry.getAlias().toLowerCase().contains(query) ||
                        entry.getName().toLowerCase().contains(query));
            }
            if (!filteredLinks.isEmpty()) {
                suggestionsView.getSelectionModel().selectFirst();
            }
        });

        // Keyboard handling on the text field
        searchField.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                launchSelected(); // always closes window, even if no match
            } else if (event.getCode() == KeyCode.ESCAPE) {
                closeWindow();
            } else if (event.getCode() == KeyCode.DOWN) {
                suggestionsView.requestFocus();
                suggestionsView.getSelectionModel().selectNext();
            }
        });

        // Keyboard handling on the suggestion list
        suggestionsView.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                launchSelected();
            } else if (event.getCode() == KeyCode.ESCAPE) {
                closeWindow();
            } else if (event.getCode() == KeyCode.UP) {
                if (suggestionsView.getSelectionModel().getSelectedIndex() == 0) {
                    searchField.requestFocus();
                }
            }
        });

        // Double-click on a suggestion
        suggestionsView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                launchSelected();
            }
        });
    }

    /** Opens the Settings window from the ⚙ button in the launcher bar. */
    @FXML
    private void onOpenSettings() {
        closeWindow();
        if (onOpenSettings != null) {
            onOpenSettings.run();
        }
    }

    /**
     * Called by Main each time the launcher is shown.
     * Reloads links, sets clipboard, and focuses the search field.
     */
    public void refresh(String clipboard) {
        this.launching = false; // reset launch guard for new session
        this.clipboardValue = clipboard != null ? clipboard : "";
        List<LinkEntry> links = configService.loadLinks();
        allLinks.setAll(links);
        searchField.clear();
        filteredLinks.setPredicate(p -> true);
        if (!filteredLinks.isEmpty()) {
            suggestionsView.getSelectionModel().selectFirst();
        }
        if (clipboardLabel != null) {
            String preview = clipboardValue.length() > 45
                    ? clipboardValue.substring(0, 45) + "…"
                    : clipboardValue;
            clipboardLabel.setText("📋 " + (preview.isEmpty() ? "(empty clipboard)" : preview));
        }
    }

    private void launchSelected() {
        // Prevent double-launch on rapid Enter presses
        if (launching)
            return;
        launching = true;

        LinkEntry selected = suggestionsView.getSelectionModel().getSelectedItem();
        if (selected == null && !filteredLinks.isEmpty()) {
            selected = filteredLinks.get(0);
        }
        if (selected != null) {
            String finalUrl = urlService.buildURL(selected, clipboardValue);
            System.out.println("[Launcher] Opening: " + finalUrl);
            urlService.openBrowser(finalUrl);
        }
        // Always close the launcher window after pressing Enter, even with no match
        closeWindow();
    }

    private void closeWindow() {
        if (stage != null) {
            stage.hide();
        }
        searchField.clear();
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    /** Inject the callback that opens the Settings window. */
    public void setOnOpenSettings(Runnable callback) {
        this.onOpenSettings = callback;
    }
}
