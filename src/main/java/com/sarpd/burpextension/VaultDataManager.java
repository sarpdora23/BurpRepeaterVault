package com.sarpd.burpextension;

import burp.api.montoya.MontoyaApi;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class VaultDataManager {
    private final MontoyaApi api;
    private final List<VaultEntry> vaultEntries;
    private String globalNotes;
    private final Gson gson;

    public VaultDataManager(MontoyaApi api) {
        this.api = api;
        this.vaultEntries = new ArrayList<>();
        this.globalNotes = "";
        this.gson = new GsonBuilder().setPrettyPrinting().create();
    }

    public void addEntry(VaultEntry entry) {
        vaultEntries.add(entry);
    }

    public List<VaultEntry> getEntries() {
        return vaultEntries;
    }

    public void removeEntry(VaultEntry entry) {
        vaultEntries.remove(entry);
    }

    public void clearEntries() {
        vaultEntries.clear();
    }

    public String getGlobalNotes() {
        return globalNotes;
    }

    public void setGlobalNotes(String notes) {
        this.globalNotes = notes;
    }

    public void exportToJson(File file) throws IOException {
        ExportData data = new ExportData(globalNotes, vaultEntries);
        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(data, writer);
        }
    }

    public void importFromJson(File file) throws IOException {
        try (FileReader reader = new FileReader(file)) {
            Type type = new TypeToken<ExportData>(){}.getType();
            ExportData data = gson.fromJson(reader, type);
            if (data != null) {
                if (data.globalNotes != null) {
                    this.globalNotes = data.globalNotes;
                }
                if (data.entries != null) {
                    this.vaultEntries.clear();
                    this.vaultEntries.addAll(data.entries);
                }
            }
        }
    }

    private static class ExportData {
        String globalNotes;
        List<VaultEntry> entries;
        ExportData(String globalNotes, List<VaultEntry> entries) {
            this.globalNotes = globalNotes;
            this.entries = entries;
        }
    }
}
