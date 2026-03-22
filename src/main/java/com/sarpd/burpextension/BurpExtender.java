package com.sarpd.burpextension;

import burp.api.montoya.BurpExtension;
import burp.api.montoya.MontoyaApi;

public class BurpExtender implements BurpExtension {
    private MontoyaApi api;
    private VaultMainTab vaultTab;
    private VaultDataManager dataManager;

    @Override
    public void initialize(MontoyaApi api) {
        this.api = api;
        api.extension().setName("Notes & Repeater Vault");

        this.dataManager = new VaultDataManager(api);
        this.vaultTab = new VaultMainTab(api, dataManager);
        
        api.userInterface().registerSuiteTab("Vault", vaultTab.getUiComponent());
        
        VaultContextMenuProvider contextMenuProvider = new VaultContextMenuProvider(api, dataManager, vaultTab);
        api.userInterface().registerContextMenuItemsProvider(contextMenuProvider);
        
        api.logging().logToOutput("Notes & Repeater Vault loaded successfully.");
    }
}
