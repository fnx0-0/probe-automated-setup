package com.ikon.probe.services;

import com.ikon.probe.task.FileReaderTask;
import javafx.beans.value.ChangeListener;
import javafx.concurrent.ScheduledService;
import javafx.concurrent.Task;

public class LogFileReadingService extends ScheduledService<Void> {

    private final String logFilePath;
    private final boolean isAutoRefreshLogs;
    private final ChangeListener<String> logsFileChangeListener;

    public LogFileReadingService(String logFilePath, boolean isAutoRefreshLogs, ChangeListener<String> logsFileChangeListener) {
        this.logFilePath = logFilePath;
        this.isAutoRefreshLogs = isAutoRefreshLogs;
        this.logsFileChangeListener = logsFileChangeListener;
    }

    @Override
    protected Task<Void> createTask() {
        Task<Void> fileReadingTask = new FileReaderTask(this.logFilePath);
        if (this.isAutoRefreshLogs && !this.isRunning()) {
            fileReadingTask.messageProperty().addListener(this.logsFileChangeListener);
            return fileReadingTask;
        }
        // Returns a no-op task when auto-refresh is off or service is already running
        return new Task<Void>() {
            @Override
            protected Void call() throws Exception {
                return null;
            }
        };
    }
}