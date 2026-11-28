package com.startupmanager;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
public class Storage {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();
    private static final Path STORAGE_DIRECTORY = Path.of(
            System.getProperty("user.home"),
            ".startupmanager"
    );
    private static final Path STORAGE_FILE =
            STORAGE_DIRECTORY.resolve("applications.json");
    public static void saveApplications(ArrayList<StartupApp> applications)
            throws IOException {
        //create the storage folder if it doesnt exist
        Files.createDirectories(STORAGE_DIRECTORY);
        //convert the app list into JSON
        String json =GSON.toJson(applications);
        //writes the JSON data to the file
        Files.writeString(STORAGE_FILE, json);
    }



    public static ArrayList<StartupApp> loadApplications()
            throws IOException {
        //return an empty list if no saved file exists
        if (!Files.exists(STORAGE_FILE)) {
            return new ArrayList<>();
        }
        //read the saved JSON data
        String json = Files.readString(STORAGE_FILE);
        Type listType = new TypeToken<ArrayList<StartupApp>>() {
        }.getType();
        ArrayList<StartupApp> applications =GSON.fromJson(json, listType);
        //if the JSON file is empty, return new array
        if (applications== null) {
            return new ArrayList<>();
        }
        return applications;
    }
}
