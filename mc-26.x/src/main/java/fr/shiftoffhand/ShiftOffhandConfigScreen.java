package fr.shiftoffhand;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Ecran de reglages (Mod Menu) : panneau style inventaire, vraies icones d'objets, LED vert/rouge. */
public class ShiftOffhandConfigScreen extends Screen {
    private static final int CELL = 156, GAP = 8, PAD = 10, HEADER = 34;
    private static final int VIOLET = 0x301666, TEAL = 0x0A565C;

    private final Screen parent;
    private final List<Row> rows = new ArrayList<>();
    private int panelX, panelY, panelW, panelH;

    private static final class Row {
        ItemStack icon;
        String label;
        BooleanSupplier get;
        Button button;
        int slotX, slotY;
    }

    public ShiftOffhandConfigScreen(Screen parent) {
        super(Component.literal("Quick Secondary Hand"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        rows.clear();
        ShiftOffhandConfig.Data d = ShiftOffhandConfig.data();
        int cols = width >= 348 ? 2 : 1;
        int innerW = cols * CELL + (cols - 1) * GAP;
        int catRows = (6 + cols - 1) / cols;
        panelW = innerW + PAD * 2;
        panelH = HEADER + 8 + 20 + 6 + catRows * 24 + 8 + 20 + 10;
        panelX = (width - panelW) / 2;
        panelY = Math.max(4, (height - panelH) / 2);

        int x0 = panelX + PAD;
        int y0 = panelY + HEADER + 8;
        addRow(new ItemStack(Items.SHIELD), "Mod activ\u00e9", x0, y0, innerW, () -> d.enabled, v -> d.enabled = v);

        int cy = y0 + 26;
        addRow(new ItemStack(Items.ENDER_PEARL), "Ender pearl", cellX(0, cols, x0), cellY(0, cols, cy), CELL, () -> d.ender_pearl, v -> d.ender_pearl = v);
        addRow(new ItemStack(Items.WIND_CHARGE), "Wind charge", cellX(1, cols, x0), cellY(1, cols, cy), CELL, () -> d.wind_charge, v -> d.wind_charge = v);
        addRow(new ItemStack(Items.WATER_BUCKET), "Seaux (tous)", cellX(2, cols, x0), cellY(2, cols, cy), CELL, () -> d.buckets, v -> d.buckets = v);
        addRow(new ItemStack(Items.TOTEM_OF_UNDYING), "Totem d'immortalit\u00e9", cellX(3, cols, x0), cellY(3, cols, cy), CELL, () -> d.totem, v -> d.totem = v);
        addRow(new ItemStack(Items.FIREWORK_ROCKET), "Feux d'artifice", cellX(4, cols, x0), cellY(4, cols, cy), CELL, () -> d.fireworks, v -> d.fireworks = v);
        addRow(blockIcon(), "Blocs de construction", cellX(5, cols, x0), cellY(5, cols, cy), CELL, () -> d.building_blocks, v -> d.building_blocks = v);

        addRenderableWidget(Button.builder(Component.literal("Termin\u00e9"), b -> onClose())
                .bounds(width / 2 - 50, panelY + panelH - 30, 100, 20).build());
    }

    /** Icone des blocs de construction : cherchee par nom pour ne pas casser si Mojang renomme la laine. */
    private static ItemStack blockIcon() {
        for (String n : new String[]{"RED_WOOL", "WHITE_WOOL", "OAK_PLANKS", "STONE"}) {
            try {
                Object o = Items.class.getField(n).get(null);
                if (o instanceof net.minecraft.world.item.Item item) return new ItemStack(item);
            } catch (Exception ignored) {
            }
        }
        return new ItemStack(Items.ENDER_PEARL);
    }

    private static int cellX(int i, int cols, int x0) { return x0 + (i % cols) * (CELL + GAP); }
    private static int cellY(int i, int cols, int y0) { return y0 + (i / cols) * 24; }

    private void addRow(ItemStack icon, String label, int x, int y, int w, BooleanSupplier get, Consumer<Boolean> set) {
        Row r = new Row();
        r.icon = icon;
        r.label = label;
        r.get = get;
        r.slotX = x;
        r.slotY = y + 1;
        r.button = Button.builder(label(r), b -> {
            set.accept(!get.getAsBoolean());
            ShiftOffhandConfig.save();
            b.setMessage(label(r));
        }).bounds(x + 22, y, w - 22, 20).build();
        addRenderableWidget(r.button);
        rows.add(r);
    }

    private static Component label(Row r) {
        return Component.literal(r.label).withStyle(r.get.getAsBoolean() ? ChatFormatting.GREEN : ChatFormatting.GRAY);
    }

    private static int lerp(int a, int b, float t) {
        int ar = a >> 16 & 255, ag = a >> 8 & 255, ab = a & 255;
        int br = b >> 16 & 255, bg = b >> 8 & 255, bb = b & 255;
        return 0xFF000000 | (int) (ar + (br - ar) * t) << 16 | (int) (ag + (bg - ag) * t) << 8 | (int) (ab + (bb - ab) * t);
    }

    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(g, mouseX, mouseY, partialTick);
        int x = panelX, y = panelY, w = panelW, h = panelH;

        g.fill(x, y, x + w, y + h, 0xFF000000);
        g.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFFC6C6C6);
        g.fill(x + 1, y + 1, x + w - 2, y + 3, 0xFFFFFFFF);
        g.fill(x + 1, y + 1, x + 3, y + h - 2, 0xFFFFFFFF);
        g.fill(x + 2, y + h - 3, x + w - 1, y + h - 1, 0xFF555555);
        g.fill(x + w - 3, y + 2, x + w - 1, y + h - 1, 0xFF555555);

        for (int i = 0; i < w - 4; i += 2) {
            g.fill(x + 2 + i, y + 2, Math.min(x + 4 + i, x + w - 2), y + HEADER, lerp(VIOLET, TEAL, (float) i / (w - 4)));
        }
        g.fill(x + 2, y + HEADER, x + w - 2, y + HEADER + 2, 0xFF373737);
        g.centeredText(font, title, width / 2, y + 7, 0xFFFFFFFF);
        g.centeredText(font, Component.literal("Shift + clic gauche \u2192 seconde main (si vide)"), width / 2, y + 20, 0xFF9FF5E4);

        for (Row r : rows) {
            int sx = r.slotX, sy = r.slotY;
            g.fill(sx, sy, sx + 18, sy + 18, 0xFF8B8B8B);
            g.fill(sx, sy, sx + 17, sy + 1, 0xFF373737);
            g.fill(sx, sy, sx + 1, sy + 17, 0xFF373737);
            g.fill(sx + 1, sy + 17, sx + 18, sy + 18, 0xFFFFFFFF);
            g.fill(sx + 17, sy + 1, sx + 18, sy + 18, 0xFFFFFFFF);
            g.item(r.icon, sx + 1, sy + 1);
            if (!r.get.getAsBoolean()) g.fill(sx + 1, sy + 1, sx + 17, sy + 17, 0xB08B8B8B);
        }
    }

    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        for (Row r : rows) {
            int lx = r.button.getX() + 4, ly = r.button.getY() + 7;
            g.fill(lx - 1, ly - 1, lx + 7, ly + 7, 0xFF000000);
            g.fill(lx, ly, lx + 6, ly + 6, r.get.getAsBoolean() ? 0xFF55FF55 : 0xFFFF5555);
        }
    }

    public void onClose() {
        ScreenCompat.show(parent);
    }
}
