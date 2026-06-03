/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.services;

import com.ikon.probe.model.Probe;
import java.util.List;
import java.util.Map;
import javafx.concurrent.Service;
import javafx.concurrent.Task;

public class ProbeFilesCopyService_bak
extends Service<Void> {
    private List<Map<String, Object>> zipFilesList;
    private Probe probe;
    private double totalSizeInBytes;

    public ProbeFilesCopyService_bak(List<Map<String, Object>> zipFilesList, Probe probe) {
        this.zipFilesList = zipFilesList;
        this.probe = probe;
        this.totalSizeInBytes = zipFilesList.stream().mapToDouble(ProbeFilesCopyService_bak::lambda$new$0).sum();
    }

    protected Task<Void> createTask() {
        return new ProbeFilesCopyService_bak.1(this);
    }
}
