package io.github.wkeremtech.sundial;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class Sundial implements ClientModInitializer {
    public static final String ID = "sundial";

    public enum Corner {
        TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT
    }

    public static final class Settings {
        public boolean shown = true;
        public Corner corner = Corner.TOP_LEFT;
        public boolean needClock;
        public boolean bedtimeMessage = true;
    }

    private static Settings settings = new Settings();
    private static KeyMapping toggle;
    private static Component line;
    /** Null until the first look, so joining at night does not count as bedtime starting. */
    private static Boolean couldSleep;

    @Override
    public void onInitializeClient() {
        settings = Store.load(Places.config("settings.json"), Settings.class, Settings::new);
        if (settings.corner == null) settings.corner = Corner.TOP_LEFT;
        Store.save(Places.config("settings.json"), settings);
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
        toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.sundial.toggle", InputConstants.UNKNOWN.getValue(), category));
        ClientTickEvents.END_CLIENT_TICK.register(Sundial::tick);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(ID, "line"), Sundial::draw);
    }

    /** What is written on screen, or null. */
    public static Component line() {
        return line;
    }

    private static void tick(Minecraft mc) {
        while (toggle.consumeClick()) {
            settings.shown = !settings.shown;
            Store.save(Places.config("settings.json"), settings);
        }
        line = null;
        if (mc.level == null || mc.player == null) {
            couldSleep = null;
            return;
        }
        if (!mc.level.dimensionType().hasSkyLight() || mc.level.dimensionType().hasFixedTime()) {
            couldSleep = null;
            return;
        }
        DayTime now = new DayTime(mc.level.getDayTime());
        boolean rain = mc.level.isRaining();
        boolean thunder = mc.level.isThundering();
        boolean canSleep = now.canSleep(rain, thunder);
        if (canSleep && Boolean.FALSE.equals(couldSleep) && settings.bedtimeMessage) {
            mc.player.displayClientMessage(Component.translatable("sundial.bedtime"), true);
        }
        couldSleep = canSleep;
        if (!settings.shown || settings.needClock && !mc.player.getInventory().contains(new ItemStack(Items.CLOCK))) return;

        MutableComponent text = Component.translatable("sundial.day", now.day()).append("  " + now.clock() + "  ");
        if (now.canSleep(rain, false)) {
            text.append(Component.translatable("sundial.dawn", DayTime.wait(now.untilMorning())).withColor(0x9DB4E8));
            if (now.fullMoon()) text.append("  ").append(Component.translatable("sundial.moon").withColor(0xE8E4C8));
        } else if (thunder) {
            text.append(Component.translatable("sundial.storm").withColor(0x9DB4E8));
        } else {
            text.append(Component.translatable("sundial.bed", DayTime.wait(now.untilBed(rain))).withColor(0xFFD866));
        }
        line = text;
    }

    private static void draw(GuiGraphics g, DeltaTracker delta) {
        Minecraft mc = Minecraft.getInstance();
        if (line == null || mc.player == null || mc.options.hideGui || mc.getDebugOverlay().showDebugScreen()) return;
        int width = mc.font.width(line) + 27;
        boolean right = settings.corner == Corner.TOP_RIGHT || settings.corner == Corner.BOTTOM_RIGHT;
        boolean bottom = settings.corner == Corner.BOTTOM_LEFT || settings.corner == Corner.BOTTOM_RIGHT;
        int x = right ? g.guiWidth() - width - 4 : 4;
        // Status effects are in the top right corner.
        int y = bottom ? g.guiHeight() - 22 : right && !mc.player.getActiveEffects().isEmpty() ? 56 : 4;
        g.fill(x, y, x + width, y + 18, 0x80101418);
        g.renderItem(new ItemStack(Items.CLOCK), x + 2, y + 1);
        g.drawString(mc.font, line, x + 21, y + 5, 0xFFFFFFFF);
    }
}
