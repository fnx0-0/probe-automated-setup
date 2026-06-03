/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.services;

import com.ikon.probe.model.Probe;
import java.util.List;
import java.util.Map;
import javafx.concurrent.Service;
import javafx.concurrent.Task;

public class ProbeFilesCopyService_bak2
extends Service<Void> {
    private List<Map<String, Object>> zipFilesList;
    private Probe probe;
    private final double totalSizeInBytes;

    public ProbeFilesCopyService_bak2(List<Map<String, Object>> zipFilesList, Probe probe) {
        this.zipFilesList = zipFilesList;
        this.probe = probe;
        this.totalSizeInBytes = zipFilesList.stream().mapToLong(ProbeFilesCopyService_bak2::lambda$new$0).sum();
        System.out.println("totalSizeInBytes: " + this.totalSizeInBytes);
    }

    protected Task<Void> createTask() {
        return new ProbeFilesCopyService_bak2.1(this);
    }
}
