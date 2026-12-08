package com.newbulaco.showdown.network.packets;

import com.newbulaco.showdown.CobblemonShowdown;
import com.newbulaco.showdown.battle.BattleManager;
import com.newbulaco.showdown.util.MessageUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class SpectateRequestPacket {

    private final UUID targetId;

    public SpectateRequestPacket(UUID targetId) {
        this.targetId = targetId;
    }

    public static void encode(SpectateRequestPacket packet, FriendlyByteBuf buf) {
        buf.writeUUID(packet.targetId);
    }

    public static SpectateRequestPacket decode(FriendlyByteBuf buf) {
        return new SpectateRequestPacket(buf.readUUID());
    }

    public static void handle(SpectateRequestPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender == null) return;

            ServerPlayer target = sender.server.getPlayerList().getPlayer(packet.targetId);
            if (target == null) {
                MessageUtil.error(sender, Component.translatable("command.cobblemon_showdown.challenge.player.offline"));
                return;
            }

            BattleManager battleManager = CobblemonShowdown.getBattleManager();
            if (battleManager == null) {
                MessageUtil.error(sender, Component.translatable("command.cobblemon_showdown.challenge.no_manager"));
                return;
            }

            battleManager.spectatePlayer(sender, target.getGameProfile().getName());
        });
        context.setPacketHandled(true);
    }
}
