/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.services;

import com.ikon.probe.util.ProbeUtilCommands;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;
import javafx.application.Platform;
import javafx.concurrent.Task;

class ProbeFilesCopyService.1
extends Task<Void> {
    ProbeFilesCopyService.1() {
    }

    protected Void call() throws Exception {
        for (Map<String, Object> zipFile : ProbeFilesCopyService.this.zipFilesList) {
            String userSpecificIkonDirecotry = ProbeUtilCommands.getInstance().getUserSpecificIkonDirectory();
            if (!(this.isCancelled())) {
                String sourcePath = zipFile.get("filePath").toString();
                String destinationPath = userSpecificIkonDirecotry;
                if (!zipFile.get("fileName").toString().equalsIgnoreCase("probe.zip")) continue;
                destinationPath = ProbeFilesCopyService.this.probe.getProbePath();
                byte[] buffer = new byte[1024];
                ZipInputStream zis = new ZipInputStream(new FileInputStream(sourcePath));
                ZipEntry zipEntry = zis.getNextEntry();
                long totalBytes = 0L;
                long totalSize = ProbeFilesCopyService.this.totalSizeInBytes;
                while (zipEntry != null) {
                    File newFile = new File(destinationPath, zipEntry.getName());
                    ProbeFilesCopyService.this.copyfileName = new String(zipEntry.getName());
                    int _lastIndexOfSeparator = ProbeFilesCopyService.this.copyfileName.lastIndexOf("/");
                    if (_lastIndexOfSeparator > 0) ProbeFilesCopyService.this.copyfileName = ProbeFilesCopyService.this.copyfileName.substring(_lastIndexOfSeparator + 1);
                    while (newFile.exists()) {
                        Platform.runLater(/* lambda(this) */ ProbeFilesCopyService.1::lambda$call$0);
                        zipEntry = zis.getNextEntry();
                    }
                    if (zipEntry.isDirectory()) {
                        newFile.mkdirs();
                    } else {
                        new File(newFile.getParent()).mkdirs();
                        FileOutputStream fos = new FileOutputStream(newFile);
                        int tmp0 = zis.read(buffer);
                        int len = tmp0;
                        while (tmp0 > 0) {
                            fos.write(buffer, 0, len);
                            totalBytes = totalBytes + (long)len;
                            long workDone = totalBytes;
                            Platform.runLater(/* lambda(this, workDone, totalSize) */ ProbeFilesCopyService.1::lambda$call$1);
                        }
                        fos.close();
                    }
                    Platform.runLater(/* lambda(this, totalSize) */ ProbeFilesCopyService.1::lambda$call$2);
                    zis.closeEntry();
                    zipEntry = zis.getNextEntry();
                }
                zis.close();
            }
        }
        return null;
    }
}
