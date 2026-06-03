/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.util;

import com.ikon.probe.App;
import com.ikon.probe.controller.ProbeLogsController;
import com.ikon.probe.model.Probe;
import com.ikon.probe.util.ProbeUtilCommands;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import javafx.concurrent.Task;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class ProbeRunner
        extends Task<Void> {
    private Probe probe;
    private Stage platformLogsWindow;
    private Stage platformErrorLogsWindow;
    private ProbeLogsController platformLogsControllerRef;
    private ProbeLogsController platformErrorLogsControllerRef;
    private Process process;

    public ProbeRunner(Probe probe) {
        this.probe = probe;
    }

    protected Void call() throws Exception {
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            this.runProbeOnWindows();
        } else {
            if (os.contains("nix") || os.contains("nux") || os.contains("mac")) {
                this.runProbeOnLinuxOrUnix();
            } else {
                App.logger.error("Unsupported os: " + os);
            }
        }
        return null;
    }

    private void runProbeOnWindows() {
        try {
            String probeBinDirectoryPath = this.probe.getProbePath() + File.separator + "bin";
            File probeBinDirectory = new File(probeBinDirectoryPath);
            if (probeBinDirectory.exists()) {
                if (probeBinDirectory.isDirectory()) {
                    String java = ProbeUtilCommands.getInstance().getConfiguration().getSection("java")
                            .getString("JAVA_PATH").trim();
                    String javaLibraryPath = ProbeUtilCommands.getInstance().getConfiguration().getSection("java")
                            .getString("JAVA_HOME").trim() + File.separator + "lib";
                    String probeLibraryPath = ProbeUtilCommands.getInstance().getConfiguration().getSection("probe")
                            .getString("LIB_PATH").trim();
                    String probeLibraryPathAll = ProbeUtilCommands.getInstance().getConfiguration().getSection("probe")
                            .getString("LIB_PATH_ALL").trim();
                    String libPath = "-Djava.library.path=" + probeLibraryPath;
                    String libs = javaLibraryPath + ";" + probeLibraryPathAll;
                    String mainClass = ProbeUtilCommands.getInstance().getConfiguration().getSection("probe")
                            .getString("MainClass").trim();
                    String[] tmp0 = new String[5];
                    tmp0[0] = java;
                    tmp0[1] = libPath;
                    tmp0[2] = "-cp";
                    tmp0[3] = libs;
                    tmp0[4] = mainClass;
                    ProcessBuilder processBuilder = new ProcessBuilder(tmp0).directory(probeBinDirectory);
                    processBuilder.inheritIO();
                    processBuilder.redirectErrorStream(true);
                    this.process = processBuilder.start();
                }
            }
        } catch (IOException e) {
            App.logger.error("Exception occured: " + String.valueOf(e));
            App.logger.error(App.getStackTrace(e));
            App.logger.info("Canceling this process...");
            this.cancel();
            return;
        }
    }

    private void runProbeOnLinuxOrUnix() {
    }

    private void onStopProbeEventCallOnWindows() {
        App.logger.info("Trying to kill unused background processes...");
        String executionDirectoryPath = this.probe.getProbePath() + File.separator + "lib" + File.separator;
        this.stopBackgroundProcessOnWindows(executionDirectoryPath, "chromedriver.windows");
        this.stopBackgroundProcessOnWindows(executionDirectoryPath, "geckodriver.windows");
    }

    private void stopBackgroundProcessOnWindows(String executionDirectoryPath, String backgroundProcessName) {
        try {
            String formattedSeprator = File.separator + File.separator;
            String executablePath = executionDirectoryPath.replace(File.separator, formattedSeprator);
            String[] tmp0 = new String[6];
            tmp0[0] = "wmic";
            tmp0[1] = "process";
            tmp0[2] = "where";
            tmp0[3] = "ExecutablePath='" + executablePath + backgroundProcessName + "'";
            tmp0[4] = "get";
            tmp0[5] = "processid";
            Process wmicProcess = new ProcessBuilder(tmp0).start();
            BufferedReader reader = new BufferedReader(new InputStreamReader(wmicProcess.getInputStream()));
            int status = -1;
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (!line.matches("\\d+"))
                    continue;
                int processId = Integer.parseInt(line);
                App.logger.info("Terminating Background Process with Process Name: " + backgroundProcessName + ", PID: "
                        + processId);
                String[] tmp2 = new String[4];
                tmp2[0] = "taskkill";
                tmp2[1] = "/F";
                tmp2[2] = "/PID";
                tmp2[3] = String.valueOf(processId);
                Process taskkillProcess = new ProcessBuilder(tmp2).start();
                status = taskkillProcess.waitFor();
            }
            App.logger.info("Background Process exit code: " + status);
        } catch (IOException e) {
            App.logger.error(App.getStackTrace(e));
        } catch (InterruptedException e) {
            App.logger.error(App.getStackTrace(e));
            return;
        }
    }

    private void onStopProbeEventCallOnLinux() {
    }

    private void onStopProbeEventCallOnMac() {
    }

    public void showLogsWindow() {
        if (this.platformLogsWindow != null) {
            this.platformLogsWindow.show();
        } else {
            String logType = "PLATFORM_APP_LOG";
            String logFilePath = this.probe.getProbePath() + File.separator
                    + ProbeUtilCommands.getInstance().getConfiguration().getSection("logs").getString(logType).trim();
            this.openLogsWindow(logFilePath, logType);
        }
    }

    public void showErrorLogsWindow() {
        if (this.platformErrorLogsWindow != null) {
            this.platformErrorLogsWindow.show();
        } else {
            String logType = "PLATFORM_ERROR_LOG";
            String logFilePath = this.probe.getProbePath() + File.separator
                    + ProbeUtilCommands.getInstance().getConfiguration().getSection("logs").getString(logType).trim();
            this.openLogsWindow(logFilePath, logType);
        }
    }

    private void openLogsWindow(String logFilePath, String logFor) {
        try {
            FXMLLoader loader = new FXMLLoader(this.getClass().getResource("/fxml/probe_logs.fxml"));
            Parent root = loader.load();
            ProbeLogsController controller = loader.getController();
            controller.setProbe(this.probe);
            controller.bindLogs(logFilePath);
            Stage logsWindow = new Stage();
            logsWindow.getIcons().add(new Image(this.getClass().getResourceAsStream("/assets/ikon-logo.png")));
            Scene scene = new Scene(root);
            logsWindow.setScene(scene);
            logsWindow.show();
            if (logFor == "PLATFORM_APP_LOG") {
                logsWindow.setTitle("Probe Logs - (" + this.probe.getProbeName() + ")");
                this.platformLogsControllerRef = controller;
                this.platformLogsWindow = logsWindow;
                logsWindow.setOnCloseRequest(event -> this.openLogsWindow(logFilePath, logFor));
            } else {
                if (logFor == "PLATFORM_ERROR_LOG") {
                    logsWindow.setTitle("Probe Error Logs - (" + this.probe.getProbeName() + ")");
                    this.platformErrorLogsControllerRef = controller;
                    this.platformErrorLogsWindow = logsWindow;
                    logsWindow.setOnCloseRequest(event -> this.openLogsWindow(logFilePath, logFor));
                }
            }
        } catch (Exception e) {
            App.logger.error("Can't open logs window for Probe: " + this.probe.getProbeId() + " - ("
                    + this.probe.getProbeName() + ")");
            App.logger.error(App.getStackTrace(e));
            return;
        }
    }

    public void stop() {
        if (this.process != null) {
            if (this.process.isAlive()) {
                this.process.destroy();
            }
        }
        String os = System.getProperty("os.name").toLowerCase();
        if (os.contains("win")) {
            this.onStopProbeEventCallOnWindows();
        } else {
            if (os.contains("nix") || os.contains("nux")) {
                this.onStopProbeEventCallOnLinux();
            } else {
                if (os.contains("mac")) {
                    this.onStopProbeEventCallOnMac();
                } else {
                    App.logger.error("Unsupported os: " + os);
                }
            }
        }
    }
}
