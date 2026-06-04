/*
 * Decompiled with https://jar.tools
 */
package com.ikon.probe.util;

import com.ikon.probe.App;
import com.ikon.probe.model.Probe;
import com.ikon.probe.task.ZipExtractor;

import ch.qos.logback.core.net.SyslogOutputStream;

// import com.ikon.probe.util.Database;
// import com.ikon.probe.util.ProbeRunner;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.ObjectOutputStream;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.image.Image;
import javafx.stage.Stage;
import org.apache.commons.configuration2.INIConfiguration;
import org.apache.commons.configuration2.ex.ConfigurationException;
import org.apache.commons.io.FileUtils;

public class ProbeUtilCommands implements AutoCloseable {

    private static ProbeUtilCommands single_instance = null;
    private final INIConfiguration configuration = new INIConfiguration();
    private final String probesDirectoryPath;
    private final String userSpecificIkonDirectoryPath;
    private final Database database;
    private final ArrayList<ProbeRunner> runningProbesList = new ArrayList<ProbeRunner>();

    private ProbeUtilCommands() throws FileNotFoundException {
        System.out.println("Inside ProbeUtilCommands class");
        this.initializeConfiguration();
        this.probesDirectoryPath = System.getProperty("user.home") + File.separator + ".ikon" + File.separator
                + "probes" + File.separator;
        this.userSpecificIkonDirectoryPath = System.getProperty("user.home") + File.separator + ".ikon"
                + File.separator;
        File resourceDirectory = new File(this.probesDirectoryPath);
        try {
            FileUtils.forceMkdir(resourceDirectory);
            App.logger.info("Probe resource directory created successfully.");
        } catch (IOException e) {
            App.logger.error("Error creating probes resource directory.");
            App.logger.error(App.getStackTrace(e));
            System.exit(-1);
            File nodejsDirectory = new File(this.probesDirectoryPath + File.separator + "nodejs");
            if (!nodejsDirectory.exists()) {
                long nodejsPackageSize = this.getConfiguration().getSection("template").getLong("NODE_PACKAGE_SIZE",
                        0L);
                String nodejsTemplatePath = this.getConfiguration().getSection("template")
                        .getString("NODE_PACKAGE_PATH", ".." + File.separator + "nodejs.zip");
                String nodejsDestinationPath = this.probesDirectoryPath;
                ZipExtractor zipExtractor = new ZipExtractor();
                zipExtractor.setConfiguration(nodejsTemplatePath, nodejsDestinationPath, nodejsPackageSize);
                new Thread(zipExtractor).start();
            }
            this.database = Database.getInstance(this.probesDirectoryPath);
            this.initializeProbeTable();
            App.logger.info("Probe Utils Initialized");
            return;
        }
        File nodejsDirectory = new File(this.probesDirectoryPath + File.separator + "nodejs");
        if (!nodejsDirectory.exists()) {
            long nodejsPackageSize = this.getConfiguration().getSection("template").getLong("NODE_PACKAGE_SIZE", 0L);
            String nodejsTemplatePath = this.getConfiguration().getSection("template").getString("NODE_PACKAGE_PATH",
                    ".." + File.separator + "nodejs.zip");
            String nodejsDestinationPath = this.probesDirectoryPath;
            ZipExtractor zipExtractor = new ZipExtractor();
            zipExtractor.setConfiguration(nodejsTemplatePath, nodejsDestinationPath, nodejsPackageSize);
            new Thread(zipExtractor).start();
        }
        this.database = Database.getInstance(this.probesDirectoryPath);
        this.initializeProbeTable();
        App.logger.info("Probe Utils Initialized");
    }

    public static synchronized ProbeUtilCommands getInstance() {
        if (single_instance == null) {
            try {
                single_instance = new ProbeUtilCommands();
            } catch (FileNotFoundException e) {
                App.logger.error("Error initializing ProbeUtilCommands.");
                App.logger.error(App.getStackTrace(e));
                System.exit(-1);
            }
        }
        return single_instance;
    }

    public String getResourceDirectory() {
        return this.probesDirectoryPath;
    }

