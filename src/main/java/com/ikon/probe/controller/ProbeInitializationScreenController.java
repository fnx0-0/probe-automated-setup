package com.ikon.probe.controller;

import com.ikon.probe.model.Callback;
import com.ikon.probe.model.Operation;
import com.ikon.probe.model.Probe;
import com.ikon.probe.services.ProbeFilesCopyService;
import java.net.URL;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;

public class ProbeInitializationScreenController implements Initializable {
    @FXML
    private Label extractingFilesText;
    @FXML
    private ProgressBar progressBar;

    @FXML
    void onBtnCancelClicked() {
    }

    public void initialize(URL location, ResourceBundle resources) {
    }

    public void extractProbeFiles(List<Map<String, Object>> zipFilesList, Probe probe, Operation onSucceeded) {
        ProbeFilesCopyService probeFilesCopyService = new ProbeFilesCopyService(zipFilesList, probe);

        // lambda$extractProbeFiles$0 - onRunning, captures this
        probeFilesCopyService.setOnRunning(event -> {
            this.extractingFilesText.setText("Extracting files...");
        });

        // lambda$extractProbeFiles$1 - onSucceeded, captures this, probe, onSucceeded
        probeFilesCopyService.setOnSucceeded(event -> {
            this.extractingFilesText.setText("Done!");
            if (onSucceeded != null) {
                Callback callback = new Callback();
                callback.execute(null, onSucceeded);
            }
        });

        // lambda$extractProbeFiles$2 - onFailed, captures this
        probeFilesCopyService.setOnFailed(event -> {
            this.extractingFilesText.setText("Failed!");
        });

        // lambda$extractProbeFiles$3 - messageProperty listener, captures this
        probeFilesCopyService.messageProperty().addListener((observable, oldValue, newValue) -> {
            this.extractingFilesText.setText(newValue);
        });

        this.progressBar.progressProperty().bind(probeFilesCopyService.progressProperty());
        probeFilesCopyService.start();
    }
}