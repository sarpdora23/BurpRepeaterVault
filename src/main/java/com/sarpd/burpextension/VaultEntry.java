package com.sarpd.burpextension;

import java.util.UUID;

public class VaultEntry {
    private String id;
    private String title;
    private String url;
    private String method;
    private String requestBase64;
    private String responseBase64;
    private String httpServiceHost;
    private int httpServicePort;
    private boolean httpServiceSecure;
    private String notes;
    private long timestamp;

    public VaultEntry() {
        this.title = "New Request";
        this.id = UUID.randomUUID().toString();
        this.timestamp = System.currentTimeMillis();
        this.notes = "";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public String getRequestBase64() { return requestBase64; }
    public void setRequestBase64(String requestBase64) { this.requestBase64 = requestBase64; }
    public String getResponseBase64() { return responseBase64; }
    public void setResponseBase64(String responseBase64) { this.responseBase64 = responseBase64; }
    public String getHttpServiceHost() { return httpServiceHost; }
    public void setHttpServiceHost(String httpServiceHost) { this.httpServiceHost = httpServiceHost; }
    public int getHttpServicePort() { return httpServicePort; }
    public void setHttpServicePort(int httpServicePort) { this.httpServicePort = httpServicePort; }
    public boolean isHttpServiceSecure() { return httpServiceSecure; }
    public void setHttpServiceSecure(boolean httpServiceSecure) { this.httpServiceSecure = httpServiceSecure; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
