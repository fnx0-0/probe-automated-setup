/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.services;

import com.ikon.probe.task.ZipExtractor;
import com.ikon.probe.util.ProbeUtilCommands;
import java.util.Map;
import java.util.concurrent.atomic.LongAdder;
import javafx.concurrent.Task;

class ProbeFilesCopyService_bak.1
extends Task<Void> {
    ProbeFilesCopyService_bak.1() {
    }

    protected Void call() throws Exception {
        LongAdder extractedBytes = new LongAdder();
        for (Map<String, Object> zipFile : ProbeFilesCopyService_bak.this.zipFilesList) {
            String userSpecificIkonDirecotry = ProbeUtilCommands.getInstance().getUserSpecificIkonDirectory();
            if (!(this.isCancelled())) {
                ZipExtractor zipExtractorTask = new ZipExtractor();
                String sourcePath = zipFile.get("filePath").toString();
                String destinationPath = userSpecificIkonDirecotry;
                if (!zipFile.get("fileName").toString().equalsIgnoreCase("probe.zip")) continue;
                destinationPath = ProbeFilesCopyService_bak.this.probe.getProbePath();
                zipExtractorTask.setConfiguration(sourcePath, destinationPath, ((Long)zipFile.get("fileSize")).longValue());
                zipExtractorTask.progressProperty().addListener(/* lambda(this, extractedBytes) */ ProbeFilesCopyService_bak.1::lambda$call$1);
                new Thread(zipExtractorTask).start();
            }
        }
        return null;
    }
}
