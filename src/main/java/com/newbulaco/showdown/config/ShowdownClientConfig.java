package com.newbulaco.showdown.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

import java.util.LinkedHashMap;
import java.util.Map;

public class ShowdownClientConfig {
    public static final ForgeConfigSpec SPEC;

    // keyed by lang suffix, in the order the config screen lists them
    public static final Map<String, ForgeConfigSpec.BooleanValue> TOGGLES = new LinkedHashMap<>();

    public static final ForgeConfigSpec.BooleanValue PC_SCROLL_BOXES;
    public static final ForgeConfigSpec.BooleanValue INVERT_PC_SCROLL;
    public static final ForgeConfigSpec.BooleanValue PC_SORT_PANEL;
    public static final ForgeConfigSpec.BooleanValue POKEMON_TOOLTIPS;
    public static final ForgeConfigSpec.BooleanValue BATTLE_OVERLAY;
    public static final ForgeConfigSpec.BooleanValue MOVE_EFFECTIVENESS;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        builder.comment("PC Settings").push("pc");
        PC_SCROLL_BOXES = toggle(builder, "scrollBoxes", true,
                "Switch PC boxes with the mouse wheel");
        INVERT_PC_SCROLL = toggle(builder, "invertScroll", false,
                "Reverse the mouse wheel direction when scrolling through PC boxes");
        PC_SORT_PANEL = toggle(builder, "sortPanel", true,
                "Show the sort button in the PC");
        builder.pop();

        builder.comment("Tooltip Settings").push("tooltips");
        POKEMON_TOOLTIPS = toggle(builder, "pokemonInfo", true,
                "Show the extra pokemon info tooltip in the PC and in battle");
        builder.pop();

        builder.comment("Battle Settings").push("battle");
        BATTLE_OVERLAY = toggle(builder, "overlay", true,
                "Show field, party and stat info on the battle screen");
        MOVE_EFFECTIVENESS = toggle(builder, "moveEffectiveness", true,
                "Show how effective each move is against the opposing pokemon");
        builder.pop();

        SPEC = builder.build();
    }

    private static ForgeConfigSpec.BooleanValue toggle(ForgeConfigSpec.Builder builder, String name, boolean def, String comment) {
        ForgeConfigSpec.BooleanValue value = builder.comment(comment).define(name, def);
        TOGGLES.put(name, value);
        return value;
    }

    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.CLIENT, SPEC);
    }
}
