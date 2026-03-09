package com.quicklinks.launcher.ui;

import com.quicklinks.launcher.model.LinkEntry;
import com.quicklinks.launcher.service.ConfigService;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.TextFieldTableCell;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;

import java.util.Optional;

/**
 * Controller for the Settings window — manages CRUD operations on URL template
 * entries.
 */
public class SettingsController {

    @FXML
    private TableView<LinkEntry> linksTable;
    @FXML
    private TableColumn<LinkEntry, String> aliasColumn;
    @FXML
    private TableColumn<LinkEntry, String> nameColumn;
    @FXML
    private TableColumn<LinkEntry, String> urlColumn;
    @FXML
    private Label statusLabel;

    private ObservableList<LinkEntry> entries;
    private ConfigService configService;

    @FXML
    public void initialize() {
        configService = new ConfigService();
        entries = FXCollections.observableArrayList(configService.loadLinks());
        linksTable.setItems(entries);
        linksTable.setEditable(true);

        // Set up columns
        aliasColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAlias()));
        nameColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getName()));
        urlColumn.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUrlTemplate()));

        // Inline editing
        aliasColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        aliasColumn.setOnEditCommit(e -> {
            e.getRowValue().setAlias(e.getNewValue());
            setStatus("Edited alias. Click Save to persist.");
        });

        nameColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        nameColumn.setOnEditCommit(e -> {
            e.getRowValue().setName(e.getNewValue());
            setStatus("Edited name. Click Save to persist.");
        });

        urlColumn.setCellFactory(TextFieldTableCell.forTableColumn());
        urlColumn.setOnEditCommit(e -> {
            e.getRowValue().setUrlTemplate(e.getNewValue());
            setStatus("Edited URL. Click Save to persist.");
        });

        setStatus("Ready. Double-click a cell to edit.");
    }

    @FXML
    private void onAdd() {
        Optional<LinkEntry> result = showEntryDialog(null);
        result.ifPresent(entry -> {
            entries.add(entry);
            setStatus("Added '" + entry.getAlias() + "'. Click Save to persist.");
        });
    }

    @FXML
    private void onEdit() {
        LinkEntry selected = linksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus("Select an entry to edit.");
            return;
        }
        Optional<LinkEntry> result = showEntryDialog(selected);
        result.ifPresent(updated -> {
            int idx = entries.indexOf(selected);
            entries.set(idx, updated);
            setStatus("Updated '" + updated.getAlias() + "'. Click Save to persist.");
        });
    }

    @FXML
    private void onDelete() {
        LinkEntry selected = linksTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            setStatus("Select an entry to delete.");
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete '" + selected.getAlias() + "'?", ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirm Delete");
        confirm.setHeaderText(null);
        confirm.showAndWait().ifPresent(btn -> {
            if (btn == ButtonType.YES) {
                entries.remove(selected);
                setStatus("Deleted '" + selected.getAlias() + "'. Click Save to persist.");
            }
        });
    }

    @FXML
    private void onSave() {
        configService.saveLinks(entries);
        setStatus("✅ Saved " + entries.size() + " entries to config.");
    }

    private void setStatus(String message) {
        if (statusLabel != null)
            statusLabel.setText(message);
    }

    /**
     * Shows a dialog for adding or editing a LinkEntry.
     */
    private Optional<LinkEntry> showEntryDialog(LinkEntry existing) {
        Dialog<LinkEntry> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Add Link" : "Edit Link");
        dialog.setHeaderText(null);

        ButtonType saveBtn = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveBtn, ButtonType.CANCEL);

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.setStyle("-fx-padding: 20px;");

        TextField aliasField = new TextField(existing != null ? existing.getAlias() : "");
        aliasField.setPromptText("e.g. eu-k");
        TextField nameField = new TextField(existing != null ? existing.getName() : "");
        nameField.setPromptText("e.g. EU Kibana");
        TextField urlField = new TextField(existing != null ? existing.getUrlTemplate() : "");
        urlField.setPromptText("https://example.com?id={value}");
        urlField.setPrefWidth(400);
        GridPane.setHgrow(urlField, Priority.ALWAYS);

        grid.add(new Label("Alias:"), 0, 0);
        grid.add(aliasField, 1, 0);
        grid.add(new Label("Name:"), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("URL Template:"), 0, 2);
        grid.add(urlField, 1, 2);
        grid.add(new Label("Use {value} as placeholder for clipboard content."), 1, 3);

        dialog.getDialogPane().setContent(grid);

        // Disable save if alias or URL is empty
        dialog.getDialogPane().lookupButton(saveBtn).setDisable(true);
        Runnable validate = () -> {
            boolean disable = aliasField.getText().trim().isEmpty() || urlField.getText().trim().isEmpty();
            dialog.getDialogPane().lookupButton(saveBtn).setDisable(disable);
        };
        aliasField.textProperty().addListener((o, ov, nv) -> validate.run());
        urlField.textProperty().addListener((o, ov, nv) -> validate.run());

        dialog.setResultConverter(btn -> {
            if (btn == saveBtn) {
                LinkEntry entry = existing != null ? existing : new LinkEntry();
                entry.setAlias(aliasField.getText().trim());
                entry.setName(nameField.getText().trim());
                entry.setUrlTemplate(urlField.getText().trim());
                return entry;
            }
            return null;
        });

        return dialog.showAndWait();
    }
}
