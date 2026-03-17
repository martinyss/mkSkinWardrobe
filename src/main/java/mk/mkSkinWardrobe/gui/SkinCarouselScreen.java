package mk.mkSkinWardrobe.gui;

import dev.lambdaurora.spruceui.Position;
import dev.lambdaurora.spruceui.render.SpruceGuiGraphics;
import dev.lambdaurora.spruceui.screen.SpruceScreen;
import dev.lambdaurora.spruceui.widget.SpruceButtonWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;

public class SkinCarouselScreen extends SpruceScreen {

    private final Screen parent;
    private final List<SkinCard> cards = new ArrayList<>();

    // Глобальный список скинов
    public static final List<SkinEntry> GLOBAL_SKINS = SkinStorage.load();

    private double cardIndex = 0;

    public SkinCarouselScreen(Screen parent) {
        super(Text.literal("Simple Skin Swapper"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        super.init();
        cards.clear();

        for (SkinEntry entry : GLOBAL_SKINS) {
            SkinCard card = new SkinCard(this, entry, getCardWidth(), getCardHeight());
            cards.add(card);
            addDrawableChild(card);
        }

        if (!cards.isEmpty()) {
            cardIndex = MathHelper.clamp(cardIndex, 0, getMaxCardIndex());
        }

        updateAllArrowStates();

        addDrawableChild(new SpruceButtonWidget(
                Position.of(this.width / 2 - 105, this.height - 24),
                100, 20,
                Text.literal("Add Skin"),
                button -> client.setScreen(new AddSkinScreen(this))
        ));

        addDrawableChild(new SpruceButtonWidget(
                Position.of(this.width / 2 + 5, this.height - 24),
                100, 20,
                ScreenTexts.CANCEL,
                button -> close()
        ));
    }

    @Override
    public void close() {
        this.client.setScreen(parent);
    }

    @Override
    public void render(SpruceGuiGraphics graphics, int mouseX, int mouseY, float delta) {

        graphics.fill(0, textRenderer.fontHeight * 3, this.width, this.height - textRenderer.fontHeight * 3, 0x7F000000);

        int cardW = getCardWidth();
        int cardH = getCardHeight();
        int gap = getCardGap();

        int cardAreaWidth = cardW + gap;
        int cardTop = this.height / 2 - cardH / 2;

        int startX = gap;

        for (int i = 0; i < cards.size(); i++) {
            SkinCard card = cards.get(i);
            int cardX = (int) (startX + (i - cardIndex) * cardAreaWidth);
            card.overridePosition(cardX, cardTop);
        }

        renderWidgets(graphics, mouseX, mouseY, delta);

        graphics.vanilla().drawCenteredTextWithShadow(
                textRenderer,
                getTitle().asOrderedText(),
                this.width / 2,
                textRenderer.fontHeight,
                0xFFFFFFFF
        );

        if (cards.isEmpty()) {
            graphics.vanilla().drawCenteredTextWithShadow(
                    textRenderer,
                    Text.literal("No skins added"),
                    this.width / 2,
                    this.height / 2,
                    0xFFAAAAAA
            );
        }
    }

    private int getCardWidth() {
        return this.width / 5;
    }

    private int getCardHeight() {
        return (int) (this.height / 1.5);
    }

    private int getCardGap() {
        return 10;
    }

    private double getMaxCardIndex() {
        int cardW = getCardWidth();
        int gap = getCardGap();
        int cardAreaWidth = cardW + gap;

        double slotsFromLeft = (double)(this.width - 2 * gap - cardW) / cardAreaWidth;

        return Math.max(0.0, cards.size() - 1 - slotsFromLeft);
    }

    public void moveCard(SkinCard card, int direction) {

        int idx = cards.indexOf(card);
        int newIdx = idx + direction;

        if (newIdx < 0 || newIdx >= cards.size()) return;

        SkinCard temp = cards.get(idx);
        cards.set(idx, cards.get(newIdx));
        cards.set(newIdx, temp);

        updateAllArrowStates();
    }

    private void updateAllArrowStates() {

        for (int i = 0; i < cards.size(); i++) {
            cards.get(i).updateArrowStates(i, cards.size());
        }
    }

    // Метод для добавления нового скина
    public static void addSkin(SkinEntry entry) {
        GLOBAL_SKINS.add(entry);
        SkinStorage.save(GLOBAL_SKINS);

    }
}