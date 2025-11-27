package com.jam.backend.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.core.exc.StreamReadException;
import com.fasterxml.jackson.databind.DatabindException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jam.backend.Entities.UserPreferences;

public class PreferenceService {
    private String json_path;
    private UserPreferences preferences = null;

    public PreferenceService(String json_path) {
        this.json_path = json_path;
    }

    public UserPreferences getOrCreatePreferences() {
        if (this.preferences != null) {
            return this.preferences;
        }

        ObjectMapper objectMapper = new ObjectMapper();

        try {
            File json_file = new File(this.json_path);

            this.preferences = objectMapper.readValue(json_file, UserPreferences.class);
            
            return this.preferences;
        } catch (InvalidPathException | StreamReadException | DatabindException e) {
            this.preferences = new UserPreferences();

            try {
                objectMapper.writeValue(new File(this.json_path), this.preferences);
            } catch (Exception ee) {
                ee.printStackTrace();

                return null;
            }
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
        return null;
    }
}
