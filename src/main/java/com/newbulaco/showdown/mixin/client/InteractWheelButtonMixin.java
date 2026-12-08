package com.newbulaco.showdown.mixin.client;

import com.cobblemon.mod.common.client.gui.interact.wheel.InteractWheelButton;
import net.minecraft.client.gui.components.AbstractWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// upstream uses inclusive bounds, so the pixel shared by two neighbouring buttons hovers both
// and their tooltips draw over each other. only shows once a wheel has vertical neighbours.
@Mixin(value = InteractWheelButton.class, remap = false)
public abstract class InteractWheelButtonMixin {

    @Inject(method = "isHovered(FF)Z", at = @At("HEAD"), cancellable = true)
    private void cobblemonShowdown$exclusiveBounds(float mouseX, float mouseY, CallbackInfoReturnable<Boolean> cir) {
        AbstractWidget self = (AbstractWidget) (Object) this;
        int size = InteractWheelButton.BUTTON_SIZE;
        cir.setReturnValue(mouseX >= self.getX() && mouseX < self.getX() + size
                && mouseY >= self.getY() && mouseY < self.getY() + size);
    }
}
