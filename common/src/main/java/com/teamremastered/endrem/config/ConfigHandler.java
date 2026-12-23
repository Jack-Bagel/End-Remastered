package com.teamremastered.endrem.config;

public class ConfigHandler {
    private static final EndRemConfig END_REM_CONFIG = ConfigUtil.getERConfig();

    public static final boolean USE_EYE_OF_ENDER = END_REM_CONFIG.use_eye_of_ender;
    public static final boolean THROW_EYE_OF_ENDER = END_REM_CONFIG.throw_eye_of_ender;
    public static final boolean FRAME_HAS_RANDOM_EYE = END_REM_CONFIG.frame_has_random_eye;
    public static final boolean HIDE_DESCRIPTION = END_REM_CONFIG.hide_description;
    public static final int EYE_BREAK_PROBABILITY = END_REM_CONFIG.eye_break_probability;
}