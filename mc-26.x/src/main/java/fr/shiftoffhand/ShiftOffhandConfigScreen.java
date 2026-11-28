package fr.shiftoffhand;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Ecran de reglages ouvert depuis Mod Menu. */
public class ShiftOffhandConfigScreen extends Screen {
    private final Screen parent;

    public ShiftOffhandConfigScreen(Screen parent) {
        super(Component.literal("Quick Secondary Hand"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ShiftOffhandConfig.Data d = ShiftOffhandConfig.data();

        Button header = Button.builder(Component.literal("Quick Secondary Hand \u2014 Shift + clic gauche"), b -> {})
                .bounds(width / 2 - 140, 20, 280, 20).build();
        header.active = false;
        addRenderableWidget(header);

        int y = 52;
        y = option(y, "Mod", () -> d.enabled, v -> d.enabled = v);
        y = option(y, "Ender pearl", () -> d.ender_pearl, v -> d.ender_pearl = v);
        y = option(y, "Wind charge", () -> d.wind_charge, v -> d.wind_charge = v);
        y = option(y, "Seaux (tous les types)", () -> d.buckets, v -> d.buckets = v);
        y = option(y, "Totem d'immortalit\u00e9", () -> d.totem, v -> d.totem = v);
        y = option(y, "Feux d'artifice", () -> d.fireworks, v -> d.fireworks = v);
        y = option(y, "Blocs de construction", () -> d.building_blocks, v -> d.building_blocks = v);

        addRenderableWidget(Button.builder(Component.literal("Termin\u00e9"), b -> onClose())
                .bounds(width / 2 - 100, y + 8, 200, 20).build());
    }

    private int option(int y, String label, BooleanSupplier get, Consumer<Boolean> set) {
        addRenderableWidget(Button.builder(text(label, get.getAsBoolean()), b -> {
            boolean value = !get.getAsBoolean();
            set.accept(value);
            ShiftOffhandConfig.save();
            b.setMessage(text(label, value));
        }).bounds(width / 2 - 100, y, 200, 20).build());
        return y + 24;
    }

    private static Component text(String label, boolean on) {
        return Component.literal(label + " : " + (on ? "Activ\u00e9" : "D\u00e9sactiv\u00e9"));
    }

    @Override
    public void onClose() {
        if (minecraft != null) minecraft.setScreen(parent);
    }
}
