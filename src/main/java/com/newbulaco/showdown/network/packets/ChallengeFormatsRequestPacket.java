package com.newbulaco.showdown.network.packets;

import com.newbulaco.showdown.CobblemonShowdown;
import com.newbulaco.showdown.format.FormatManager;
import com.newbulaco.showdown.network.ShowdownNetwork;
import com.newbulaco.showdown.util.MessageUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

// sent when the player picks showdown challenge on the interact wheel.
// formats only exist in the server's config, so the screen opens once the reply lands.
public class ChallengeFormatsRequestPacket {

    private final UUID targetId;

    public ChallengeFormatsRequestPacket(UUID targetId) {
        this.targetId = targetId;
    }

    public static void encode(ChallengeFormatsRequestPacket packet, FriendlyByteBuf buf) {
        buf.writeUUID(packet.targetId);
    }

    public static ChallengeFormatsRequestPacket decode(FriendlyByteBuf buf) {
        return new ChallengeFormatsRequestPacket(buf.readUUID());
    }

    public static void handle(ChallengeFormatsRequestPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer sender = context.getSender();
            if (sender == null) return;

            ServerPlayer target = sender.server.getPlayerList().getPlayer(packet.targetId);
            if (target == null) {
                MessageUtil.error(sender, Component.translatable("command.cobblemon_showdown.challenge.player.offline"));
                return;
            }

            FormatManager formatManager = CobblemonShowdown.getFormatManager();
            if (formatManager == null) {
                MessageUtil.error(sender, Component.translatable("command.cobblemon_showdown.show_format.no_manager"));
                return;
            }

            List<ChallengeFormatsResponsePacket.Entry> entries = formatManager.getAllFormats().entrySet().stream()
                    .map(e -> ChallengeFormatsResponsePacket.Entry.of(e.getKey(), e.getValue()))
                    .sorted(Comparator.comparing(ChallengeFormatsResponsePacket.Entry::name, String.CASE_INSENSITIVE_ORDER))
                    .toList();

            ShowdownNetwork.sendToPlayer(
                    new ChallengeFormatsResponsePacket(packet.targetId, target.getGameProfile().getName(), entries), sender);
        });
        context.setPacketHandled(true);
    }
}