    public String getUserSpecificIkonDirectory() {
        return this.userSpecificIkonDirectoryPath;
    }

    public INIConfiguration getConfiguration() {
        return this.configuration;
    }

    private void initializeConfiguration() throws FileNotFoundException {
        String configurationFilePath = ".." + File.separator + "configuration.ini";
        FileReader fileReader = new FileReader(configurationFilePath);
        try {
            this.configuration.read(fileReader);
            fileReader.close();
        } catch (ConfigurationException | IOException e) {
            e.printStackTrace();
        }
    }

    private void initializeProbeTable() {
        try {
            Statement stmt = this.database.createStatement();
            String query = "CREATE TABLE IF NOT EXISTS probes (\r\n\tid VARCHAR(40) PRIMARY KEY NOT NULL,\r\n\tprobe_id VARCHAR(40) NOT NULL,\r\n\tprobe_name VARCHAR(255),\r\n\tprobe_path VARCHAR(1000),\r\n\tplatform_url VARCHAR(1000),\r\n\tis_platform_url_used BOOLEAN DEFAULT TRUE,\r\n\tplatform_rest_url VARCHAR(1000),\r\n\tplatform_upload_url VARCHAR(1000),\r\n\tplatform_download_url VARCHAR(1000)\r\n);";
            stmt.executeUpdate(query);
            stmt.close();
        } catch (SQLException e) {
            App.logger.error(App.getStackTrace(e));
            return;
        }
    }

    public Probe addNewProbe(Probe probe) {
        String id = probe.getId();
        if (id == null) {
            id = UUID.randomUUID().toString();
        }
        String probeId = probe.getProbeId();
        String probeName = probe.getProbeName();
        String probePath = probe.getProbePath();
        String platformUrl = probe.getPlatformUrl();
        boolean isPlatformUrlUsed = probe.isPlatformUrlUsed();
        String platformRestUrl = probe.getPlatformRestUrl();
        String platformUploadUrl = probe.getPlatformUploadUrl();
        String platformDownloadUrl = probe.getPlatformDownloadUrl();
        String insertQuery = "INSERT INTO probes (id, probe_id, probe_name, probe_path, platform_url, is_platform_url_used, platform_rest_url, platform_upload_url, platform_download_url)\r\nVALUES('"
                + id + "','" + probeId + "','" + probeName + "','" + probePath + "','" + platformUrl + "',"
                + isPlatformUrlUsed + ",'" + platformRestUrl + "','" + platformUploadUrl + "','" + platformDownloadUrl
                + "');";
        App.logger.info("Query: " + insertQuery);
        try {
            Statement stmt = this.database.createStatement();
            stmt.executeUpdate(insertQuery);
            App.logger.info("Probe added");
            stmt.close();
        } catch (SQLException e) {
            App.logger.error("Unable to add probe.");
            App.logger.error(App.getStackTrace(e));
            return null;
        }
        return probe;
    }

    public Probe updateProbe(Probe probe) {
        if (probe == null || probe.getId() == null) {
            return null;
        }
        String id = probe.getId();
        String probeId = probe.getProbeId();
        String probeName = probe.getProbeName();
        String platformUrl = probe.getPlatformUrl();
        boolean isPlatformUrlUsed = probe.isPlatformUrlUsed();
        String platformRestUrl = probe.getPlatformRestUrl();
        String platformUploadUrl = probe.getPlatformUploadUrl();
        String platformDownloadUrl = probe.getPlatformDownloadUrl();
        String updateQuery = "UPDATE probes SET probe_id = '" + probeId + "', probe_name = '" + probeName
                + "', platform_url = '" + platformUrl + "', is_platform_url_used = " + isPlatformUrlUsed
                + ", platform_rest_url = '" + platformRestUrl + "', platform_upload_url = '" + platformUploadUrl
                + "', platform_download_url = '" + platformDownloadUrl + "' WHERE id = '" + id + "';";
        try {
            Statement stmt = this.database.createStatement();
            int rowCount = stmt.executeUpdate(updateQuery);
            stmt.close();
            if (rowCount == 0) {
                return null;
            }
        } catch (SQLException e) {
            App.logger.error("Unable to update probe: " + String.valueOf(probe));
            App.logger.error(App.getStackTrace(e));
            return null;
        }
        return probe;
    }

