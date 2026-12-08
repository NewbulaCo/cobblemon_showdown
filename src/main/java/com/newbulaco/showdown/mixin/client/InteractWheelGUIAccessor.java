package com.newbulaco.showdown.mixin.client;

import com.cobblemon.mod.common.client.gui.interact.wheel.InteractWheelGUI;
import com.cobblemon.mod.common.client.gui.interact.wheel.InteractWheelOption;
import com.cobblemon.mod.common.client.gui.interact.wheel.Orientation;
import com.google.common.collect.Multimap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = InteractWheelGUI.class, remap = false)
public interface InteractWheelGUIAccessor {
    @Accessor("options")
    Multimap<Orientation, InteractWheelOption> cobblemonShowdown$getOptions();
}
