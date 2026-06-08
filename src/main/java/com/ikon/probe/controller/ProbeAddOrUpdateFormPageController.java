package com.ikon.probe.controller;

import com.ikon.probe.App;
import com.ikon.probe.model.Callback;
import com.ikon.probe.model.Operation;
import com.ikon.probe.model.Probe;
import com.ikon.probe.util.ProbeUtilCommands;
import com.ikon.probe.util.WindowManager;
import java.io.File;
import java.io.FilenameFilter;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class ProbeAddOrUpdateFormPageController implements Initializable {
    private Probe probe_internal;
    private Operation successCallback;
    @FXML
    private AnchorPane rootNode;
    @FXML
    private TextField probeName;
    @FXML
    private TextField platformDownloadUrl;
    @FXML
    private TextField probeId;
    @FXML
    private VBox platformUrlContainer;
    @FXML
    private VBox optionalConfigContainer;
    @FXML
    private TextField platformUploadUrl;
    @FXML
    private TextField platformUrl;
    @FXML
    private TextField platformRestUrl;
    @FXML
    private Button btnAddProbe;
    @FXML
    private Button btnSaveProbe;

    @FXML
    void onBtnAddProbeClicked() {
        App.logger.info("Add new probe button clicked");
        if (!this.validateForm())
            return;

        String _probeName = this.probeName.getText().trim();
        String _probeId = this.probeId.getText().trim();
        String _platformUrl = this.platformUrl.getText().trim();
        Probe probe = new Probe(_probeId, _probeName, _platformUrl);

        String _platformRestUrl = this.platformRestUrl.getText().trim();
        if (!_platformRestUrl.equals(""))
            probe.setPlatformRestUrl(_platformRestUrl);

        String _platformUploadUrl = this.platformUploadUrl.getText().trim();
        if (!_platformUploadUrl.equals(""))
            probe.setPlatformUploadUrl(_platformUploadUrl);

        String _platformDownloadUrl = this.platformDownloadUrl.getText().trim();
        if (!_platformDownloadUrl.equals(""))
            probe.setPlatformDownloadUrl(_platformDownloadUrl);

        String _probePath = ProbeUtilCommands.getInstance().getResourceDirectory() + probe.getId();
        probe.setProbePath(_probePath);

        ArrayList<ButtonType> buttons = new ArrayList<>();
        buttons.add(ButtonType.OK);
        try {
            this.initializeProbe(probe);
        } catch (IOException e) {
            ProbeUtilCommands.getInstance().alert("Cannot add probe!",
                    "Something went wrong. Please make sure all the informations provided are correct.",
                    Alert.AlertType.ERROR, buttons, null);
            App.logger.error(App.getStackTrace(e));
        }
    }

    @FXML
    void onBtnSaveProbeClicked() {
        App.logger.info("Save existing probe button clicked");
        if (!this.validateForm())
            return;

        String _probeName = this.probeName.getText().trim();
        String _probeId = this.probeId.getText().trim();
        String _platformUrl = this.platformUrl.getText().trim();
        Probe probe = this.probe_internal;
        probe.setProbeName(_probeName);
        probe.setProbeId(_probeId);
        probe.setPlatformUrl(_platformUrl);

        String _platformRestUrl = this.platformRestUrl.getText().trim();
        if (!_platformRestUrl.equals(""))
            probe.setPlatformRestUrl(_platformRestUrl);

        String _platformUploadUrl = this.platformUploadUrl.getText().trim();
        if (!_platformUploadUrl.equals(""))
            probe.setPlatformUploadUrl(_platformUploadUrl);

        String _platformDownloadUrl = this.platformDownloadUrl.getText().trim();
        if (!_platformDownloadUrl.equals(""))
            probe.setPlatformDownloadUrl(_platformDownloadUrl);

        probe.setPlatformUrlUsed(!this.platformUrlContainer.isDisable());
        App.logger.info("Updated Probe: " + probe);
        ProbeUtilCommands.getInstance().updateProbe(probe);
        ProbeUtilCommands.getInstance().initializeProbeConfigurationFiles(probe);
        if (this.successCallback != null) {
            Callback callback = new Callback();
            callback.execute(null, this.successCallback);
        }
        WindowManager.getInstance().closeAllWindows();
    }

    @FXML
    void onBtnSaveClicked(MouseEvent event) {
    }

    @FXML
    void onToggleOptionalConfig(MouseEvent event) {
        if (this.probe_internal != null) {
            this.probe_internal.setPlatformUrlUsed(this.platformUrlContainer.isDisable());
        }
        this.platformUrlContainer.setDisable(!this.platformUrlContainer.isDisable());
        this.optionalConfigContainer.setVisible(!this.optionalConfigContainer.isVisible());
        this.optionalConfigContainer.setManaged(!this.optionalConfigContainer.isManaged());
        App.logger.info("Current Status: " + this.probe_internal);
    }

    public void initialize(URL location, ResourceBundle resources) {
        this.optionalConfigContainer.setVisible(false);
        this.optionalConfigContainer.setManaged(false);
    }

    public void setControllForNewProbe(Operation successCallback) {
        this.btnSaveProbe.setVisible(false);
        this.btnSaveProbe.setManaged(false);
        this.successCallback = successCallback;
    }

    public void setControllForExistingProbe(Probe probe, Operation successCallback) {
        this.btnAddProbe.setVisible(false);
        this.btnAddProbe.setManaged(false);
        this.probe_internal = probe;
        this.probeName.setText(probe.getProbeName());
        this.platformDownloadUrl.setText(probe.getPlatformDownloadUrl());
        this.probeId.setText(probe.getProbeId());
        this.platformUploadUrl.setText(probe.getPlatformUploadUrl());
        this.platformUrl.setText(probe.getPlatformUrl());
        this.platformRestUrl.setText(probe.getPlatformRestUrl());
        this.successCallback = successCallback;
        if (!probe.isPlatformUrlUsed()) {
            this.platformUrlContainer.setDisable(true);
            this.optionalConfigContainer.setVisible(true);
            this.optionalConfigContainer.setManaged(true);
        }
    }

    private void initializeProbe(Probe probe) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                this.getClass().getResource("/fxml/probe_initialization_progress_page.fxml"));
        Parent root = loader.load();
        Stage stage = new Stage();
        stage.getIcons().add(new Image(this.getClass().getResourceAsStream("/assets/ikon-logo.png")));
        stage.setScene(new Scene(root));
        stage.setTitle("Add new probe");
        stage.show();
        WindowManager.getInstance().addWindow(stage);
        App.logger.info(probe.toString());
        ProbeUtilCommands probeUtilCommands = ProbeUtilCommands.getInstance();
        String templateDirectoryPath = probeUtilCommands.getConfiguration()
                .getSection("template").getString("TEMPLATE_PATH", ".." + File.separator + "template");
        File templateDirectory = new File(templateDirectoryPath);
        System.out.println("this is the template directory : " + templateDirectoryPath);
        List<Map<String, Object>> templateFilesList = new ArrayList<>();

        if (templateDirectory.exists() && templateDirectory.isDirectory()) {
            FilenameFilter zipFilter = (dir, name) -> name.toLowerCase().endsWith(".zip");
            File[] zipFiles = templateDirectory.listFiles(zipFilter);
            if (zipFiles != null) {
                for (File zipFile : zipFiles) {
                    Map<String, Object> templateFileDetail = Map.ofEntries(
                            Map.entry("fileName", zipFile.getName()),
                            Map.entry("filePath", zipFile.getCanonicalPath()),
                            Map.entry("fileSize", probeUtilCommands.calculateTotalSizeOfZip(zipFile)));
                    templateFilesList.add(templateFileDetail);
                }
            } else {
                App.logger.warn("No zip files found in the template directory.");
            }
        } else {
            App.logger.error("Template directory not found.");
        }

        // System.out.println("templateFilesList: " + templateFilesList);
        ProbeInitializationScreenController controller = loader.getController();
        Operation onSucceeded = (obj) -> {
            probeUtilCommands.addNewProbe(probe);
            if (this.successCallback != null) {
                Callback callback = new Callback();
                callback.execute(null, this.successCallback);
            }
            WindowManager.getInstance().closeAllWindows();
            return obj;
        };
        System.out.println("onSucceeded: " + onSucceeded);
        controller.extractProbeFiles(templateFilesList, probe, onSucceeded);
    }

    private boolean validateForm() {
        System.out.println("value of platform url text field: " + this.platformUrl.getText() + " "
                + this.platformUrl.getText().trim().equals("") + " "
                + this.platformRestUrl.getText().trim().startsWith("http://"));
        ArrayList<ButtonType> buttons = new ArrayList<>();
        buttons.add(ButtonType.OK);

        if (this.probeName.getText().trim().equals("")) {
            App.logger.warn("Please provide proper probe name.");
            ProbeUtilCommands.getInstance().alert("Invalid probe name!", "Please provide proper probe name.",
                    Alert.AlertType.ERROR, buttons, null);
            return false;
        }
        if (this.probeId.getText().trim().equals("")) {
            App.logger.warn("Please provide probe ID");
            ProbeUtilCommands.getInstance().alert("Invalid probe ID!", "Please provide proper probe ID.",
                    Alert.AlertType.ERROR, buttons, null);
            return false;
        }
        if (this.platformUrlContainer.isDisable()) {
            if (this.platformRestUrl.getText().trim().equals("")
                    || !this.platformRestUrl.getText().trim().startsWith("http://")) {
                App.logger.warn("Please provide valid platform rest URL");
                ProbeUtilCommands.getInstance().alert("Invalid platform Rest URL!",
                        "Please provide proper platform rest URL.",
                        Alert.AlertType.ERROR, buttons, null);
                return false;
            }
            if (this.platformUploadUrl.getText().trim().equals("")
                    || !this.platformUploadUrl.getText().trim().startsWith("http://")) {
                App.logger.warn("Please provide valid platform upload URL");
                ProbeUtilCommands.getInstance().alert("Invalid platform upload URL!",
                        "Please provide proper platform upload URL.",
                        Alert.AlertType.ERROR, buttons, null);
                return false;
            }
            if (this.platformDownloadUrl.getText().trim().equals("")
                    || !this.platformDownloadUrl.getText().trim().startsWith("http://")) {
                App.logger.warn("Please provide valid platform download URL");
                ProbeUtilCommands.getInstance().alert("Invalid platform download URL!",
                        "Please provide proper platform download URL.",
                        Alert.AlertType.ERROR, buttons, null);
                return false;
            }
        } else {
            if (this.platformUrl.getText().trim().equals("")
                    || !this.platformUrl.getText().trim().startsWith("http://")) {
                System.out.println("Entered in this");
                App.logger.warn("Please provide valid platform URL, " + this.platformUrl.getText());
                ProbeUtilCommands.getInstance().alert("Invalid platform URL!", "Please provide proper platform URL.",
                        Alert.AlertType.ERROR, buttons, null);
                return false;
            }
        }
        return true;
    }
}