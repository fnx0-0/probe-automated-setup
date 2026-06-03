/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.services;

import com.ikon.probe.task.FileReaderTask;
import javafx.beans.value.ChangeListener;
import javafx.concurrent.ScheduledService;
import javafx.concurrent.Task;

public class LogFileReadingService
extends ScheduledService<Void> {
    private String logFilePath;
    private boolean isAutoRefreshLogs;
    private ChangeListener<String> logsFileChangeListener;

    public LogFileReadingService(String logFilePath, boolean isAutoRefreshLogs, ChangeListener<String> logsFileChangeListener) {
        this.logFilePath = logFilePath;
        this.isAutoRefreshLogs = isAutoRefreshLogs;
        this.logsFileChangeListener = logsFileChangeListener;
    }

    protected Task<Void> createTask() {
        Task<Void> fileReadingTask = new FileReaderTask(this.logFilePath);
        if (this.isAutoRefreshLogs && !this.isRunning()) {
            fileReadingTask.messageProperty().addListener(this.logsFileChangeListener);
            return fileReadingTask;
        }
        return new LogFileReadingService.1(this);
    }
}
