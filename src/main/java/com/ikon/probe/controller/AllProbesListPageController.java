/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.controller;

import com.ikon.probe.App;
import com.ikon.probe.controller.ProbeAddOrUpdateFormPageController;
import com.ikon.probe.controller.ProbeListItemController;
import com.ikon.probe.model.Operation;
import com.ikon.probe.model.Probe;
import com.ikon.probe.util.ProbeUtilCommands;
import com.ikon.probe.util.WindowManager;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.ResourceBundle;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.Image;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AllProbesListPageController
        implements Initializable {
    @FXML
    private Button btnAddProbe;

    @FXML
    private VBox probesListVBox;

    @FXML
    void onBtnAddProbeClicked() {
        App.logger.info("Button Add new probe clicked");
        try {
            FXMLLoader loader = new FXMLLoader(this.getClass().getResource("/fxml/probe_add_or_update_form_page.fxml"));
            Parent root = loader.load();
            ProbeAddOrUpdateFormPageController controller = loader.getController();
            Operation reloadAllProbesListCallback = (obj) -> this.fetchAllProbes();
            controller.setControllForNewProbe(reloadAllProbesListCallback);
            Stage stage = new Stage();
            stage.getIcons().add(new Image(this.getClass().getResourceAsStream("/assets/ikon-logo.png")));
            Scene scene = new Scene(root);
            stage.setScene(scene);
            stage.setTitle("Add new probe");
            stage.show();
            WindowManager.getInstance().addWindow(stage);
        } catch (Exception e) {
            App.logger.error("Can't open add new probe form.");
            App.logger.error(App.getStackTrace(e));
            return;
        }
    }

    public void initialize(URL location, ResourceBundle resources) {
        this.fetchAllProbes();
        this.probesListVBox.requestFocus();
    }

    public Object fetchAllProbes() {
        ArrayList<Probe> probesList = ProbeUtilCommands.getInstance().getAllProbesList();
        this.probesListVBox.getChildren().clear();
        if (probesList.size() > 0) {
            for (Probe element : probesList) {
                try {
                    FXMLLoader loader = new FXMLLoader(this.getClass().getResource("/fxml/probe_list_item.fxml"));
                    Parent customItem = loader.load();
                    ProbeListItemController controller = loader.getController();
                    Operation reloadAllProbesListCallback = (obj) -> this.fetchAllProbes();
                    controller.setInfo(element, reloadAllProbesListCallback);
                    this.probesListVBox.getChildren().add(customItem);
                } catch (IOException e) {
                    App.logger.error(App.getStackTrace(e));
                }
            }
        } else {
            try {
                Node noProbeAddedYetNode = (Node) new FXMLLoader(
                        this.getClass().getResource("/fxml/no_probe_added_yet_view.fxml")).load();
                this.probesListVBox.getChildren().clear();
                this.probesListVBox.getChildren().add(noProbeAddedYetNode);
            } catch (IOException e) {
                App.logger.error(App.getStackTrace(e));
                App.logger.info("No probes added.");
            }
        }
        return null;
    }
}
