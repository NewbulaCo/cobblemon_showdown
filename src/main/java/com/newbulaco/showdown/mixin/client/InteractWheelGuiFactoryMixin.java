package com.newbulaco.showdown.mixin.client;

import com.cobblemon.mod.common.client.gui.interact.wheel.InteractWheelGUI;
import com.cobblemon.mod.common.client.gui.interact.wheel.InteractWheelGuiFactoryKt;
import com.cobblemon.mod.common.net.messages.client.PlayerInteractOptionsPacket;
import com.newbulaco.showdown.client.gui.challenge.ShowdownWheelOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// cobblemon only exposes a creation event for the pokemon wheel, not the player wheel.
// the GUI reads its options in init(), so adding them before the screen opens is enough.
@Mixin(value = InteractWheelGuiFactoryKt.class, remap = false)
public abstract class InteractWheelGuiFactoryMixin {

    @Inject(method = "createPlayerInteractGui", at = @At("RETURN"))
    private static void cobblemonShowdown$addShowdownOptions(PlayerInteractOptionsPacket packet,
                                                             CallbackInfoReturnable<InteractWheelGUI> cir) {
        // InteractWheelGUI is final, so javac rejects a direct cast to the accessor
        InteractWheelGUIAccessor gui = (InteractWheelGUIAccessor) (Object) cir.getReturnValue();
        ShowdownWheelOptions.addTo(gui.cobblemonShowdown$getOptions(), packet);
    }
}
