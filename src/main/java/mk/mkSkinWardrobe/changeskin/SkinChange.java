package mk.mkSkinWardrobe.changeskin;

import net.minecraft.client.MinecraftClient;

/**
 * Simplified skin changer.
 * Instead of uploading PNG files to Mojang or MineSkin,
 * this class simply sends a /skin url command to the server.
 */
public class SkinChange {

    /**
     * Apply a skin using a URL.
     *
     * Example command sent to server:
     * /skin url https://example.com/skin.png
     *
     * @param url direct link to a PNG skin
     */
    public static void changeSkin(String url) {

        MinecraftClient client = MinecraftClient.getInstance();

        if (client.player == null) {
            return;
        }

        String command = "skin url " + url;

        client.player.networkHandler.sendChatCommand(command);
    }

}