/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe;

import com.ikon.probe.util.ProbeUtilCommands;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.ArrayList;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class App
        extends Application {
    private static Stage stage;
    public static final Logger logger = LoggerFactory.getLogger(App.class);

    public void start(Stage s) throws IOException {
        stage = s;
        ProbeUtilCommands probeUtilCommands = ProbeUtilCommands.getInstance();
        String resourceDirectory = probeUtilCommands.getResourceDirectory();
        File lockFile = new File(resourceDirectory + File.separator + "probe.lock");
        try {
            if (lockFile.createNewFile()) {
                lockFile.deleteOnExit();
                App.setRoot("all_probes_list_page", "IKON Probe");
            } else {
                logger.info("Another instance of probe launcher is already running.");
                ArrayList<ButtonType> buttons = new ArrayList<ButtonType>();
                buttons.add(ButtonType.OK);
                ProbeUtilCommands.getInstance().alert("Another instance of probe is already running.", null,
                        Alert.AlertType.ERROR, buttons, null);
            }
        } catch (IOException e) {
            logger.error(App.getStackTrace(e));
            return;
        }
    }

    static void setRoot(String fxml) throws IOException {
        stage.getIcons().add(new Image(App.class.getResourceAsStream("/assets/ikon-logo.png")));
        App.setRoot(fxml, stage.getTitle());
    }

    static void setRoot(String fxml, String title) throws IOException {
        Scene scene = new Scene(App.loadFXML(fxml));
        stage.getIcons().add(new Image(App.class.getResourceAsStream("/assets/ikon-logo.png")));
        stage.setTitle(title);
        stage.setScene(scene);
        stage.show();
        stage.setOnCloseRequest(event -> {
            Platform.exit();
            System.exit(0);
        });
    }

    private static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(App.class.getResource("/fxml/" + fxml + ".fxml"));
        return fxmlLoader.load();
    }

    public static void main(String[] args) {
        ProbeUtilCommands probeUtilCommands = ProbeUtilCommands.getInstance();
        App.launch(args);
        try {
            probeUtilCommands.close();
        } catch (Exception e) {
            logger.error(App.getStackTrace(e));
            return;
        }
    }

    public static final String getStackTrace(Exception exception) {
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        exception.printStackTrace(pw);
        String exceptionStackTrace = sw.toString();
        return exception.getMessage() + "\n" + exceptionStackTrace;
    }
}
