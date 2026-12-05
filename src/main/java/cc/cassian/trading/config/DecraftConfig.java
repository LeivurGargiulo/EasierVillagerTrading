package cc.cassian.trading.config;

import cc.cassian.trading.VillagerTrading;
import cc.cassian.trading.helpers.ModHelpers;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

/**
 * Which storage blocks can be un-crafted to pay a trade, read from {@code config/villagertrading-decraft.json}.
 * Created with iron only. A broken file is never overwritten (the default stays in use and a warning is logged).
 * Emeralds are not listed here: they have their own options.
 */
public final class DecraftConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    /** One line of the file. {@code per} items come out of one block. */
    public record Raw(String item, String block, int per) {}

    private static final class File {
        List<Raw> entries = new ArrayList<>(List.of(new Raw("minecraft:iron_ingot", "minecraft:iron_block", 9)));
    }

    public record Entry(Item item, Item block, int per) {}

    private static Map<Item, Entry> table;

    private DecraftConfig() {}

    public static Path file() {
        return ModHelpers.configPath().resolve("villagertrading-decraft.json");
    }

    public static String defaultJson() {
        return GSON.toJson(new File());
    }

    /** Parses the file text. Null when it is broken. Entries with bad ids or a bad {@code per} are dropped. */
    public static List<Raw> parse(String json) {
        try {
            File f = GSON.fromJson(json, File.class);
            if (f == null || f.entries == null) {
                return null;
            }
            List<Raw> ok = new ArrayList<>();
            for (Raw r : f.entries) {
                if (r != null && r.item() != null && r.block() != null && r.per() >= 2 && r.per() <= 64) {
                    ok.add(r);
                }
            }
            return ok;
        } catch (JsonSyntaxException e) {
            return null;
        }
    }

    /** The un-craft rule of an item, or null when it is not configured. */
    public static Entry get(Item item) {
        return table().get(item);
    }

    public static synchronized void reload() {
        table = null;
    }

    private static synchronized Map<Item, Entry> table() {
        if (table == null) {
            table = load();
        }
        return table;
    }

    private static Map<Item, Entry> load() {
        Path file = file();
        List<Raw> raws = null;
        try {
            if (Files.exists(file)) {
                raws = parse(Files.readString(file));
                if (raws == null) {
                    VillagerTrading.LOGGER.warn("{} is not valid, using the default (iron only). The file was left untouched.", file);
                }
            } else {
                Files.createDirectories(file.getParent());
                Files.writeString(file, defaultJson());
            }
        } catch (IOException e) {
            VillagerTrading.LOGGER.warn("Could not read {}: {}", file, e.toString());
        }
        if (raws == null) {
            raws = parse(defaultJson());
        }
        Map<Item, Entry> map = new HashMap<>();
        for (Raw r : raws) {
            Item item = lookup(r.item()), block = lookup(r.block());
            if (item == null || block == null) {
                VillagerTrading.LOGGER.warn("Decraft entry ignored, unknown item: {} / {}", r.item(), r.block());
                continue;
            }
            map.put(item, new Entry(item, block, r.per()));
        }
        return map;
    }

    private static Item lookup(String id) {
        Identifier key = Identifier.tryParse(id);
        return key == null ? null : BuiltInRegistries.ITEM.getOptional(key).orElse(null);
    }
}
