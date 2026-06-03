/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.task;

import java.io.BufferedReader;
import java.io.FileReader;
import javafx.concurrent.Task;

public class FileReaderTask
extends Task<Void> {
    private String filePath;

    public FileReaderTask(String filePath) {
        this.filePath = filePath;
    }

    protected Void call() throws Exception {
        BufferedReader reader = new BufferedReader(new FileReader(this.filePath));
        StringBuilder content = new StringBuilder();
        String tmp0 = reader.readLine();
        String line = tmp0;
        while (tmp0 != null) {
            content.append(line).append("\n");
        }
        this.updateMessage(content.toString());
        reader.close();
        reader.close();
        return null;
    }
}
