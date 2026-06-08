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
import com.ikon.probe.util.WindowManager;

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

        probeFilesCopyService.setOnRunning(event -> {
            this.extractingFilesText.setText("Extracting files...");
        });

        probeFilesCopyService.setOnSucceeded(event -> {
            this.extractingFilesText.setText("Done!");
            if (onSucceeded != null) {
                Callback callback = new Callback();
                callback.execute(null, onSucceeded);
            }
        });

        probeFilesCopyService.setOnFailed(event -> {
            this.extractingFilesText.setText("Failed!");
            WindowManager.getInstance().closeAllWindows();
        });

        probeFilesCopyService.messageProperty().addListener((observable, oldValue, newValue) -> {
            this.extractingFilesText.setText(newValue);
        });

        this.progressBar.progressProperty().bind(probeFilesCopyService.progressProperty());
        probeFilesCopyService.start();
    }
}