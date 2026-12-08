package com.newbulaco.showdown.network.packets;

import com.newbulaco.showdown.command.ChallengeCommand;
import com.newbulaco.showdown.util.MessageUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

public class ChallengeSendPacket {

    private final UUID targetId;
    private final String formatId;

    public ChallengeSendPacket(UUID targetId, String formatId) {
        this.targetId = targetId;
        this.formatId = formatId;
    }

    public static void encode(ChallengeSendPacket packet, FriendlyByteBuf buf) {
        buf.writeUUID(packet.targetId);
        buf.writeUtf(packet.formatId);
    }

    public static ChallengeSendPacket decode(FriendlyByteBuf buf) {
        return new ChallengeSendPacket(buf.readUUID(), buf.readUtf());
    }

    public static void handle(ChallengeSendPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender == null) return;

            ServerPlayer target = sender.server.getPlayerList().getPlayer(packet.targetId);
            if (target == null) {
                MessageUtil.error(sender, Component.translatable("command.cobblemon_showdown.challenge.player.offline"));
                return;
            }

            ChallengeCommand.sendChallenge(sender.createCommandSourceStack(), sender, target, packet.formatId, null);
        });
        context.setPacketHandled(true);
    }
}
