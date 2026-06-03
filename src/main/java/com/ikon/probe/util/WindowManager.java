/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.util;

import java.util.ArrayList;

import javafx.application.Platform;
import javafx.stage.Stage;

public class WindowManager {
    private static WindowManager single_instance;
    private ArrayList<Stage> windowsList = new ArrayList<>();

    private WindowManager() {
    }

    public static synchronized WindowManager getInstance() {
        if (single_instance == null) {
            single_instance = new WindowManager();
        }
        return single_instance;
    }

    public void addWindow(Stage stage) {
        stage.setOnCloseRequest(event -> Platform.exit());
        this.windowsList.add(stage);
    }

    public void closeAllWindows() {
        for (int i = 0; i < this.windowsList.size(); i++) {
            ((Stage) this.windowsList.get(i)).close();
        }
    }
}
