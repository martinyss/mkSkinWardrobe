package mk.mkSkinWardrobe.gui;

import mk.mkSkinWardrobe.mkSkinWardrobeClient;
import mk.mkSkinWardrobe.changeskin.SkinChange;
import mk.mkSkinWardrobe.changeskin.SkinSwapperState;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class SkinWheelScreen extends Screen {

    private final Screen parent;
    private final List<SkinEntry> entries;
    private int selectedIndex = -1;

    private static final int MAX_ENTRIES = 10;
    private static final float OUTER_RADIUS = 90.0f;

    private static final int COLOR_SECTOR = 0xCC1A2535;
    private static final int COLOR_SECTOR_HOVER = 0xEE2B5F9E;
    private static final int COLOR_CENTER_BG = 0xBB0D1627;
    private static final int COLOR_TEXT = 0xFFFFFFFF;

    public SkinWheelScreen(Screen parent) {
        super(Text.literal("Skin Wheel"));
        this.parent = parent;
        this.entries = loadWheelEntries();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // transparent overlay
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {

        float cx = this.width / 2f;
        float cy = this.height / 2f;

        selectedIndex = getSelectedIndex(mouseX, mouseY, cx, cy);

        int n = entries.size();

        if (n == 0) {
            context.drawCenteredTextWithShadow(
                    textRenderer,
                    Text.literal("No skins"),
                    (int) cx,
                    (int) cy,
                    COLOR_TEXT
            );
            return;
        }

        for (int i = 0; i < n; i++) {
            drawSector(context, cx, cy, i, n, i == selectedIndex);
        }

        if (selectedIndex >= 0) {
            context.drawCenteredTextWithShadow(
                    textRenderer,
                    Text.literal(entries.get(selectedIndex).displayName),
                    (int) cx,
                    (int) (cy - OUTER_RADIUS - 10),
                    COLOR_TEXT
            );
        }

        super.render(context, mouseX, mouseY, delta);
    }

    private int getSelectedIndex(int mouseX, int mouseY, float cx, float cy) {

        double dx = mouseX - cx;
        double dy = mouseY - cy;

        double dist = Math.sqrt(dx * dx + dy * dy);

        if (dist < 10 || dist > OUTER_RADIUS) return -1;

        int n = entries.size();

        double angle = Math.atan2(dy, dx) + Math.PI / 2;

        if (angle < 0) angle += Math.PI * 2;

        int idx = (int) (angle / (Math.PI * 2) * n);

        return idx >= 0 && idx < n ? idx : -1;
    }

    private void drawSector(DrawContext context, float cx, float cy, int index, int n, boolean hovered) {

        double angle = (2 * Math.PI / n) * index;

        int color = hovered ? COLOR_SECTOR_HOVER : COLOR_SECTOR;

        int x = (int) (cx + Math.cos(angle) * OUTER_RADIUS);
        int y = (int) (cy + Math.sin(angle) * OUTER_RADIUS);

        context.fill((int) cx, (int) cy, x, y, color);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {

        if (button == 0) {
            apply();
            return true;
        }

        if (button == 1) {
            close();
            return true;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void apply() {

        if (selectedIndex < 0 || selectedIndex >= entries.size()) return;

        SkinEntry entry = entries.get(selectedIndex);

        if (!SkinSwapperState.beginSwap()) return;

        client.player.playSound(SoundEvents.UI_BUTTON_CLICK.value(), 1f, 1f);

        SkinChange.changeSkin(entry.url);

        client.player.sendMessage(
                Text.literal("Applying skin: " + entry.displayName),
                true
        );
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    private static List<SkinEntry> loadWheelEntries() {
        return SkinCarouselScreen.GLOBAL_SKINS;
    }
}