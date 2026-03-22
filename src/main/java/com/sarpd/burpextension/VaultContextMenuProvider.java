package com.sarpd.burpextension;

import burp.api.montoya.MontoyaApi;
import burp.api.montoya.http.message.HttpRequestResponse;
import burp.api.montoya.ui.contextmenu.ContextMenuEvent;
import burp.api.montoya.ui.contextmenu.ContextMenuItemsProvider;

import javax.swing.JMenuItem;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;

public class VaultContextMenuProvider implements ContextMenuItemsProvider {

    private final MontoyaApi api;
    private final VaultDataManager dataManager;
    private final VaultMainTab vaultTab;

    public VaultContextMenuProvider(MontoyaApi api, VaultDataManager dataManager, VaultMainTab vaultTab) {
        this.api = api;
        this.dataManager = dataManager;
        this.vaultTab = vaultTab;
    }

    @Override
    public List<Component> provideMenuItems(ContextMenuEvent event) {
        List<Component> menuItems = new ArrayList<>();
        
        JMenuItem sendToVaultItem = new JMenuItem("Send to Notes & Vault");
        sendToVaultItem.addActionListener(e -> {
            List<HttpRequestResponse> reqResList = new ArrayList<>();
            
            if (event.messageEditorRequestResponse().isPresent()) {
                reqResList.add(event.messageEditorRequestResponse().get().requestResponse());
            } else {
                reqResList.addAll(event.selectedRequestResponses());
            }

            for (HttpRequestResponse reqRes : reqResList) {
                VaultEntry entry = new VaultEntry();
                if (reqRes.request() != null) {
                    entry.setUrl(reqRes.request().url());
                    entry.setTitle(reqRes.request().path());
                    entry.setMethod(reqRes.request().method());
                    
                    String reqBase64 = api.utilities().base64Utils().encodeToString(reqRes.request().toByteArray());
                    entry.setRequestBase64(reqBase64);
                    
                    if (reqRes.request().httpService() != null) {
                        entry.setHttpServiceHost(reqRes.request().httpService().host());
                        entry.setHttpServicePort(reqRes.request().httpService().port());
                        entry.setHttpServiceSecure(reqRes.request().httpService().secure());
                    }
                }
                if (reqRes.response() != null) {
                    String resBase64 = api.utilities().base64Utils().encodeToString(reqRes.response().toByteArray());
                    entry.setResponseBase64(resBase64);
                }
                
                dataManager.addEntry(entry);
                api.logging().logToOutput("Added entry to Vault: " + entry.getUrl());
            }
            vaultTab.refreshVaultTable();
        });

        menuItems.add(sendToVaultItem);
        return menuItems;
    }
}
