package com.ikairo.config;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.tooltip.Tooltip;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.MultilineTextWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.function.Consumer;
import java.util.function.Function;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new SimpleCopyConfigScreen(parent);
    }

    static class SimpleCopyConfigScreen extends Screen{
        private final Screen parent;
        SimpleCopyConfigManager.Config config = SimpleCopyConfigManager.getConfig();

        TextFieldWidget reqMat;

        protected SimpleCopyConfigScreen(Screen parent) {
            super(Text.literal("Simple Copy Configuration"));
            this.parent = parent;
        }

        @Override
        protected void init () {

            int centerX = this.width/2;

            //Treasure Enchant Toggle
            addDrawableChild(ButtonWidget.builder(Text.literal("Treasure Enchants: " + (config.allowTreasureEnchants ? "ON" : "OFF")), btn -> {
                config.allowTreasureEnchants = !config.allowTreasureEnchants;
                btn.setMessage(Text.literal("Treasure Enchants: " + (config.allowTreasureEnchants ? "ON" : "OFF")));
            }).dimensions(centerX-155, 20, 150, 20)
                    .tooltip(Tooltip.of(Text.literal("Toggles whether treasure enchants can be duplicated"))).build());

            //Low-Level Enchant Toggle
            addDrawableChild(ButtonWidget.builder(Text.literal("Low-level Enchants: " + (config.allowLowLevelEnchants ? "ON" : "OFF")), btn -> {
                config.allowLowLevelEnchants = !config.allowLowLevelEnchants;
                btn.setMessage(Text.literal("Low-level Enchants: " + (config.allowLowLevelEnchants ? "ON" : "OFF")));
            }).dimensions(centerX+5, 20, 150, 20)
                    .tooltip(Tooltip.of(Text.literal("Toggles whether enchants lower than maximum level can be duplicated.\n\ne.g. Smite I, Feather Falling III, Protection II"))).build());

            //XP Base Slider
            addDrawableChild(createSlider(centerX-155, 45, 150, 20, 0, 30, config.baseExperienceCost, true,
                    v -> config.baseExperienceCost = v,
                    v -> Text.literal("Base Cost: " + Math.round(v))));

            //XP Multiplier Slider
            addDrawableChild(createSlider(centerX+5, 45, 150, 20, 0, 10, config.levelMultiplier, false,
                    v -> config.levelMultiplier = v,
                    v -> Text.literal("Level Multiplier: " + v)));

            //Material Amount Slider
            addDrawableChild(createSlider(centerX-155, 70, 150, 20, 0, 64, config.requiredMaterialAmount, true,
                    v -> config.requiredMaterialAmount = (int) Math.round(v),
                    v -> Text.literal("Required Materials: " + Math.round(v))));

            //Required Material Label
            addDrawableChild(new MultilineTextWidget(centerX-155,100, Text.literal("Required Material"), this.textRenderer));

            //Required Material Text Field
            reqMat = new TextFieldWidget(this.textRenderer, centerX-155, 111, 310, 20, Text.literal("minecraft:book"));
            reqMat.setText(config.requiredMaterial);
            addDrawableChild(reqMat);

            //Done Button
            addDrawableChild(ButtonWidget.builder(Text.literal("Done"), btn -> {
                applyChanges();
                this.client.setScreen(parent);
            }).dimensions(centerX-100, this.height-40, 200, 20).build());
        }

        private void applyChanges() {
            config.requiredMaterial = reqMat.getText();
            SimpleCopyConfigManager.save();
        }

        private SliderWidget createSlider(int x, int y, int w, int h, int min, int max, double initial, boolean round,
                                          Consumer<Double> onChange, Function<Double, Text> labelProvider) {
            double norm = (initial - min) / (max - min);

            return new SliderWidget(x,y,w,h,labelProvider.apply(initial), norm) {

                @Override
                protected void updateMessage() {
                    double current = this.value * (max-min) + min;
                    current = (double)Math.round(current*100) / 100;
                    if (round) {
                        current = Math.round(current);
                    }
                    this.setMessage(labelProvider.apply(current));
                }

                @Override
                protected void applyValue() {
                    double current = this.value * (max-min) + min;
                    current = (double)Math.round(current*100) / 100;
                    if (round) {
                        current = Math.round(current);
                    }
                    onChange.accept(current);
                }
            };
        }
    }
}