    public Probe deleteProbe(Probe probe) {
        if (probe == null || probe.getId() == null) {
            return null;
        }
        String id = probe.getId();
        String deleteQuery = "DELETE FROM probes WHERE id = '" + id + "';";
        try {
            Statement stmt = this.database.createStatement();
            int rowCount = stmt.executeUpdate(deleteQuery);
            stmt.close();
            if (rowCount == 0) {
                return null;
            }
        } catch (SQLException e) {
            App.logger.error("Unable to delete probe: " + String.valueOf(probe));
            App.logger.error(App.getStackTrace(e));
            return null;
        }
        return probe;
    }

    public ArrayList<Probe> getAllProbesList() {
        ArrayList<Probe> probeList = new ArrayList<Probe>();
        try {
            Statement stmt = this.database.createStatement();
            String allProbesListQuery = "SELECT * FROM probes";
            ResultSet rs = stmt.executeQuery(allProbesListQuery);
            while (rs.next()) {
                String id = rs.getString("id");
                String probeId = rs.getString("probe_id");
                String probeName = rs.getString("probe_name");
                String probePath = rs.getString("probe_path");
                String platformUrl = rs.getString("platform_url");
                boolean isPlatformUrlUsed = rs.getBoolean("is_platform_url_used");
                String platformRestUrl = rs.getString("platform_rest_url");
                String platformUploadUrl = rs.getString("platform_upload_url");
                String platformDownloadUrl = rs.getString("platform_download_url");
                Probe probe = new Probe(probeId, probeName, platformUrl);
                probe.setId(id);
                probe.setProbePath(probePath);
                probe.setPlatformUrl(platformUrl);
                probe.setPlatformUrlUsed(isPlatformUrlUsed);
                probe.setPlatformRestUrl(platformRestUrl);
                probe.setPlatformUploadUrl(platformUploadUrl);
                probe.setPlatformDownloadUrl(platformDownloadUrl);
                probeList.add(probe);
            }
            rs.close();
            stmt.close();
        } catch (SQLException e) {
            App.logger.error("Unable to fetch probes details from database.");
            App.logger.error(App.getStackTrace(e));
            return probeList;
        }
        return probeList;
    }

    public void initializeProbeConfigurationFiles(Probe probe) {
        String applicationPropertiesFilePath = probe.getProbePath() + File.separator + "lib" + File.separator
                + "application.properties";
        try {
            File file = new File(applicationPropertiesFilePath);
            BufferedReader reader = new BufferedReader(new FileReader(file));
            StringBuilder content = new StringBuilder();
            String tmp0 = reader.readLine();
            String line = tmp0;
            while (tmp0 != null) {
                if (line.startsWith("platform.rest.url=")) {
                    line = "platform.rest.url=" + probe.getPlatformRestUrl();
                    App.logger.info(line);
                } else {
                    if (line.startsWith("platform.upload.url=")) {
                        line = "platform.upload.url=" + probe.getPlatformUploadUrl();
                        App.logger.info(line);
                    } else {
                        if (line.startsWith("platform.download.url=")) {
                            line = "platform.download.url=" + probe.getPlatformDownloadUrl();
                            App.logger.info(line);
                        } else {
                            if (line.startsWith("probe.key=")) {
                                line = "probe.key=" + probe.getProbeId();
                                App.logger.info(line);
                            }
                        }
                    }
                }
                content.append(line).append("\n");
            }
            reader.close();
            FileWriter writer = new FileWriter(file);
            writer.write(content.toString());
            writer.close();
        } catch (IOException e) {
            App.logger.error(App.getStackTrace(e));
            String probeRunBatchFilePath = probe.getProbePath() + File.separator + "bin" + File.separator + "run.bat";
            File file = new File(probeRunBatchFilePath);
            BufferedReader reader;
            try {
                reader = new BufferedReader(new FileReader(file));
                StringBuilder content = new StringBuilder();
                String tmp1 = reader.readLine();
                String line = tmp1;
                while (tmp1 != null) {
                    if (line.startsWith("title ")) {
                        line = "title " + probe.getProbeName() + " - (" + probe.getId() + ")";
                        App.logger.info(line);
                    }
                    content.append(line).append("\n");
                }
            } catch (IOException e1) {
                e1.printStackTrace();
            }
        }
        String probeRunBatchFilePath = probe.getProbePath() + File.separator + "bin" + File.separator + "run.bat";
        try {
            File file = new File(probeRunBatchFilePath);
            BufferedReader reader = new BufferedReader(new FileReader(file));
            StringBuilder content = new StringBuilder();
            String tmp2 = reader.readLine();
            String line = tmp2;
            while (tmp2 != null) {
                if (line.startsWith("title ")) {
                    line = "title " + probe.getProbeName() + " - (" + probe.getId() + ")";
                    App.logger.info(line);
                }
                content.append(line).append("\n");
            }
            reader.close();
            FileWriter writer = new FileWriter(file);
            writer.write(content.toString());
            writer.close();
        } catch (IOException e) {
            App.logger.error(App.getStackTrace(e));
            return;
        }
    }

