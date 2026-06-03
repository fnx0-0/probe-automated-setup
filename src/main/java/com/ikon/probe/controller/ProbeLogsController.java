/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.controller;

import com.ikon.probe.model.Probe;
import com.ikon.probe.services.LogFileReadingService;
import java.net.URL;
import java.util.ResourceBundle;
import java.util.function.IntFunction;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.concurrent.ScheduledService;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.util.Duration;
import org.fxmisc.flowless.VirtualizedScrollPane;
import org.fxmisc.richtext.CodeArea;
import org.fxmisc.richtext.LineNumberFactory;

public class ProbeLogsController
        implements Initializable,
        AutoCloseable,
        ChangeListener<String> {
    private Probe probe;
    private CodeArea logArea;
    private ScheduledService<Void> logsReadingService;
    private String logFilePath;
    private boolean isAutoRefreshLogs;
    @FXML
    private Text probeName;
    @FXML
    private VBox logsVirtualPaneContainer;
    @FXML
    private TextField maxLinesInputField;
    @FXML
    private Button btnContinueLogs;
    @FXML
    private Button btnPauseLogs;
    @FXML
    private TextArea logsTextArea;
    @FXML
    private CheckBox autoScroll;

    public void initialize(URL location, ResourceBundle resources) {
        this.btnContinueLogs.setVisible(false);
        this.btnContinueLogs.setManaged(false);
        this.isAutoRefreshLogs = true;
        this.logArea = new CodeArea();
        IntFunction<Node> numberFactory = LineNumberFactory.get(this.logArea);
        IntFunction<Node> graphicFactory = numberFactory;
        /* captured: numberFactory */;
        this.logArea.setParagraphGraphicFactory(graphicFactory);
        this.logArea.setEditable(false);
        this.logArea.replaceText("Loading content...");
        VirtualizedScrollPane<CodeArea> virtualizedScrollPane = new VirtualizedScrollPane<CodeArea>(this.logArea);
        this.logsVirtualPaneContainer.getChildren().clear();
        VBox.setVgrow(virtualizedScrollPane, Priority.ALWAYS);
        this.logsVirtualPaneContainer.getChildren().add(virtualizedScrollPane);
    }

    public void bindLogs(String logFilePath) {
        this.logFilePath = logFilePath;
        if (this.logsReadingService != null) {
            if (this.logsReadingService.isRunning()) {
                this.logsReadingService.cancel();
            }
        }
        ChangeListener<String> logsFileChangeListener = this;
        this.logsReadingService = new LogFileReadingService(logFilePath, this.isAutoRefreshLogs,
                logsFileChangeListener);
        this.logsReadingService.setPeriod(Duration.seconds(5));
        this.logsReadingService.start();
    }

    public void changed(ObservableValue<? extends String> observable, String oldValue, String newValue) {
        if (this.logArea != null) {
            this.logArea.replaceText(newValue);
            this.logArea.moveTo(this.logArea.getText().length());
        }
    }

    @FXML
    void onBtnPauseLogsClicked() {
        this.btnContinueLogs.setVisible(true);
        this.btnContinueLogs.setManaged(true);
        this.btnPauseLogs.setVisible(false);
        this.btnPauseLogs.setManaged(false);
        this.isAutoRefreshLogs = false;
    }

    @FXML
    void onBtnContinueLogsClicked() {
        this.btnContinueLogs.setVisible(false);
        this.btnContinueLogs.setManaged(false);
        this.btnPauseLogs.setVisible(true);
        this.btnPauseLogs.setManaged(true);
        this.isAutoRefreshLogs = true;
    }

    public Probe getProbe() {
        return this.probe;
    }

    public void setProbe(Probe probe) {
        this.probe = probe;
    }

    public String getLogFilePath() {
        return this.logFilePath;
    }

    public void setLogFilePath(String logFilePath) {
        this.logFilePath = logFilePath;
    }

    public void close() throws Exception {
        this.logsReadingService.cancel();
        if (this.logsReadingService != null && this.logsReadingService.isRunning()) {
            this.logsReadingService = null;
        }
    }
}
