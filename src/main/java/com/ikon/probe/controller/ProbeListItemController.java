/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.controller;

import com.ikon.probe.App;
import com.ikon.probe.controller.ProbeAddOrUpdateFormPageController;
import com.ikon.probe.model.Callback;
import com.ikon.probe.model.Operation;
import com.ikon.probe.model.Probe;
import com.ikon.probe.util.ProbeRunner;
import com.ikon.probe.util.ProbeUtilCommands;
import com.ikon.probe.util.WindowManager;
import java.net.URL;
import java.util.ArrayList;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Insets;
import javafx.scene.Group;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.scene.layout.Border;
import javafx.scene.layout.BorderStroke;
import javafx.scene.layout.BorderStrokeStyle;
import javafx.scene.layout.BorderWidths;
import javafx.scene.layout.CornerRadii;
import javafx.scene.layout.HBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;
import javafx.stage.Stage;

public class ProbeListItemController
        implements Initializable {
    private Probe probe;
    private Operation reloadAllProbesListCallback;
    private ProbeRunner probeRunner;
    @FXML
    private HBox probeListItemNode;
    @FXML
    private Text probeName;
    @FXML
    private Group probeStatusIndicator;
    @FXML
    private Button btnRunProbe;
    @FXML
    private Button btnProbeLogs;
    @FXML
    private Button btnStopProbe;
    @FXML
    private Button btnProbeErrorLogs;

    @FXML
    void onBtnRunProbeClicked() {
        App.logger.info("Run probe button clicked: " + this.probe.toString());
        try {
            this.probeRunner.stop();
            this.probeRunner = null;
        } catch (Exception e) {
            App.logger.error(App.getStackTrace(e));
            this.probeRunner = new ProbeRunner(this.probe);
            Thread thread = new Thread(this.probeRunner);
            thread.setDaemon(true);
            thread.start();
            ProbeUtilCommands.getInstance().addProbeRunnerToTracker(this.probeRunner);
            this.btnRunProbe.setVisible(false);
            this.btnRunProbe.setManaged(false);
            this.btnProbeLogs.setVisible(true);
            this.btnProbeLogs.setManaged(true);
            this.btnProbeErrorLogs.setVisible(true);
            this.btnProbeErrorLogs.setManaged(true);
            this.btnStopProbe.setVisible(true);
            this.btnStopProbe.setManaged(true);
            this.setProbeStatusActive();
            return;
        }
        this.probeRunner = new ProbeRunner(this.probe);
        Thread thread = new Thread(this.probeRunner);
        thread.setDaemon(true);
        thread.start();
        ProbeUtilCommands.getInstance().addProbeRunnerToTracker(this.probeRunner);
        this.btnRunProbe.setVisible(false);
        this.btnRunProbe.setManaged(false);
        this.btnProbeLogs.setVisible(true);
        this.btnProbeLogs.setManaged(true);
        this.btnProbeErrorLogs.setVisible(true);
        this.btnProbeErrorLogs.setManaged(true);
        this.btnStopProbe.setVisible(true);
        this.btnStopProbe.setManaged(true);
        this.setProbeStatusActive();
    }

    @FXML
    void onBtnProbeLogsClicked() {
        App.logger.info("Probe logs button clicked: " + this.probe.toString());
        if (this.probeRunner != null) {
            this.probeRunner.showLogsWindow();
        }
    }

    @FXML
    void onBtnProbeErrorLogsClicked() {
        App.logger.info("Probe error logs button clicked: " + this.probe.toString());
        if (this.probeRunner != null) {
            this.probeRunner.showErrorLogsWindow();
        }
    }

    @FXML
    void onBtnStopProbeClicked() {
        App.logger.info("Stop probe button clicked: " + this.probe.toString());
        if (this.probeRunner != null) {
            this.probeRunner.stop();
            this.probeRunner.cancel();
            ProbeUtilCommands.getInstance().removeProbeRunnerFromTracker(this.probeRunner);
            this.probeRunner = null;
        }
        this.btnProbeLogs.setVisible(false);
        this.btnProbeLogs.setManaged(false);
        this.btnProbeErrorLogs.setVisible(false);
        this.btnProbeErrorLogs.setManaged(false);
        this.btnStopProbe.setVisible(false);
        this.btnStopProbe.setManaged(false);
        this.btnRunProbe.setVisible(true);
        this.btnRunProbe.setManaged(true);
        this.btnRunProbe.requestFocus();
        this.setProbeStatusInactive();
    }

    @FXML
    void onBtnEditProbeClicked() {
        App.logger.info("Edit probe button clicked: " + this.probe.toString());
        if (this.probeRunner != null) {
            ArrayList<ButtonType> buttons = new ArrayList<ButtonType>();
            buttons.add(ButtonType.OK);
            ProbeUtilCommands.getInstance().alert("Probe running.",
                    "The probe is currently running. Please stop it before you edit its configuration.",
                    Alert.AlertType.WARNING, buttons, null);
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(this.getClass().getResource("/fxml/probe_add_or_update_form_page.fxml"));
            Parent root = loader.load();
            ProbeAddOrUpdateFormPageController controller = loader.getController();
            controller.setControllForExistingProbe(this.probe, this.reloadAllProbesListCallback);
            Stage stage = new Stage();
            stage.getIcons().add(new Image(this.getClass().getResourceAsStream("/assets/ikon-logo.png")));
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Edit probe");
            stage.show();
            WindowManager.getInstance().addWindow(stage);
        } catch (Exception e) {
            App.logger.error("Can't open edit probe form.");
            App.logger.error(App.getStackTrace(e));
            return;
        }
    }

    @FXML
    void onBtnDeleteProbeClicked() {
        App.logger.info("Delete probe button clicked: " + this.probe.toString());
        ArrayList<ButtonType> buttons = new ArrayList<ButtonType>();
        buttons.add(ButtonType.YES);
        buttons.add(ButtonType.NO);
        ProbeUtilCommands.getInstance().alert(
                "Do you want to delete probe\nwith name '" + this.probe.getProbeName() + "'?", null,
                Alert.AlertType.CONFIRMATION, buttons,
                (buttonType) -> {
                    if (buttonType == ButtonType.YES) {
                        ProbeUtilCommands.getInstance().deleteProbe(this.probe);
                        ProbeUtilCommands.getInstance().deleteProbeFiles(this.probe);
                        if (this.reloadAllProbesListCallback != null) {
                            Callback callback = new Callback();
                            callback.execute(null, this.reloadAllProbesListCallback);
                        }
                    }
                });
    }

    public void initialize(URL location, ResourceBundle resources) {
        Color borderColor = Color.rgb(0, 0, 0, 0.2);
        BorderStroke[] tmp0 = new BorderStroke[1];
        tmp0[0] = new BorderStroke(borderColor, borderColor, borderColor, borderColor, BorderStrokeStyle.SOLID,
                BorderStrokeStyle.SOLID, BorderStrokeStyle.SOLID, BorderStrokeStyle.SOLID, CornerRadii.EMPTY,
                new BorderWidths(1), Insets.EMPTY);
        Border border = new Border(tmp0);
        this.probeListItemNode.setBorder(border);
        this.btnProbeLogs.setVisible(false);
        this.btnProbeLogs.setManaged(false);
        this.btnProbeErrorLogs.setVisible(false);
        this.btnProbeErrorLogs.setManaged(false);
        this.btnStopProbe.setVisible(false);
        this.btnStopProbe.setManaged(false);
        this.setProbeStatusInactive();
    }

    public void setInfo(Probe probe, Operation reloadAllProbesListCallback) {
        this.probe = probe;
        this.probeName.setText(probe.getProbeName());
        this.reloadAllProbesListCallback = reloadAllProbesListCallback;
    }

    public Node getNode() {
        return this.probeListItemNode;
    }

    public void close() {
        this.onBtnStopProbeClicked();
    }

    private void setProbeStatusActive() {
        SVGPath path = new SVGPath();
        path.setContent(
                "m 64.558332,44.511906 a 6.3499999,6.3499999 0 0 1 -6.35,6.35 6.3499999,6.3499999 0 0 1 -6.35,-6.35 6.3499999,6.3499999 0 0 1 6.35,-6.35 6.3499999,6.3499999 0 0 1 6.35,6.35 z");
        path.setStyle(
                "fill:#e14a3e;fill-opacity:1;stroke:none;stroke-width:0.66499996;stroke-miterlimit:4;stroke-dasharray:none;stroke-opacity:1");
        path.setFill(Color.rgb(51, 169, 85));
        Node[] tmp0 = new Node[1];
        tmp0[0] = path;
        Group svgGroup = new Group(tmp0);
        this.probeStatusIndicator.getChildren().clear();
        this.probeStatusIndicator.getChildren().add(svgGroup);
    }

    private void setProbeStatusInactive() {
        SVGPath path = new SVGPath();
        path.setContent(
                "m 64.558332,44.511906 a 6.3499999,6.3499999 0 0 1 -6.35,6.35 6.3499999,6.3499999 0 0 1 -6.35,-6.35 6.3499999,6.3499999 0 0 1 6.35,-6.35 6.3499999,6.3499999 0 0 1 6.35,6.35 z");
        path.setStyle(
                "fill:#e14a3e;fill-opacity:1;stroke:none;stroke-width:0.66499996;stroke-miterlimit:4;stroke-dasharray:none;stroke-opacity:1");
        path.setFill(Color.rgb(225, 74, 62));
        Node[] tmp0 = new Node[1];
        tmp0[0] = path;
        Group svgGroup = new Group(tmp0);
        this.probeStatusIndicator.getChildren().clear();
        this.probeStatusIndicator.getChildren().add(svgGroup);
    }
}
