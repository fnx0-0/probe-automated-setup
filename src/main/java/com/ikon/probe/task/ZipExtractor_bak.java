/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.task;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javafx.application.Platform;
import javafx.concurrent.Task;

public class ZipExtractor_bak
        extends Task<Void> {
    private String sourcePath;
    private String destinationPath;
    private long totalSizeInBytes;

    protected Void call() throws Exception {
        try {
            byte[] buffer = new byte[1024];
            ZipInputStream zis = new ZipInputStream(new FileInputStream(this.sourcePath));
            ZipEntry zipEntry = zis.getNextEntry();
            long totalBytes = 0L;
            long totalSize = this.totalSizeInBytes;
            String _s = new String(this.sourcePath);
            String _fileName = _s.substring(_s.lastIndexOf(File.separator));
            while (zipEntry != null) {
                File newFile = new File(this.destinationPath, zipEntry.getName());
                if (zipEntry.isDirectory()) {
                    newFile.mkdirs();
                } else {
                    new File(newFile.getParent()).mkdirs();
                    FileOutputStream fos = new FileOutputStream(newFile);
                    int len;
                    while ((len = zis.read(buffer)) > 0) {
                        fos.write(buffer, 0, len);
                        totalBytes += len;
                        final long workDone = totalBytes;
                        System.out.println("Source: " + _fileName + ", WorkDone: " + workDone + "/" + totalSize);
                        Platform.runLater(() -> this.updateProgress(workDone, totalSize));
                    }
                    fos.close();
                }
                final long progress = totalBytes;
                Platform.runLater(() -> this.updateProgress(progress, totalSize));
                zis.closeEntry();
                zipEntry = zis.getNextEntry();
            }
            zis.close();
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
        return null;
    }

    public void setConfiguration(String sourcePath, String destinationPath, long totalSizeInBytes) {
        this.sourcePath = sourcePath;
        this.destinationPath = destinationPath;
        this.totalSizeInBytes = totalSizeInBytes;
    }
}
