package com.simats.gcode.gcode;

public class GCodeRepository {
    private static GCodeRepository instance;
    private String currentGCode;

    private GCodeRepository() {}

    public static synchronized GCodeRepository getInstance() {
        if (instance == null) {
            instance = new GCodeRepository();
        }
        return instance;
    }

    public void setGCode(String gcode) {
        this.currentGCode = gcode;
    }

    public String getGCode() {
        return currentGCode;
    }

    public void clear() {
        currentGCode = null;
    }
}
