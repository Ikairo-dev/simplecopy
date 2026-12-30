package com.ikairo;

import com.ikairo.config.SimpleCopyConfigManager;
import net.fabricmc.api.ModInitializer;

public class SimpleCopy implements ModInitializer {


    @Override
    public void onInitialize() {
        SimpleCopyConfigManager.load();
    }
}
