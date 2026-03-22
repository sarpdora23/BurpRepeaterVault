package com.sarpd.burpextension;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.core.ByteArray;
import burp.api.montoya.http.HttpService;
import burp.api.montoya.http.message.requests.HttpRequest;
import burp.api.montoya.http.message.responses.HttpResponse;
import burp.api.montoya.ui.editor.HttpRequestEditor;
import burp.api.montoya.ui.editor.HttpResponseEditor;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

public class VaultMainTab {
    private final MontoyaApi api;
    private final VaultDataManager dataManager;
    private JPanel mainPanel;
    private JTable requestsTable;
    private DefaultTableModel tableModel;
    
    private HttpRequestEditor requestEditor;
    private HttpResponseEditor responseEditor;
    private JSplitPane editorsSplitPane;
    
    private JTextArea globalNotesArea;
    private JTextArea specificNotesArea;
    
    private JTextField titleField;
    private int selectedEntryIndex = -1;

    public VaultMainTab(MontoyaApi api, VaultDataManager dataManager) {
        this.api = api;
        this.dataManager = dataManager;
        initComponents();
    }

    public Component getUiComponent() {
        return mainPanel;
    }

    private void initComponents() {
        mainPanel = new JPanel(new BorderLayout());

        // Top Buttons Panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnExport = new JButton("Export to JSON");
        JButton btnImport = new JButton("Import JSON");
        JButton btnSendToRepeater = new JButton("Send Selected to Repeater");
        JButton btnSendAll = new JButton("Send All to Repeater");
        JButton btnDelete = new JButton("Delete Selected");
        JButton btnScreenshot = new JButton("Take Screenshot (Req/Res)");
        JButton btnSaveEdits = new JButton("Save Notes & Edits");

        topPanel.add(btnExport);
        topPanel.add(btnImport);
        topPanel.add(btnSendToRepeater);
        topPanel.add(btnSendAll);
        topPanel.add(btnDelete);
        topPanel.add(btnScreenshot);
        topPanel.add(btnSaveEdits);

        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Sub main layout (Left: Table & Global Notes, Right: Editors & Specific Notes)
        JSplitPane mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT);
        mainSplit.setResizeWeight(0.3);

        // LEFT PANEL
        JPanel leftPanel = new JPanel(new BorderLayout());
        
