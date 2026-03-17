package mk.mkSkinWardrobe;

import mk.mkSkinWardrobe.config.mkSkinWardrobeConfig;
import mk.mkSkinWardrobe.networking.SkinShuffleCompat;
import mk.mkSkinWardrobe.gui.SkinCarouselScreen;
import mk.mkSkinWardrobe.gui.SkinShuffleImporter;
import mk.mkSkinWardrobe.gui.SkinWheelScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class mkSkinWardrobeClient implements ClientModInitializer {

    public static KeyBinding openCarouselKey;
    public static KeyBinding openWheelKey;
    /** Accumulated tick delta for animations (incremented each game tick). */
    public static float TOTAL_TICK_DELTA = 0;

    @Override
    public void onInitializeClient() {
        SkinShuffleCompat.init();
        SkinShuffleImporter.importIfNeeded();
        openCarouselKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mkSkinWardrobe.open_carousel",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "mkSkinWardrobe.title"
        ));

        openWheelKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.mkSkinWardrobe.open_wheel",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_UNKNOWN,
                "mkSkinWardrobe.title"
        ));

        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
            if (client.getCurrentServerEntry() != null) {
                mkSkinWardrobeConfig.get().registerServerIfAbsent(client.getCurrentServerEntry().address);
            }
        });

        net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
            TOTAL_TICK_DELTA++;
            if (openCarouselKey.wasPressed()) {
                client.setScreen(new SkinCarouselScreen(client.currentScreen));
            }
            if (openWheelKey.wasPressed()) {
                client.setScreen(new SkinWheelScreen(client.currentScreen));
            }
        });
    }
}
