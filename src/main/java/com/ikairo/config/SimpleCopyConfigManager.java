package com.ikairo.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.item.Item;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;


import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;

public class SimpleCopyConfigManager {
    private static final File CONFIG_FILE = new File("config/simplecopy.json5");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static Config config;

    public static void load() {
        if (CONFIG_FILE.exists()) {
            try (Reader reader = new FileReader(CONFIG_FILE)){
                config = GSON.fromJson(reader, Config.class);
            } catch (IOException e) {
                e.printStackTrace();
            }

            //validate required material is valid item, default to book
            Item mat = Registries.ITEM.get(Identifier.tryParse(config.requiredMaterial));
            if(Registries.ITEM.getRawId(mat) == 0) {
                config.requiredMaterial = "minecraft:book";
            }
        } else {
            config = new Config();
            save();
        }
    }

    public static void save() {
        try (Writer writer = new FileWriter(CONFIG_FILE)) {
            //validate required material is valid item, default to book
            Item mat = Registries.ITEM.get(Identifier.tryParse(config.requiredMaterial));
            if(Registries.ITEM.getRawId(mat) == 0) {
                config.requiredMaterial = "minecraft:book";
            }
            GSON.toJson(config, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static Config getConfig () {
        return config;
    }

    public static class Config {
        public double levelMultiplier = 1;
        public double baseExperienceCost = 1;
        public boolean allowTreasureEnchants = true;
        public boolean allowLowLevelEnchants = true;
        public String requiredMaterial = "minecraft:book";
        public int requiredMaterialAmount = 1;
    }
}
