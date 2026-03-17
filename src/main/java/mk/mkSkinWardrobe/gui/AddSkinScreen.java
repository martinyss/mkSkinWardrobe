package mk.mkSkinWardrobe.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class AddSkinScreen extends Screen {

    private final Screen parent;

    private TextFieldWidget nameField;
    private TextFieldWidget urlField;

    private SkinType selectedType = SkinType.CLASSIC;

    public AddSkinScreen(Screen parent) {
        super(Text.literal("Add Skin"));
        this.parent = parent;
    }

    @Override
    protected void init() {

        nameField = new TextFieldWidget(textRenderer, width / 2 - 100, 80, 200, 20, Text.literal(""));
        urlField = new TextFieldWidget(textRenderer, width / 2 - 100, 120, 200, 20, Text.literal(""));

        nameField.setMaxLength(1024);
        urlField.setMaxLength(4096);

        nameField.setSuggestion("Название скина");
        urlField.setSuggestion("URL скина");

        nameField.setChangedListener(text -> {
            if (text.isEmpty()) nameField.setSuggestion("Название скина");
            else nameField.setSuggestion("");
        });

        urlField.setChangedListener(text -> {
            if (text.isEmpty()) urlField.setSuggestion("URL скина");
            else urlField.setSuggestion("");
        });

        addDrawableChild(nameField);
        addDrawableChild(urlField);

        // CLASSIC кнопка
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Classic"),
                b -> selectedType = SkinType.CLASSIC
        ).dimensions(width / 2 - 100, 150, 95, 20).build());

        // SLIM кнопка
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Slim"),
                b -> selectedType = SkinType.SLIM
        ).dimensions(width / 2 + 5, 150, 95, 20).build());

        // SAVE
        addDrawableChild(ButtonWidget.builder(
                Text.literal("Save"),
                button -> {

                    String name = nameField.getText();
                    String url = urlField.getText();

                    if (!name.isEmpty() && !url.isEmpty()) {

                        SkinCarouselScreen.addSkin(
                                new SkinEntry(name, url, selectedType)
                        );
                    }

                    client.setScreen(parent);
                }
        ).dimensions(width / 2 - 100, 180, 200, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {

        context.fill(0, 0, width, height, 0xAA000000);

        context.drawCenteredTextWithShadow(
                textRenderer,
                title,
                width / 2,
                40,
                0xFFFFFF
        );

        super.render(context, mouseX, mouseY, delta);
    }
}