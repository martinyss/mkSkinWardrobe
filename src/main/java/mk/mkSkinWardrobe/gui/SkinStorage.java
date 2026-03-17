package mk.mkSkinWardrobe.gui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class SkinStorage {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private static File getFile() {

        Path dir = FabricLoader.getInstance()
                .getConfigDir()
                .resolve("mkSkinWardrobe");

        File folder = dir.toFile();

        if (!folder.exists()) folder.mkdirs();

        return dir.resolve("skins.json").toFile();
    }

    public static List<SkinEntry> load() {

        try {

            File file = getFile();

            if (!file.exists()) return new ArrayList<>();

            FileReader reader = new FileReader(file);

            SkinEntry[] entries = GSON.fromJson(reader, SkinEntry[].class);

            reader.close();

            List<SkinEntry> list = new ArrayList<>();

            if (entries != null) {

                for (SkinEntry e : entries) {
                    list.add(e);
                }
            }

            return list;

        } catch (Exception e) {

            e.printStackTrace();

            return new ArrayList<>();
        }
    }

    public static void save(List<SkinEntry> skins) {

        try {

            File file = getFile();

            FileWriter writer = new FileWriter(file);

            GSON.toJson(skins, writer);

            writer.close();

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}