# Burp Notes & Repeater Vault

A Burp Suite extension written in Java (using the Montoya API) that provides a comprehensive note-taking system and a "Vault" to save and restore HTTP requests and responses from the Repeater and Proxy tools.

## Features
- **Request Vault:** Save important requests and responses directly from Burp Suite (via Right-Click Context Menu) to a persistent custom tab.
- **Note-Taking:** Dedicated text areas for *Global Notes* covering the entire engagement, and *Request-specific Notes* attached to individual requests.
- **Export & Import (JSON):** Export your entire vault and notes to a JSON file. Import them later to automatically restore your saved requests and notes, preserving your workspace across restarts.
- **Send to Repeater:** You can push individual requests or the entire vault back into the native Burp Repeater tabs with a single click.
- **Take Screenshot:** Automatically take and save a clean PNG screenshot of both the Request and Response editors for your reports.
- **Custom Titles:** Assign custom titles to saved requests to easily identify them in the Vault table.

## Installation
1. Build the project using Gradle (see below) or download the pre-compiled `.jar`.
2. Open Burp Suite.
3. Navigate to **Extensions** -> **Add**.
4. Select **Extension type: Java** and choose the `BurpRepeaterVault-1.0-SNAPSHOT.jar` file.

## Building from Source
```bash
gradle jar
```
The compiled fat JAR will be located at `build/libs/BurpRepeaterVault-1.0-SNAPSHOT.jar`.
