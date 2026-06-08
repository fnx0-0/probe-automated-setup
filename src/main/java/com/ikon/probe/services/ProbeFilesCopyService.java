package com.ikon.probe.services;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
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
        System.out.println("zipFilesList: " + zipFilesList);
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
            byte[] smallBuffer = new byte[1024];
            byte[] largeBuffer = new byte[524288];
            byte[] midBuffer = new byte[52428];

            for (Map<String, Object> zipFile : zipFilesList) {
                if (isCancelled())
                    break;

                String userSpecificIkonDirectory = ProbeUtilCommands.getInstance().getUserSpecificIkonDirectory();
                String sourcePath = zipFile.get("filePath").toString();
                String destinationPath = zipFile.get("fileName").toString().equalsIgnoreCase("probe.zip")
                        ? probe.getProbePath()
                        : userSpecificIkonDirectory;

                if (totalSizeInBytes > 10737418240L) {
                    extractZipFile(sourcePath, destinationPath, largeBuffer);
                } else if (totalSizeInBytes > 104857600) {
                    extractZipFile(sourcePath, destinationPath, midBuffer);
                } else {
                    extractZipFile(sourcePath, destinationPath, smallBuffer);
                }
            }
            return null;
        }

        private void extractZipFile(String sourcePath, String destinationPath, byte[] buffer) throws Exception {
            try (ZipInputStream zis = new ZipInputStream(
                    new BufferedInputStream(new FileInputStream(sourcePath), buffer.length))) {

                ZipEntry zipEntry = zis.getNextEntry();
                long totalBytes = 0L;
                long totalSize = totalSizeInBytes;
                long lastUIUpdate = 0L;
                while (zipEntry != null) {
                    if (isCancelled())
                        break;
                    File newFile = new File(destinationPath, zipEntry.getName());

                    if (zipEntry.isDirectory()) {
                        newFile.mkdirs();
                    } else {
                        new File(newFile.getParent()).mkdirs();
                        try (BufferedOutputStream bos = new BufferedOutputStream(new FileOutputStream(newFile),
                                buffer.length)) {
                            System.out.println("Extracting file: " + zipEntry.getName());

                            copyfileName = zipEntry.getName().trim();
                            int lastSep = copyfileName.lastIndexOf("/");
                            if (lastSep >= 0) {
                                copyfileName = copyfileName.substring(lastSep + 1);
                            }
                            Platform.runLater(() -> updateMessage(copyfileName));
                            int len;
                            while ((len = zis.read(buffer)) > 0) {
                                bos.write(buffer, 0, len);
                                totalBytes += len;

                                if (System.currentTimeMillis() - lastUIUpdate > 500) {
                                    final long workDone = totalBytes;
                                    Platform.runLater(() -> updateProgress(workDone, totalSize));
                                    lastUIUpdate = System.currentTimeMillis();
                                }
                            }
                        }
                    }
                    zipEntry = zis.getNextEntry();
                }
            }
        }
    }
}