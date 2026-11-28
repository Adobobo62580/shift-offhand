package fr.shiftoffhand;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.EmptyBlockGetter;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Config : .minecraft/config/shiftoffhand.json (rechargee automatiquement quand le fichier change). */
public class ShiftOffhandConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("shiftoffhand.json");
    private static Data data = new Data();
    private static long lastModified = -1;

    public static class Data {
        public boolean enabled = true;
        public boolean ender_pearl = true;
        public boolean wind_charge = true;
        public boolean buckets = true;          // tous les seaux (eau, lave, lait, neige poudreuse, mobs...)
        public boolean totem = true;
        public boolean fireworks = true;
        public boolean building_blocks = true;  // blocs pleins : laine, planches, pierre, terre, verre...
        public List<String> extra_items = new ArrayList<>(); // ex: ["minecraft:shield","minecraft:golden_apple"]
    }

    public static void load() {
        try {
            if (!Files.exists(FILE)) {
                Files.writeString(FILE, GSON.toJson(new Data()));
            }
            data = GSON.fromJson(Files.readString(FILE), Data.class);
            if (data == null) data = new Data();
            if (data.extra_items == null) data.extra_items = new ArrayList<>();
            lastModified = Files.getLastModifiedTime(FILE).toMillis();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static Data data() {
        reloadIfChanged();
        return data;
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(data));
            lastModified = Files.getLastModifiedTime(FILE).toMillis();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void reloadIfChanged() {
        try {
            if (Files.exists(FILE) && Files.getLastModifiedTime(FILE).toMillis() != lastModified) load();
        } catch (Exception ignored) {}
    }

    public static boolean accepts(ItemStack stack) {
        reloadIfChanged();
        if (!data.enabled || stack.isEmpty()) return false;
        Item item = stack.getItem();
        String id = BuiltInRegistries.ITEM.getKey(item).toString();

        if (data.extra_items.contains(id)) return true;
        if (data.ender_pearl && id.equals("minecraft:ender_pearl")) return true;
        if (data.wind_charge && id.equals("minecraft:wind_charge")) return true;
        if (data.totem && id.equals("minecraft:totem_of_undying")) return true;
        if (data.fireworks && id.equals("minecraft:firework_rocket")) return true;
        if (data.buckets && (id.equals("minecraft:bucket") || id.endsWith("_bucket"))) return true;
        if (data.building_blocks && item instanceof BlockItem bi) {
            Block b = bi.getBlock();
            if (b instanceof EntityBlock) return false;
            return Block.isShapeFullBlock(b.defaultBlockState().getCollisionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO));
        }
        return false;
    }
}
