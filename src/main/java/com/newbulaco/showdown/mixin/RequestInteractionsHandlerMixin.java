package com.newbulaco.showdown.mixin;

import com.cobblemon.mod.common.net.messages.server.RequestPlayerInteractionsPacket;
import com.cobblemon.mod.common.net.serverhandling.RequestInteractionsHandler;
import com.newbulaco.showdown.CobblemonShowdown;
import com.newbulaco.showdown.battle.BattleManager;
import com.newbulaco.showdown.network.ShowdownNetwork;
import com.newbulaco.showdown.network.packets.WheelContextPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// cobblemon's reply only says "target is battling", not which kind of battle.
// HEAD so ours is on the wire before cobblemon's packet opens the wheel.
@Mixin(value = RequestInteractionsHandler.class, remap = false)
public abstract class RequestInteractionsHandlerMixin {

    @Inject(method = "handle(Lcom/cobblemon/mod/common/net/messages/server/RequestPlayerInteractionsPacket;Lnet/minecraft/server/MinecraftServer;Lnet/minecraft/server/level/ServerPlayer;)V", at = @At("HEAD"))
    private void cobblemonShowdown$sendWheelContext(RequestPlayerInteractionsPacket packet, MinecraftServer server,
                                                    ServerPlayer player, CallbackInfo ci) {
        BattleManager battles = CobblemonShowdown.getBattleManager();
        boolean showdown = battles != null && battles.getPlayerBattle(packet.getTargetId()) != null;
        ShowdownNetwork.sendToPlayer(new WheelContextPacket(packet.getTargetId(), showdown), player);
    }
}
