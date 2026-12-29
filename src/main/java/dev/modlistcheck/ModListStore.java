package dev.modlistcheck;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mojang.logging.LogUtils;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Reads and writes modlistcheck.json inside a world folder. */
public final class ModListStore {
    public record Entry(String id, String name, String version, String file) {}

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String FILE = "modlistcheck.json";
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** Mods recorded for this world that are not loaded right now. */
    public static List<Entry> missing(Path worldDir) {
        return load(worldDir).stream()
                .filter(entry -> !ModList.get().isLoaded(entry.id()))
                .toList();
    }

    /** Saves the current mods, keeping any missing ones so "Load anyway" never erases them. */
    public static void record(Path worldDir) {
        Map<String, Entry> mods = new LinkedHashMap<>();
        for (Entry entry : missing(worldDir)) {
            mods.put(entry.id(), entry);
        }
        ModList.get().getMods().forEach(info -> {
            String id = info.getModId();
            if (!id.equals("minecraft") && !id.equals("neoforge")) {
                mods.put(id, new Entry(id, info.getDisplayName(), info.getVersion().toString(),
                        info.getOwningFile().getFile().getFileName()));
            }
        });
        save(worldDir, new ArrayList<>(mods.values()));
    }

    /** Stops tracking the mods that are currently missing. */
    public static void forgetMissing(Path worldDir) {
        save(worldDir, load(worldDir).stream()
                .filter(entry -> ModList.get().isLoaded(entry.id()))
                .toList());
    }

    private static List<Entry> load(Path worldDir) {
        Path file = worldDir.resolve(FILE);
        if (!Files.exists(file)) {
            return List.of();
        }
        try {
            List<Entry> entries = GSON.fromJson(Files.readString(file), new TypeToken<List<Entry>>() {}.getType());
            return entries == null ? List.of() : entries;
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not read {}", file, e);
            return List.of();
        }
    }

    private static void save(Path worldDir, List<Entry> entries) {
        try {
            Files.writeString(worldDir.resolve(FILE), GSON.toJson(entries));
        } catch (IOException e) {
            LOGGER.warn("Could not save the mod list in {}", worldDir, e);
        }
    }

    private ModListStore() {}
}