        tableModel = new DefaultTableModel(new String[]{"Row", "Title", "Method", "URL"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        requestsTable = new JTable(tableModel);
        leftPanel.add(new JScrollPane(requestsTable), BorderLayout.CENTER);

        JPanel globalNotesPanel = new JPanel(new BorderLayout());
        globalNotesPanel.setBorder(BorderFactory.createTitledBorder("Global Notes"));
        globalNotesArea = new JTextArea(10, 20);
        globalNotesPanel.add(new JScrollPane(globalNotesArea), BorderLayout.CENTER);
        JButton btnSaveGlobalNotes = new JButton("Save Global Notes");
        globalNotesPanel.add(btnSaveGlobalNotes, BorderLayout.SOUTH);
        leftPanel.add(globalNotesPanel, BorderLayout.SOUTH);

        mainSplit.setLeftComponent(leftPanel);

        // RIGHT PANEL
        JPanel rightPanel = new JPanel(new BorderLayout());
        
        requestEditor = api.userInterface().createHttpRequestEditor();
        responseEditor = api.userInterface().createHttpResponseEditor();
        editorsSplitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, requestEditor.uiComponent(), responseEditor.uiComponent());
        editorsSplitPane.setResizeWeight(0.5);
        rightPanel.add(editorsSplitPane, BorderLayout.CENTER);

        JPanel specificNotesPanel = new JPanel(new BorderLayout());
        specificNotesPanel.setBorder(BorderFactory.createTitledBorder("Request Details & Notes"));
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.add(new JLabel(" Title: "), BorderLayout.WEST);
        titleField = new JTextField();
        titlePanel.add(titleField, BorderLayout.CENTER);
        specificNotesPanel.add(titlePanel, BorderLayout.NORTH);
        
        specificNotesArea = new JTextArea(5, 20);
        specificNotesPanel.add(new JScrollPane(specificNotesArea), BorderLayout.CENTER);
        rightPanel.add(specificNotesPanel, BorderLayout.SOUTH);

        mainSplit.setRightComponent(rightPanel);

        mainPanel.add(mainSplit, BorderLayout.CENTER);

        // EVENT LISTENERS
        requestsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                loadSelectedEntry();
            }
        });

        btnSaveGlobalNotes.addActionListener(e -> {
            dataManager.setGlobalNotes(globalNotesArea.getText());
            JOptionPane.showMessageDialog(mainPanel, "Global Notes Saved!");
        });

        btnSaveEdits.addActionListener(e -> saveCurrentEdits());

        btnDelete.addActionListener(e -> {
            if (selectedEntryIndex >= 0 && selectedEntryIndex < dataManager.getEntries().size()) {
                dataManager.getEntries().remove(selectedEntryIndex);
                refreshVaultTable();
                clearEditors();
            }
        });

        btnSendToRepeater.addActionListener(e -> {
            if (selectedEntryIndex >= 0 && selectedEntryIndex < dataManager.getEntries().size()) {
                sendToRepeater(dataManager.getEntries().get(selectedEntryIndex));
            }
        });

        btnSendAll.addActionListener(e -> {
            for (VaultEntry entry : dataManager.getEntries()) {
                sendToRepeater(entry);
            }
            JOptionPane.showMessageDialog(mainPanel, "All Requests Sent to Repeater!");
        });

        btnExport.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("JSON Files", "json"));
            if (chooser.showSaveDialog(mainPanel) == JFileChooser.APPROVE_OPTION) {
                try {
                    dataManager.setGlobalNotes(globalNotesArea.getText());
                    dataManager.exportToJson(chooser.getSelectedFile());
                    JOptionPane.showMessageDialog(mainPanel, "Exported Successfully");
                } catch (Exception ex) {
                    api.logging().logToError("Export Error: " + ex.getMessage());
                }
            }
        });

        btnImport.addActionListener(e -> {
            JFileChooser chooser = new JFileChooser();
            chooser.setFileFilter(new FileNameExtensionFilter("JSON Files", "json"));
            if (chooser.showOpenDialog(mainPanel) == JFileChooser.APPROVE_OPTION) {
                try {
                    dataManager.importFromJson(chooser.getSelectedFile());
                    globalNotesArea.setText(dataManager.getGlobalNotes());
                    refreshVaultTable();
                } catch (Exception ex) {
                    api.logging().logToError("Import Error: " + ex.getMessage());
                }
            }
        });

        btnScreenshot.addActionListener(e -> takeScreenshot());
    }

    public void refreshVaultTable() {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            for (int i = 0; i < dataManager.getEntries().size(); i++) {
                VaultEntry entry = dataManager.getEntries().get(i);
                tableModel.addRow(new Object[]{i + 1, entry.getTitle(), entry.getMethod(), entry.getUrl()});
            }
            if (selectedEntryIndex >= 0 && selectedEntryIndex < dataManager.getEntries().size()) {
                requestsTable.setRowSelectionInterval(selectedEntryIndex, selectedEntryIndex);
            }
        });
    }

    private void loadSelectedEntry() {
        int selectedRow = requestsTable.getSelectedRow();
        if (selectedRow >= 0 && selectedRow < dataManager.getEntries().size()) {
            selectedEntryIndex = selectedRow;
            VaultEntry entry = dataManager.getEntries().get(selectedRow);
            
            titleField.setText(entry.getTitle());
            specificNotesArea.setText(entry.getNotes());

            if (entry.getRequestBase64() != null) {
                byte[] decoded = api.utilities().base64Utils().decode(entry.getRequestBase64()).getBytes();
                
                HttpService service = null;
                if (entry.getHttpServiceHost() != null && !entry.getHttpServiceHost().isEmpty()) {
                    service = HttpService.httpService(entry.getHttpServiceHost(), entry.getHttpServicePort(), entry.isHttpServiceSecure());
                }
                
                if (service != null) {
                    requestEditor.setRequest(HttpRequest.httpRequest(service, ByteArray.byteArray(decoded)));
                } else {
                    requestEditor.setRequest(HttpRequest.httpRequest(ByteArray.byteArray(decoded)));
                }
            } else {
                requestEditor.setRequest(HttpRequest.httpRequest(""));
            }

            if (entry.getResponseBase64() != null) {
                byte[] decoded = api.utilities().base64Utils().decode(entry.getResponseBase64()).getBytes();
                responseEditor.setResponse(HttpResponse.httpResponse(ByteArray.byteArray(decoded)));
            } else {
                responseEditor.setResponse(HttpResponse.httpResponse(""));
            }
        }
    }

    private void saveCurrentEdits() {
        if (selectedEntryIndex >= 0 && selectedEntryIndex < dataManager.getEntries().size()) {
            VaultEntry entry = dataManager.getEntries().get(selectedEntryIndex);
            entry.setTitle(titleField.getText());
            entry.setNotes(specificNotesArea.getText());
            
            HttpRequest req = requestEditor.getRequest();
            if (req != null) {
                entry.setRequestBase64(api.utilities().base64Utils().encodeToString(req.toByteArray()));
                if (req.httpService() != null) {
                    entry.setHttpServiceHost(req.httpService().host());
                    entry.setHttpServicePort(req.httpService().port());
                    entry.setHttpServiceSecure(req.httpService().secure());
                }
            }
            
            HttpResponse res = responseEditor.getResponse();
            if (res != null) {
                entry.setResponseBase64(api.utilities().base64Utils().encodeToString(res.toByteArray()));
            }
            refreshVaultTable();
            api.logging().logToOutput("Edits saved for Vault Entry Row: " + (selectedEntryIndex + 1));
            JOptionPane.showMessageDialog(mainPanel, "Notes & Edits Saved!");
        }
    }

    private void clearEditors() {
        requestEditor.setRequest(HttpRequest.httpRequest(""));
        responseEditor.setResponse(HttpResponse.httpResponse(""));
        titleField.setText("");
        specificNotesArea.setText("");
        selectedEntryIndex = -1;
    }

    private void sendToRepeater(VaultEntry entry) {
        if (entry.getRequestBase64() != null) {
            byte[] decoded = api.utilities().base64Utils().decode(entry.getRequestBase64()).getBytes();
            HttpService service = null;
            if (entry.getHttpServiceHost() != null && !entry.getHttpServiceHost().isEmpty()) {
                service = HttpService.httpService(entry.getHttpServiceHost(), entry.getHttpServicePort(), entry.isHttpServiceSecure());
            }
            
            HttpRequest req = (service != null) ? HttpRequest.httpRequest(service, ByteArray.byteArray(decoded)) : HttpRequest.httpRequest(ByteArray.byteArray(decoded));
            api.repeater().sendToRepeater(req, "Vault-" + entry.getId().substring(0,4));
        }
    }

    private void takeScreenshot() {
        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("PNG Images", "png"));
        if (chooser.showSaveDialog(mainPanel) == JFileChooser.APPROVE_OPTION) {
            File target = chooser.getSelectedFile();
            if (!target.getName().toLowerCase().endsWith(".png")) {
                target = new File(target.getParentFile(), target.getName() + ".png");
            }
            try {
                // Screenshot the SplitPane representing request and response editors
                Component c = editorsSplitPane;
                BufferedImage image = new BufferedImage(c.getWidth(), c.getHeight(), BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = image.createGraphics();
                c.paint(g);
                g.dispose();
                ImageIO.write(image, "png", target);
                JOptionPane.showMessageDialog(mainPanel, "Screenshot saved!");
            } catch (Exception ex) {
                api.logging().logToError("Screenshot Error: " + ex.getMessage());
            }
        }
    }
}
