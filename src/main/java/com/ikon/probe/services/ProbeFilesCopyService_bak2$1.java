/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.services;

import com.ikon.probe.task.ZipExtractor;
import com.ikon.probe.util.ProbeUtilCommands;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.DoubleAdder;
import javafx.application.Platform;
import javafx.concurrent.Task;

class ProbeFilesCopyService_bak2.1
extends Task<Void> {
    ProbeFilesCopyService_bak2.1() {
    }

    protected Void call() throws Exception {
        DoubleAdder overallProgress = new DoubleAdder();
        CountDownLatch latch = new CountDownLatch(ProbeFilesCopyService_bak2.this.zipFilesList.size());
        int parallelCopyTaskCount = ProbeFilesCopyService_bak2.this.zipFilesList.size();
        ExecutorService executorService = Executors.newFixedThreadPool(parallelCopyTaskCount);
        for (Map<String, Object> zipFile : ProbeFilesCopyService_bak2.this.zipFilesList) {
            String userSpecificIkonDirecotry = ProbeUtilCommands.getInstance().getUserSpecificIkonDirectory();
            if (!(this.isCancelled())) {
                ZipExtractor zipExtractorTask = new ZipExtractor();
                String sourcePath = zipFile.get("filePath").toString();
                String destinationPath = userSpecificIkonDirecotry;
                if (!zipFile.get("fileName").toString().equalsIgnoreCase("probe.zip")) continue;
                destinationPath = ProbeFilesCopyService_bak2.this.probe.getProbePath();
                zipExtractorTask.setConfiguration(sourcePath, destinationPath, ((Long)zipFile.get("fileSize")).longValue());
                zipExtractorTask.progressProperty().addListener(/* lambda(this, overallProgress, parallelCopyTaskCount) */ ProbeFilesCopyService_bak2.1::lambda$call$1);
                zipExtractorTask.setOnSucceeded(ProbeFilesCopyService_bak2.1::lambda$call$2 /* captured: latch */);
                zipExtractorTask.setOnFailed(ProbeFilesCopyService_bak2.1::lambda$call$3 /* captured: latch */);
                executorService.submit(zipExtractorTask);
            }
        }
        latch.await();
        Platform.runLater(/* lambda(this) */ ProbeFilesCopyService_bak2.1::lambda$call$4);
        executorService.shutdown();
        return null;
    }
}
