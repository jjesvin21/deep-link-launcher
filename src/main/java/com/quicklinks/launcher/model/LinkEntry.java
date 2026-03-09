package com.quicklinks.launcher.model;

import java.util.UUID;

/**
 * Represents a single URL template entry with an alias.
 * Example: alias="eu-k", urlTemplate="https://eu.kibana.verteil.com?transactionid={value}"
 */
public class LinkEntry {

    private String id;
    private String alias;
    private String name;
    private String urlTemplate;

    // No-arg constructor required by Jackson
    public LinkEntry() {
        this.id = UUID.randomUUID().toString();
    }

    public LinkEntry(String alias, String name, String urlTemplate) {
        this.id = UUID.randomUUID().toString();
        this.alias = alias;
        this.name = name;
        this.urlTemplate = urlTemplate;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getUrlTemplate() { return urlTemplate; }
    public void setUrlTemplate(String urlTemplate) { this.urlTemplate = urlTemplate; }

    @Override
    public String toString() {
        return alias + " — " + name;
    }
}
