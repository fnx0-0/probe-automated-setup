/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.model;

import java.util.UUID;

public class Probe {
    private String id = UUID.randomUUID().toString();
    private String probeId;
    private String probeName;
    private String platformUrl;
    private String platformRestUrl;
    private String platformUploadUrl;
    private String platformDownloadUrl;
    private String probePath;
    private boolean _isPlatformUrlUsed = true;

    public Probe(String probeId, String platformUrl) {
        this.probeId = probeId;
        this.platformUrl = platformUrl;
        this.probeName = probeId;
    }

    public Probe(String probeId, String probeName, String platformUrl) {
        this.probeId = probeId;
        this.probeName = probeName;
        this.platformUrl = platformUrl;
    }

    public String toString() {
        return "Probe [id=" + this.getId() + ", probeId=" + this.getProbeId() + ", probeName=" + this.getProbeName() + ", platformUrl=" + this.getPlatformUrl() + ", isPlatformUrlUsed=" + this.isPlatformUrlUsed() + ", platformRestUrl=" + this.getPlatformRestUrl() + ", platformUploadUrl=" + this.getPlatformUploadUrl() + ", platformDownloadUrl=" + this.getPlatformDownloadUrl() + ", probePath=" + this.getProbePath() + "]";
    }

    public String getId() {
        return this.id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getProbeId() {
        return this.probeId;
    }

    public void setProbeId(String probeId) {
        this.probeId = probeId;
    }

    public String getProbeName() {
        return this.probeName;
    }

    public void setProbeName(String probeName) {
        this.probeName = probeName;
    }

    public String getPlatformUrl() {
        String platformUrl = new String(this.platformUrl);
        if (platformUrl.endsWith("/")) {
            platformUrl = platformUrl.substring(0, platformUrl.length() - 1);
        }
        return platformUrl;
    }

    public void setPlatformUrl(String platformUrl) {
        this.platformUrl = platformUrl;
    }

    public String getPlatformRestUrl() {
        if (this._isPlatformUrlUsed) {
            return this.getPlatformUrl() + "//rest";
        }
        return this.platformRestUrl;
    }

    public void setPlatformRestUrl(String platformRestUrl) {
        this.platformRestUrl = platformRestUrl;
    }

    public String getPlatformUploadUrl() {
        if (this._isPlatformUrlUsed) {
            return this.getPlatformUrl() + "//upload";
        }
        return this.platformUploadUrl;
    }

    public void setPlatformUploadUrl(String platformUploadUrl) {
        this.platformUploadUrl = platformUploadUrl;
    }

    public String getPlatformDownloadUrl() {
        if (this._isPlatformUrlUsed) {
            return this.getPlatformUrl() + "//download";
        }
        return this.platformDownloadUrl;
    }

    public void setPlatformDownloadUrl(String platformDownloadUrl) {
        this.platformDownloadUrl = platformDownloadUrl;
    }

    public String getProbePath() {
        return this.probePath;
    }

    public void setProbePath(String probePath) {
        this.probePath = probePath;
    }

    public boolean isPlatformUrlUsed() {
        return this._isPlatformUrlUsed;
    }

    public void setPlatformUrlUsed(boolean isPlatformUrlUsed) {
        this._isPlatformUrlUsed = isPlatformUrlUsed;
    }
}
