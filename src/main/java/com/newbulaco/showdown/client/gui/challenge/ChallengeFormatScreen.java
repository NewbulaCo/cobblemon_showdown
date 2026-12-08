package com.newbulaco.showdown.client.gui.challenge;

import com.newbulaco.showdown.network.ShowdownNetwork;
import com.newbulaco.showdown.network.packets.ChallengeFormatsResponsePacket.Entry;
import com.newbulaco.showdown.network.packets.ChallengeSendPacket;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

// pre-challenge screen: format list on the left, details of the selected format on the right.
// drawn with plain fills for now, so swapping in real textures later only touches render().
public class ChallengeFormatScreen extends Screen {
    private static final int MAX_WIDTH = 360;
    private static final int MAX_HEIGHT = 224;
    private static final int PAD = 8;
    private static final int HEADER_H = 22;
    private static final int BUTTON_H = 20;
    private static final int ROW_H = 16;
    private static final int SCROLL_STEP = 12;

    private static final int COLOR_PANEL = 0xE8101018;
    private static final int COLOR_BORDER = 0xFF4A4A5A;
    private static final int COLOR_INSET = 0xFF08080C;
    private static final int COLOR_ROW_HOVER = 0x30FFFFFF;
    private static final int COLOR_ROW_SELECTED = 0x60D8A020;
    private static final int COLOR_SCROLLBAR = 0xFF8A8A9A;

    private final UUID targetId;
    private final List<Entry> formats;

    private int left, top, panelW, panelH;
    private int listX, listW, infoX, infoW, bodyY, bodyH;

    private Entry selected;
    private List<FormattedCharSequence> infoLines = List.of();
    private int listScroll;
    private int infoScroll;
    private Button sendButton;

    public ChallengeFormatScreen(UUID targetId, String targetName, List<Entry> formats) {
        super(Component.translatable("gui.cobblemon_showdown.challenge.title", targetName));
        this.targetId = targetId;
        this.formats = formats;
        this.selected = formats.isEmpty() ? null : formats.get(0);
    }

