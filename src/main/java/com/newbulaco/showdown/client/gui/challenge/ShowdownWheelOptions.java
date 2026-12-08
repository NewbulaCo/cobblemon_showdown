package com.newbulaco.showdown.client.gui.challenge;

import com.cobblemon.mod.common.client.gui.interact.wheel.InteractWheelOption;
import com.cobblemon.mod.common.client.gui.interact.wheel.Orientation;
import com.cobblemon.mod.common.net.messages.client.PlayerInteractOptionsPacket;
import com.google.common.collect.Multimap;
import com.newbulaco.showdown.network.ShowdownNetwork;
import com.newbulaco.showdown.network.packets.ChallengeFormatsRequestPacket;
import com.newbulaco.showdown.network.packets.SpectateRequestPacket;
import kotlin.Unit;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;

import java.util.UUID;

public final class ShowdownWheelOptions {
    private static final ResourceLocation CHALLENGE_ICON = new ResourceLocation("cobblemon", "textures/gui/interact/icon_battle.png");
    private static final ResourceLocation SPECTATE_ICON = new ResourceLocation("cobblemon", "textures/gui/interact/icon_spectate_battle.png");

    // tells these apart from cobblemon's own battle and spectate buttons, which reuse the same icons
    private static final Vector3f TINT = new Vector3f(1F, 0.72F, 0.15F);

    private static final String COBBLEMON_SPECTATE = "cobblemon.ui.interact.spectate";

    private ShowdownWheelOptions() {}

    public static void addTo(Multimap<Orientation, InteractWheelOption> options, PlayerInteractOptionsPacket packet) {
        UUID target = packet.getTargetId();

        if (WheelContext.isInShowdownBattle(target)) {
            // cobblemon's own spectate skips showdown's spectator tracking, so ours takes its slot.
            // it is missing when cobblemon's allowSpectating is off, then ours goes below the battle button.
            boolean replaced = options.get(Orientation.TOP_RIGHT)
                    .removeIf(o -> COBBLEMON_SPECTATE.equals(o.getTooltipText()));
            options.put(replaced ? Orientation.TOP_RIGHT : Orientation.BOTTOM_RIGHT,
                    option(SPECTATE_ICON, "gui.cobblemon_showdown.wheel.spectate", new SpectateRequestPacket(target)));
        } else if (packet.getOptions().contains(PlayerInteractOptionsPacket.Options.BATTLE)) {
            options.put(Orientation.BOTTOM_RIGHT, option(CHALLENGE_ICON, "gui.cobblemon_showdown.wheel.challenge",
                    new ChallengeFormatsRequestPacket(target)));
        }
    }

    private static InteractWheelOption option(ResourceLocation icon, String tooltip, Object request) {
        return new InteractWheelOption(icon, tooltip, () -> TINT, () -> {
            ShowdownNetwork.CHANNEL.sendToServer(request);
            Minecraft.getInstance().setScreen(null);
            return Unit.INSTANCE;
        });
    }
}
