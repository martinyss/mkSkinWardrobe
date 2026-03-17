package mk.mkSkinWardrobe.gui;

import mk.mkSkinWardrobe.mkSkinWardrobe;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Path;
import java.security.MessageDigest;

public class SkinEntry {

    public final String displayName;
    public final String url;
    public final SkinType skinType;

    public Identifier textureId;
    private boolean loading = false;

    public SkinEntry(String name, String url, SkinType type) {
        this.displayName = name;
        this.url = url;
        this.skinType = type;
    }

    public void ensureTextureLoaded() {

        if (textureId != null || loading) return;

        loading = true;

        try {

            Path cacheDir = FabricLoader.getInstance()
                    .getConfigDir()
                    .resolve("mkSkinWardrobe/cache");

            File dir = cacheDir.toFile();
            if (!dir.exists()) dir.mkdirs();

            String hash = sha1(url);
            File skinFile = cacheDir.resolve(hash + ".png").toFile();

            if (!skinFile.exists()) {

                mkSkinWardrobe.LOGGER.info("Downloading skin {}", url);

                try (InputStream in = new URL(url).openStream();
                     FileOutputStream out = new FileOutputStream(skinFile)) {

                    in.transferTo(out);
                }
            }

            NativeImage image;

            try (InputStream stream = new FileInputStream(skinFile)) {
                image = NativeImage.read(stream);
            }

            NativeImageBackedTexture texture =
                    new NativeImageBackedTexture(
                            () -> "mkSkinWardrobe_skin_" + hash,
                            image
                    );

            textureId = Identifier.of(
                    "mkskinwardrobe",
                    "skin/" + hash
            );

            MinecraftClient.getInstance()
                    .getTextureManager()
                    .registerTexture(textureId, texture);

        } catch (Exception e) {

            mkSkinWardrobe.LOGGER.error(
                    "Skin load failed: " + url,
                    e
            );
        }
    }

    public static String sha1(String input) {

        try {

            MessageDigest md = MessageDigest.getInstance("SHA-1");
            byte[] result = md.digest(input.getBytes());

            StringBuilder sb = new StringBuilder();

            for (byte b : result) {
                sb.append(String.format("%02x", b));
            }

            return sb.toString();

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}