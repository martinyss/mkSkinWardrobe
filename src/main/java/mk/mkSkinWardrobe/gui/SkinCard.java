package mk.mkSkinWardrobe.gui;

import dev.lambdaurora.spruceui.Position;
import dev.lambdaurora.spruceui.render.SpruceGuiGraphics;
import dev.lambdaurora.spruceui.widget.SpruceButtonWidget;
import dev.lambdaurora.spruceui.widget.container.SpruceContainerWidget;
import mk.mkSkinWardrobe.changeskin.SkinChange;
import mk.mkSkinWardrobe.changeskin.SkinSwapperState;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.text.Text;

import java.io.File;

public class SkinCard extends SpruceContainerWidget {

    private static final int BUTTON_HEIGHT = 20;
    private static final int BUTTON_MARGIN = 4;

    private final SkinEntry entry;
    private final SkinCarouselScreen parent;

    private final SpruceButtonWidget leftArrow;
    private final SpruceButtonWidget rightArrow;

    public SkinCard(SkinCarouselScreen parent, SkinEntry entry, int width, int height) {

        super(Position.of(0, 0), width, height);

        this.parent = parent;
        this.entry = entry;

        int arrowW = (width - BUTTON_MARGIN * 3) / 2;

        SpruceButtonWidget applyButton = new SpruceButtonWidget(
                Position.of(BUTTON_MARGIN, height - 50),
                width - BUTTON_MARGIN * 2,
                BUTTON_HEIGHT,
                Text.literal("Apply"),
                button -> applySkin()
        );

        addChild(applyButton);

        SpruceButtonWidget deleteButton = new SpruceButtonWidget(
                Position.of(width - 22, 4),
                18,
                18,
                Text.literal("X"),
                button -> {

                    SkinCarouselScreen.GLOBAL_SKINS.remove(entry);
                    SkinStorage.save(SkinCarouselScreen.GLOBAL_SKINS);

                    String hash = SkinEntry.sha1(entry.url);

                    File cache = FabricLoader.getInstance()
                            .getConfigDir()
                            .resolve("mkSkinWardrobe/cache/" + hash + ".png")
                            .toFile();

                    if (cache.exists()) cache.delete();

                    MinecraftClient.getInstance().setScreen(
                            new SkinCarouselScreen(parent)
                    );
                }
        );

        addChild(deleteButton);

        leftArrow = new SpruceButtonWidget(
                Position.of(BUTTON_MARGIN, height - BUTTON_HEIGHT - BUTTON_MARGIN),
                arrowW,
                BUTTON_HEIGHT,
                Text.literal("←"),
                button -> parent.moveCard(this, -1)
        );

        addChild(leftArrow);

        rightArrow = new SpruceButtonWidget(
                Position.of(BUTTON_MARGIN * 2 + arrowW, height - BUTTON_HEIGHT - BUTTON_MARGIN),
                arrowW,
                BUTTON_HEIGHT,
                Text.literal("→"),
                button -> parent.moveCard(this, +1)
        );

        addChild(rightArrow);
    }

    public void overridePosition(int x, int y) {
        this.getPosition().move(x, y);
    }

    public void updateArrowStates(int index, int total) {
        leftArrow.setActive(index > 0);
        rightArrow.setActive(index < total - 1);
    }

    private void applySkin() {

        if (!SkinSwapperState.beginSwap()) return;

        String commandUrl = entry.url;

        if (entry.skinType == SkinType.SLIM) {
            commandUrl += " slim";
        } else {
            commandUrl += " wide";
        }

        SkinChange.changeSkin(commandUrl);

        parent.close();

        if (client.player != null) {
            client.player.sendMessage(Text.literal("Applying skin..."), true);
        }
    }

    @Override
    protected void renderWidget(SpruceGuiGraphics graphics, int mouseX, int mouseY, float delta) {

        super.renderWidget(graphics, mouseX, mouseY, delta);

        int margin = client.textRenderer.fontHeight / 2;

        ClickableWidget.drawScrollableText(
                graphics.vanilla(),
                client.textRenderer,
                Text.literal(entry.displayName),
                getX() + margin,
                getY() + margin,
                getX() + getWidth() - margin,
                getY() + margin + client.textRenderer.fontHeight,
                0xFFFFFFFF
        );

        if (entry.textureId == null) {
            entry.ensureTextureLoaded();
        }

        if (entry.textureId != null) {

            SkinTextures textures = new SkinTextures(
                    entry.textureId,
                    null,
                    null,
                    null,
                    entry.skinType == SkinType.SLIM
                            ? SkinTextures.Model.SLIM
                            : SkinTextures.Model.WIDE,
                    true
            );

            SkinRenderer.renderPlayer(
                    graphics.vanilla(),
                    getX() + 10,
                    getY() + 30,
                    getX() + getWidth() - 10,
                    getY() + getHeight() - 70,
                    100,
                    textures
            );
        }
    }
}