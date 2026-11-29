package com.startupmanager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
public class WindowsStartup {
    private static final Path STARTUP_FOLDER = Path.of(
            System.getenv("APPDATA"), "Microsoft", "Windows", "Start Menu", "Programs", "Startup");
    public static void updateStartup(
            ArrayList<StartupApp> applications
    ) throws IOException {
        //Makes sure the windows startup folder exists
        Files.createDirectories(STARTUP_FOLDER);
        //removes previously generated launchers
        try (var files =Files.list(STARTUP_FOLDER)) {
            files.filter(path -> path.getFileName().toString().startsWith("StartupManager_") && path.toString().endsWith(".bat")).forEach(path -> {
                try {
                    Files.deleteIfExists(path);
                } catch (IOException e) {
                    throw new RuntimeException(e);
                }
            });
        }



        //create launchers for the selected application
        for (StartupApp app : applications) {
            if (!app.isEnabled()) {
                continue;
            }
            Path executable = Path.of(app.getExecutablePath());
            if (!Files.isRegularFile(executable)) {
                continue;
            }
            //make a new file name each time
            String fileName = "StartupManager_" +Integer.toHexString(app.getExecutablePath().hashCode()) + ".bat";
            Path launcher = STARTUP_FOLDER.resolve(fileName);
            String executablePath = executable.toString().replace("%", "%%");
            String batchContent = "@echo off\n" + "start \"\" \"" + executablePath + "\"\n";
            Files.writeString(launcher, batchContent);
        }
    }
}
