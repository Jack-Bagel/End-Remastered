package com.teamremastered.endrem.config;

import com.nerjal.jsonlight.elements.JsonObject;
import com.nerjal.jsonlight.error.ChildNotFoundException;
import com.nerjal.jsonlight.error.JsonMappingException;
import com.nerjal.jsonlight.error.JsonParseException;
import com.nerjal.jsonlight.error.WritingException;
import com.nerjal.jsonlight.mapper.JsonMapper;
import com.nerjal.jsonlight.mapper.JsonUnmapper;
import com.nerjal.jsonlight.mapper.MapperProcessor;
import com.nerjal.jsonlight.mapper.UnMapperProcessor;
import com.nerjal.jsonlight.mapper.processor.ErrorHandlerProcessor;
import com.nerjal.jsonlight.serialization.json.JsonMapperParser;
import com.teamremastered.endrem.Constants;
import com.teamremastered.endrem.platform.Services;

import java.io.*;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

public class ConfigUtil {
    @Target(ElementType.FIELD)
    @Retention(RetentionPolicy.RUNTIME)
    @interface IntRange {
        int min();
        int max();
        int defaultValue();
    }
    @Target(ElementType.FIELD)
    @Retention(RetentionPolicy.RUNTIME)
    @interface AcceptCapitalizedName {}
    @Target(ElementType.FIELD)
    @Retention(RetentionPolicy.RUNTIME)
    @interface NoFailLog {}

    private static final MapperProcessor PROCESSOR = MapperProcessor.ProcessorBuilder.withDefaults()
            .withFieldAnnotationPostProcessor(IntRange.class, (entry, range) -> {
                Class<?> fieldType = entry.getFieldType();
                int i;
                if (entry.getInstance() == null) {
                    i = range.defaultValue();
                } else if (Number.class.isAssignableFrom(fieldType)) {
                    i = ((Number)entry.getInstance()).intValue();
                } else if (fieldType == int.class || fieldType == long.class) {
                    i = (int) entry.getInstance();
                } else {
                    return entry.keep();
                }
                if (i < range.min()) {
                    i = range.min();
                }
                if (i > range.max()) {
                    i = range.max();
                }
                return entry.replace(i);
            })
            .withFieldAnnotationProcessor(AcceptCapitalizedName.class, (entry, a) -> {
                if (!(entry.getParent() instanceof JsonObject parent)) return entry.keep();
                String upper = entry.getFieldName().toUpperCase();
                if (entry.getElement() == null && parent.contains(upper)) {
                    try {
                        return entry.replace(JsonMapper.map(entry.getFieldType(), parent.get(upper), parent, getProcessor()));
                    } catch (JsonMappingException | ChildNotFoundException ignored) {
                    }
                }
                return entry.keep();
            })
            .withErrorHandlerProcessor(NoFailLog.class, ErrorHandlerProcessor.of(Exception.class, (err, a, val) -> {
                Constants.LOGGER.error("An error arose whilst trying to load config from {}", val, err);
                return true;
            }))
            .build();

    private static MapperProcessor getProcessor() {
        return PROCESSOR;
    }

    private static final String configPath = Services.CONFIG_HELPER.configDirectoryPath() + File.pathSeparator
            + Services.CONFIG_HELPER.configFolderName() + File.pathSeparator;
    private static final String configName = Constants.MOD_ID + ".json5";
    private static final String oldConfigName = Constants.MOD_ID + ".json";
    private static EndRemConfig INSTANCE;

    public static EndRemConfig getERConfig() {
        if (INSTANCE == null) {
            create();
        }
        return INSTANCE;
    }

    private static void create() {
        if (INSTANCE != null) {
            return;
        }
        try {
            File configFolder = new File(configPath);
            File configFile = new File(configFolder, configName);

            if (!configFolder.exists()) {
                configFolder.mkdirs();
            } else if (!configFolder.isDirectory()) {
                Constants.LOGGER.error("Unable to access or create the configuration: name used by a non-directory ({})", configPath);
                INSTANCE = new EndRemConfig();
                return;
            }

            if (!configFile.exists()) {
                if (!tryLoadOldConfig(new File(configFolder, oldConfigName))) {
                    INSTANCE = new EndRemConfig();
                }
                writeConfig(configFile);
                return;
            } else if (configFile.isDirectory()) {
                Constants.LOGGER.error("Unable to write the configuration file: name used by a directory ({})", configFile);
                INSTANCE = new EndRemConfig();
                return;
            }

            loadConfig(configFile);
        } catch (IOException | JsonParseException | WritingException | JsonMappingException e) {
            INSTANCE = new EndRemConfig();
            Constants.LOGGER.error("An error occurred trying to read or write the configuration, using default values.", e);
        }
    }

    private static void writeConfig(File file) throws IOException, JsonMappingException, WritingException {
        try (FileWriter writer = new FileWriter(file)) {
            JsonMapperParser.JSON5.write(JsonUnmapper.serialize(INSTANCE, null, UnMapperProcessor.DEFAULT), writer);
        }
    }

    private static void loadConfig(File file) throws IOException, JsonParseException, JsonMappingException {
        try (FileReader reader = new FileReader(file)) {
            INSTANCE = JsonMapper.map(EndRemConfig.class, JsonMapperParser.JSON5.parse(reader), null, PROCESSOR);
        }
    }

    private static boolean tryLoadOldConfig(File file) {
        if (!file.exists()) {
            return false;
        }
        try (FileReader reader = new FileReader(file)) {
            INSTANCE = JsonMapper.map(EndRemConfig.class, JsonMapperParser.JSON5.parse(reader), null, PROCESSOR);
            return true;
        } catch (IOException | JsonParseException | JsonMappingException e) {
            return false;
        }
    }
}