    public void deleteProbeFiles(Probe probe) {
        String probePath = probe.getProbePath();
        try {
            File file = new File(probePath);
            if (file.exists()) {
                if (file.isDirectory()) {
                    FileUtils.deleteDirectory(file);
                } else {
                    FileUtils.delete(file);
                }
                App.logger.info("Probe files deleted successfully.");
            } else {
                App.logger.warn("Probe files not found.");
            }
        } catch (IOException e) {
            App.logger.error("Cannot delete probe files.");
            App.logger.error(App.getStackTrace(e));
            return;
        }
    }

    public Long calculateTotalSizeOfZip(File zipFile) {
        Long totalSize = 0L;
        try {
            ZipFile zip = new ZipFile(zipFile);
            for (ZipEntry entry : Collections.list(zip.entries())) {
                totalSize = totalSize.longValue() + entry.getSize();
            }
            zip.close();
        } catch (Exception e) {
            App.logger.error(e.getMessage());
            e.printStackTrace();
            return totalSize;
        }
        return totalSize;
    }

    public void addProbeRunnerToTracker(ProbeRunner probeRunner) {
        if (probeRunner != null) {
            this.runningProbesList.add(probeRunner);
        }
    }

    public void removeProbeRunnerFromTracker(ProbeRunner probeRunner) {
        this.runningProbesList.remove(probeRunner);
    }

    public void saveObjectToFile(String filePath, Object data) throws Exception {
        File file = new File(filePath);
        if (file.exists() && file.isDirectory()) {
            throw new Exception("Can't write data on a folder.");
        }
        FileOutputStream fileOut = new FileOutputStream(file);
        ObjectOutputStream objOutStream = new ObjectOutputStream(fileOut);
        objOutStream.writeObject(data);
        objOutStream.close();
    }

    public void alert(String title, String message, Alert.AlertType alertType, ArrayList<ButtonType> buttonsList,
            Consumer<? super ButtonType> action) {
        Alert alert = new Alert(alertType, message, new ButtonType[0]);
        alert.getButtonTypes().setAll(buttonsList);
        Image icon = new Image(this.getClass().getResourceAsStream("/assets/ikon-logo.png"));
        Stage alertDialogStage = (Stage) alert.getDialogPane().getScene().getWindow();
        if (alertDialogStage != null) {
            alertDialogStage.getIcons().add(icon);
        }
        alert.setHeaderText(title);
        if (action == null) {
            alert.show();
        } else {
            alert.showAndWait().ifPresent(action);
        }
    }

    public void close() throws Exception {
        for (ProbeRunner probeRunner : this.runningProbesList) {
            if (probeRunner == null)
                continue;
            probeRunner.stop();
        }
        this.database.close();
    }
}
