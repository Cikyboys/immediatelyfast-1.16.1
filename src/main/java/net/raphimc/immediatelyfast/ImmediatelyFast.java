/*
 * ImmediatelyFast - https://github.com/RaphiMC/ImmediatelyFast
 * Copyright (C) 2023 RK_01/RaphiMC and contributors
 * Modified in December 2026: backported to Minecraft 1.16.1.
 * Licensed under the GNU LGPL, version 3 or later. See LICENSE.
 */
package net.raphimc.immediatelyfast;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.File;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public final class ImmediatelyFast {

    public static final Logger LOGGER = LogManager.getLogger("ImmediatelyFast");
    public static ImmediatelyFastConfig config;

    private ImmediatelyFast() {
    }

    // Called by the mixin plugin, before any Minecraft class is loaded
    public static void loadConfig() {
        final File file = new File(FabricLoader.getInstance().getConfigDir().toFile(), "immediatelyfast.json");
        if (file.exists()) {
            try (Reader reader = Files.newBufferedReader(file.toPath(), StandardCharsets.UTF_8)) {
                config = new Gson().fromJson(reader, ImmediatelyFastConfig.class);
            } catch (Throwable e) {
                LOGGER.error("Failed to load config. Resetting it.", e);
            }
        }
        if (config == null) {
            config = new ImmediatelyFastConfig();
        }
        try (Writer writer = Files.newBufferedWriter(file.toPath(), StandardCharsets.UTF_8)) {
            new GsonBuilder().setPrettyPrinting().create().toJson(config, writer);
        } catch (Throwable e) {
            LOGGER.error("Failed to save config.", e);
        }
    }

}
