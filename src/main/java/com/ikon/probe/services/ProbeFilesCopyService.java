package com.ikon.probe.services;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.List;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import com.ikon.probe.model.Probe;
import com.ikon.probe.util.ProbeUtilCommands;

import javafx.application.Platform;
import javafx.concurrent.Service;
import javafx.concurrent.Task;

public class ProbeFilesCopyService extends Service<Void> {

    private final List<Map<String, Object>> zipFilesList;
    private final Probe probe;
    private final long totalSizeInBytes;
    private String copyfileName;

    public ProbeFilesCopyService(List<Map<String, Object>> zipFilesList, Probe probe) {
        this.zipFilesList = zipFilesList;
        this.probe = probe;
        this.totalSizeInBytes = zipFilesList.stream()
                .mapToLong(map -> ((Long) map.get("fileSize")))
                .sum();
        System.out.println("totalSizeInBytes: " + this.totalSizeInBytes);
    }

    @Override
    protected Task<Void> createTask() {
        return new CopyTask();
    }

    private class CopyTask extends Task<Void> {

        @Override
        protected Void call() throws Exception {
            for (Map<String, Object> zipFile : zipFilesList) {
                if (isCancelled()) break;

                String userSpecificIkonDirectory = ProbeUtilCommands.getInstance().getUserSpecificIkonDirectory();
                String sourcePath = zipFile.get("filePath").toString();
                String destinationPath = userSpecificIkonDirectory;

                if (zipFile.get("fileName").toString().equalsIgnoreCase("probe.zip")) {
                    destinationPath = probe.getProbePath();
                }

                byte[] buffer = new byte[1024];

                try (ZipInputStream zis = new ZipInputStream(new FileInputStream(sourcePath))) {
                    ZipEntry zipEntry = zis.getNextEntry();
                    long totalBytes = 0L;
                    long totalSize = totalSizeInBytes;

                    while (zipEntry != null) {
                        if (isCancelled()) break;

                        File newFile = new File(destinationPath, zipEntry.getName());

                        copyfileName = zipEntry.getName();
                        int lastSep = copyfileName.lastIndexOf("/");
                        if (lastSep > 0) {
                            copyfileName = copyfileName.substring(lastSep + 1);
                        }

                        if (newFile.exists()) {
                            zis.closeEntry();
                            zipEntry = zis.getNextEntry();
                            continue;
                        }

                        if (zipEntry.isDirectory()) {
                            newFile.mkdirs();
                        } else {
                            new File(newFile.getParent()).mkdirs();

                            try (FileOutputStream fos = new FileOutputStream(newFile)) {
                                int len;
                                while ((len = zis.read(buffer)) > 0) {
                                    fos.write(buffer, 0, len);
                                    totalBytes += len;
                                    final long workDone = totalBytes;
                                    Platform.runLater(() -> updateProgress(workDone, totalSize));
                                }
                            }
                        }

                        final String currentFile = copyfileName;
                        Platform.runLater(() -> updateMessage(currentFile));

                        zis.closeEntry();
                        zipEntry = zis.getNextEntry();
                    }
                }
            }
            return null;
        }
    }
}