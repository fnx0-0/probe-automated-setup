package com.ikon.probe.task;

import java.io.BufferedReader;
import java.io.FileReader;

import javafx.concurrent.Task;

public class FileReaderTask extends Task<Void> {

    private final String filePath;

    public FileReaderTask(String filePath) {
        this.filePath = filePath;
    }

    @Override
    protected Void call() throws Exception {
        try (BufferedReader reader = new BufferedReader(new FileReader(this.filePath))) {
            StringBuilder content = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) { 
                content.append(line).append("\n");
            }
            this.updateMessage(content.toString());
        }  
        return null;
    }
}