    // the reply can arrive after the player has moved on to another screen, so don't yank them out of it
    public static void open(UUID targetId, String targetName, List<Entry> formats) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen == null) {
            mc.setScreen(new ChallengeFormatScreen(targetId, targetName, formats));
        }
    }

    @Override
    protected void init() {
        panelW = Math.min(MAX_WIDTH, width - 16);
        panelH = Math.min(MAX_HEIGHT, height - 16);
        left = (width - panelW) / 2;
        top = (height - panelH) / 2;

        listX = left + PAD;
        listW = panelW / 3;
        infoX = listX + listW + PAD;
        infoW = left + panelW - PAD - infoX;
        bodyY = top + HEADER_H;
        bodyH = panelH - HEADER_H - BUTTON_H - PAD * 2;

        int buttonY = top + panelH - BUTTON_H - PAD;
        int cancelW = 60;
        int sendW = 110;
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, b -> onClose())
                .bounds(left + panelW - PAD - cancelW, buttonY, cancelW, BUTTON_H).build());
        sendButton = addRenderableWidget(Button.builder(Component.translatable("gui.cobblemon_showdown.challenge.send"), b -> send())
                .bounds(left + panelW - PAD - cancelW - 4 - sendW, buttonY, sendW, BUTTON_H).build());
        sendButton.active = selected != null;

        rebuildInfo();
        listScroll = Mth.clamp(listScroll, 0, maxListScroll());
    }

    private void send() {
        if (selected == null) return;
        ShowdownNetwork.CHANNEL.sendToServer(new ChallengeSendPacket(targetId, selected.id()));
        onClose();
    }

    private void rebuildInfo() {
        infoLines = new ArrayList<>();
        infoScroll = 0;
        if (selected == null) return;

        Entry f = selected;
        addLine(Component.literal(f.name()).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        if (!f.description().isEmpty()) {
            addLine(Component.literal(f.description()).withStyle(ChatFormatting.GRAY));
        }
        addSpacer();

        addStat("type", Component.translatable("gui.cobblemon_showdown.format." + ("doubles".equalsIgnoreCase(f.battleType()) ? "doubles" : "singles")));
        addStat("party_size", Component.literal(String.valueOf(f.partySize())));
        addStat("match", Component.translatable("gui.cobblemon_showdown.format.best_of", f.bestOf()));
        addStat("level", f.setLevel() > 0
                ? Component.literal(String.valueOf(f.setLevel()))
                : Component.translatable("gui.cobblemon_showdown.format.level.unchanged"));
        addStat("timer", CommonComponents.optionStatus(f.battleTimer()));
        addStat("preview", CommonComponents.optionStatus(f.teamPreview()));
        addStat("species_clause", CommonComponents.optionStatus(f.speciesClause()));
        addSpacer();

        if (f.whitelistOnly()) {
            addIdList("whitelist", f.whitelist());
        }
        addIdList("banned.pokemon", f.bannedPokemon());
        addIdList("banned.moves", f.bannedMoves());
        addIdList("banned.abilities", f.bannedAbilities());
        addIdList("banned.items", f.bannedItems());

        if (!f.whitelistOnly() && f.bannedPokemon().isEmpty() && f.bannedMoves().isEmpty()
                && f.bannedAbilities().isEmpty() && f.bannedItems().isEmpty()) {
            addLine(Component.translatable("gui.cobblemon_showdown.format.banned.none").withStyle(ChatFormatting.GRAY));
        }
    }

    private void addLine(Component text) {
        // leaves room for the scrollbar
        infoLines.addAll(font.split(text, infoW - 10));
    }

    private void addSpacer() {
        infoLines.add(FormattedCharSequence.EMPTY);
    }

    private void addStat(String key, Component value) {
        addLine(Component.translatable("gui.cobblemon_showdown.format." + key).withStyle(ChatFormatting.GRAY)
                .append(Component.literal(": ").withStyle(ChatFormatting.GRAY))
                .append(value.copy().withStyle(ChatFormatting.WHITE)));
    }

    private void addIdList(String key, List<String> ids) {
        if (ids.isEmpty()) return;
        addLine(Component.translatable("gui.cobblemon_showdown.format." + key, ids.size()).withStyle(ChatFormatting.YELLOW));
        addLine(Component.literal(ids.stream().map(ChallengeFormatScreen::prettify).collect(Collectors.joining(", ")))
                .withStyle(ChatFormatting.GRAY));
        addSpacer();
    }

    private static String prettify(String id) {
        return Arrays.stream(id.split("[_-]"))
                .filter(s -> !s.isEmpty())
                .map(s -> Character.toUpperCase(s.charAt(0)) + s.substring(1))
                .collect(Collectors.joining(" "));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderBackground(g);

        g.fill(left, top, left + panelW, top + panelH, COLOR_PANEL);
        g.renderOutline(left, top, panelW, panelH, COLOR_BORDER);
        g.drawCenteredString(font, title, left + panelW / 2, top + 7, 0xFFFFFF);

        renderFormatList(g, mouseX, mouseY);
        renderInfo(g);

        super.render(g, mouseX, mouseY, delta);
    }

    private void renderFormatList(GuiGraphics g, int mouseX, int mouseY) {
        g.fill(listX, bodyY, listX + listW, bodyY + bodyH, COLOR_INSET);
        g.renderOutline(listX, bodyY, listW, bodyH, COLOR_BORDER);

        if (formats.isEmpty()) {
            List<FormattedCharSequence> empty = font.split(
                    Component.translatable("command.cobblemon_showdown.show_format.no_formats"), listW - 8);
            for (int i = 0; i < empty.size(); i++) {
                g.drawString(font, empty.get(i), listX + 4, bodyY + 4 + i * font.lineHeight, 0x9A9AAA);
            }
            return;
        }

        int textW = listW - 12;
        g.enableScissor(listX + 1, bodyY + 1, listX + listW - 1, bodyY + bodyH - 1);
        for (int i = 0; i < formats.size(); i++) {
            int y = bodyY + 1 + i * ROW_H - listScroll;
            if (y + ROW_H < bodyY || y > bodyY + bodyH) continue;

            Entry f = formats.get(i);
            boolean hovered = isOverList(mouseX, mouseY) && mouseY >= y && mouseY < y + ROW_H;
            if (f == selected) {
                g.fill(listX + 1, y, listX + listW - 1, y + ROW_H, COLOR_ROW_SELECTED);
            } else if (hovered) {
                g.fill(listX + 1, y, listX + listW - 1, y + ROW_H, COLOR_ROW_HOVER);
            }

            String name = font.width(f.name()) > textW
                    ? font.plainSubstrByWidth(f.name(), textW - font.width("...")) + "..."
                    : f.name();
            g.drawString(font, name, listX + 5, y + 4, f == selected ? 0xFFFFFF : 0xC8C8D8);
        }
        g.disableScissor();

        renderScrollbar(g, listX + listW - 4, listScroll, maxListScroll(), formats.size() * ROW_H);
    }

    private void renderInfo(GuiGraphics g) {
        g.fill(infoX, bodyY, infoX + infoW, bodyY + bodyH, COLOR_INSET);
        g.renderOutline(infoX, bodyY, infoW, bodyH, COLOR_BORDER);

        g.enableScissor(infoX + 1, bodyY + 1, infoX + infoW - 1, bodyY + bodyH - 1);
        for (int i = 0; i < infoLines.size(); i++) {
            int y = bodyY + 5 + i * font.lineHeight - infoScroll;
            if (y + font.lineHeight < bodyY || y > bodyY + bodyH) continue;
            g.drawString(font, infoLines.get(i), infoX + 5, y, 0xFFFFFF);
        }
        g.disableScissor();

        renderScrollbar(g, infoX + infoW - 4, infoScroll, maxInfoScroll(), infoContentHeight());
    }

    private void renderScrollbar(GuiGraphics g, int x, int scroll, int maxScroll, int contentH) {
        if (maxScroll <= 0) return;
        int trackH = bodyH - 2;
        int thumbH = Math.max(12, trackH * trackH / contentH);
        int thumbY = bodyY + 1 + (trackH - thumbH) * scroll / maxScroll;
        g.fill(x, thumbY, x + 3, thumbY + thumbH, COLOR_SCROLLBAR);
    }

    private int maxListScroll() {
        return Math.max(0, formats.size() * ROW_H + 2 - bodyH);
    }

    private int infoContentHeight() {
        return infoLines.size() * font.lineHeight + 10;
    }

    private int maxInfoScroll() {
        return Math.max(0, infoContentHeight() - bodyH);
    }

    private boolean isOverList(double x, double y) {
        return x >= listX && x < listX + listW && y >= bodyY && y < bodyY + bodyH;
    }

    private boolean isOverInfo(double x, double y) {
        return x >= infoX && x < infoX + infoW && y >= bodyY && y < bodyY + bodyH;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (super.mouseClicked(mouseX, mouseY, button)) return true;

        if (button == 0 && isOverList(mouseX, mouseY)) {
            int row = (int) (mouseY - bodyY - 1 + listScroll) / ROW_H;
            if (row >= 0 && row < formats.size() && formats.get(row) != selected) {
                selected = formats.get(row);
                sendButton.active = true;
                rebuildInfo();
                minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1F));
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int step = (int) (-delta * SCROLL_STEP);
        if (isOverList(mouseX, mouseY)) {
            listScroll = Mth.clamp(listScroll + step, 0, maxListScroll());
            return true;
        }
        if (isOverInfo(mouseX, mouseY)) {
            infoScroll = Mth.clamp(infoScroll + step, 0, maxInfoScroll());
            return true;
        }
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
