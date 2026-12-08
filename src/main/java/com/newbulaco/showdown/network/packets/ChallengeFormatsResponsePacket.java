package com.newbulaco.showdown.network.packets;

import com.newbulaco.showdown.format.Format;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;

public class ChallengeFormatsResponsePacket {

    // setLevel is 0 when the format keeps party levels as they are
    public record Entry(String id, String name, String description, String battleType,
                        int partySize, int bestOf, int setLevel,
                        boolean battleTimer, boolean teamPreview, boolean speciesClause,
                        boolean whitelistOnly, List<String> whitelist,
                        List<String> bannedPokemon, List<String> bannedMoves,
                        List<String> bannedAbilities, List<String> bannedItems) {

        // format files are hand edited, and an explicit json null here would otherwise
        // throw during encode and drop the player's connection
        static Entry of(String id, Format f) {
            Format.FormatBans bans = f.getBans() != null ? f.getBans() : new Format.FormatBans();
            return new Entry(id, f.getName(), orEmpty(f.getDescription()), f.getBattleType(),
                    f.getPartySize(), f.getBestOf(), f.getSetLevel() != null ? f.getSetLevel() : 0,
                    f.hasBattleTimer(), f.hasTeamPreview(), f.hasSpeciesClause(),
                    f.isBanAllExceptWhitelist(), orEmpty(f.getWhitelistSpecies()),
                    orEmpty(bans.getPokemon()), orEmpty(bans.getMoves()),
                    orEmpty(bans.getAbilities()), orEmpty(bans.getItems()));
        }

        private static String orEmpty(String s) {
            return s != null ? s : "";
        }

        private static List<String> orEmpty(List<String> l) {
            return l != null ? l : List.of();
        }

        void encode(FriendlyByteBuf buf) {
            buf.writeUtf(id);
            buf.writeUtf(name);
            buf.writeUtf(description);
            buf.writeUtf(battleType);
            buf.writeVarInt(partySize);
            buf.writeVarInt(bestOf);
            buf.writeVarInt(setLevel);
            buf.writeBoolean(battleTimer);
            buf.writeBoolean(teamPreview);
            buf.writeBoolean(speciesClause);
            buf.writeBoolean(whitelistOnly);
            buf.writeCollection(whitelist, FriendlyByteBuf::writeUtf);
            buf.writeCollection(bannedPokemon, FriendlyByteBuf::writeUtf);
            buf.writeCollection(bannedMoves, FriendlyByteBuf::writeUtf);
            buf.writeCollection(bannedAbilities, FriendlyByteBuf::writeUtf);
            buf.writeCollection(bannedItems, FriendlyByteBuf::writeUtf);
        }

        static Entry decode(FriendlyByteBuf buf) {
            return new Entry(buf.readUtf(), buf.readUtf(), buf.readUtf(), buf.readUtf(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readBoolean(), buf.readBoolean(), buf.readBoolean(),
                    buf.readBoolean(), buf.readList(FriendlyByteBuf::readUtf),
                    buf.readList(FriendlyByteBuf::readUtf), buf.readList(FriendlyByteBuf::readUtf),
                    buf.readList(FriendlyByteBuf::readUtf), buf.readList(FriendlyByteBuf::readUtf));
        }
    }

    private final UUID targetId;
    private final String targetName;
    private final List<Entry> entries;

    public ChallengeFormatsResponsePacket(UUID targetId, String targetName, List<Entry> entries) {
        this.targetId = targetId;
        this.targetName = targetName;
        this.entries = entries;
    }

    public static void encode(ChallengeFormatsResponsePacket packet, FriendlyByteBuf buf) {
        buf.writeUUID(packet.targetId);
        buf.writeUtf(packet.targetName);
        buf.writeCollection(packet.entries, (b, e) -> e.encode(b));
    }

    public static ChallengeFormatsResponsePacket decode(FriendlyByteBuf buf) {
        return new ChallengeFormatsResponsePacket(buf.readUUID(), buf.readUtf(), buf.readList(Entry::decode));
    }

    public static void handle(ChallengeFormatsResponsePacket packet, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(
                Dist.CLIENT,
                () -> () -> com.newbulaco.showdown.client.gui.challenge.ChallengeFormatScreen.open(
                        packet.targetId, packet.targetName, packet.entries)
        ));
        context.setPacketHandled(true);
    }
}
