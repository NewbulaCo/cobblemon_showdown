package com.newbulaco.showdown.network.packets;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.UUID;
import java.util.function.Supplier;

// sent right before cobblemon's own interact options reply, so the wheel knows
// whether the target's battle is a showdown one by the time it gets built
public class WheelContextPacket {

    private final UUID targetId;
    private final boolean showdownBattle;

    public WheelContextPacket(UUID targetId, boolean showdownBattle) {
        this.targetId = targetId;
        this.showdownBattle = showdownBattle;
    }

    public static void encode(WheelContextPacket packet, FriendlyByteBuf buf) {
        buf.writeUUID(packet.targetId);
        buf.writeBoolean(packet.showdownBattle);
    }

    public static WheelContextPacket decode(FriendlyByteBuf buf) {
        return new WheelContextPacket(buf.readUUID(), buf.readBoolean());
    }

    public static void handle(WheelContextPacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT,
                () -> () -> com.newbulaco.showdown.client.gui.challenge.WheelContext.set(
                        packet.targetId, packet.showdownBattle)
        ));
        context.setPacketHandled(true);
    }
}
