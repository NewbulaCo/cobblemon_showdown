package com.newbulaco.showdown.client;

import com.newbulaco.showdown.CobblemonShowdown;
import com.newbulaco.showdown.client.battle.ClientCommandingTracker;
import com.newbulaco.showdown.client.battle.ClientPartyStatusManager;
import com.newbulaco.showdown.client.battle.ClientSideConditionManager;
import com.newbulaco.showdown.client.battle.ClientStatChangeManager;
import com.newbulaco.showdown.client.battle.ClientVolatileEffectManager;
import com.newbulaco.showdown.client.gui.challenge.WheelContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CobblemonShowdown.MODID, value = Dist.CLIENT)
public class ClientEvents {

    @SubscribeEvent
    public static void onPlayerLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientBattleStateManager.getInstance().clearAll();
        ClientSpectatorManager.getInstance().clear();
        ClientVolatileEffectManager.getInstance().clearAll();
        ClientStatChangeManager.getInstance().clearAll();
        ClientSideConditionManager.getInstance().clearAll();
        ClientPartyStatusManager.getInstance().clearAll();
        ClientCommandingTracker.getInstance().clear();
        PartyLearnersCache.getInstance().clear();
        WheelContext.clear();
    }

    // set when the battle screen closes in a window that isn't focused (second client on the
    // same machine, or alt tabbed), where vanilla's pause on lost focus would pop the game menu
    private static boolean holdPause = false;

    @SubscribeEvent
    public static void onScreenClosing(ScreenEvent.Closing event) {
        if (event.getScreen().getClass().getName().contains("BattleGUI") && !Minecraft.getInstance().isWindowActive()) {
            holdPause = true;
        }
    }

    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (holdPause && event.getNewScreen() instanceof PauseScreen && !Minecraft.getInstance().isWindowActive()) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (holdPause && Minecraft.getInstance().isWindowActive()) {
            holdPause = false;
        }
    }
}
