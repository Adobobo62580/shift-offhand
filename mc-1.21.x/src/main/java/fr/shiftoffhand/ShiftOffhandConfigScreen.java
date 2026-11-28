package fr.shiftoffhand;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

/** Ecran de reglages ouvert depuis Mod Menu. */
public class ShiftOffhandConfigScreen extends Screen {
    private final Screen parent;

    public ShiftOffhandConfigScreen(Screen parent) {
        super(Text.literal("Quick Secondary Hand"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        ShiftOffhandConfig.Data d = ShiftOffhandConfig.data();
        int y = 44;
        y = option(y, "Mod", () -> d.enabled, v -> d.enabled = v);
        y = option(y, "Ender pearl", () -> d.ender_pearl, v -> d.ender_pearl = v);
        y = option(y, "Wind charge", () -> d.wind_charge, v -> d.wind_charge = v);
        y = option(y, "Seaux (tous les types)", () -> d.buckets, v -> d.buckets = v);
        y = option(y, "Totem d'immortalit\u00e9", () -> d.totem, v -> d.totem = v);
        y = option(y, "Feux d'artifice", () -> d.fireworks, v -> d.fireworks = v);
        y = option(y, "Blocs de construction", () -> d.building_blocks, v -> d.building_blocks = v);

        addDrawableChild(ButtonWidget.builder(Text.literal("Termin\u00e9"), b -> close())
                .dimensions(width / 2 - 100, y + 8, 200, 20).build());
    }

    private int option(int y, String label, BooleanSupplier get, Consumer<Boolean> set) {
        addDrawableChild(ButtonWidget.builder(text(label, get.getAsBoolean()), b -> {
            boolean value = !get.getAsBoolean();
            set.accept(value);
            ShiftOffhandConfig.save();
            b.setMessage(text(label, value));
        }).dimensions(width / 2 - 100, y, 200, 20).build());
        return y + 24;
    }

    private static Text text(String label, boolean on) {
        return Text.literal(label + " : " + (on ? "Activ\u00e9" : "D\u00e9sactiv\u00e9"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        super.render(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, 14, 0xFFFFFF);
        context.drawCenteredTextWithShadow(textRenderer,
                Text.literal("Objets envoy\u00e9s en seconde main avec Shift + clic gauche"),
                width / 2, 28, 0xAAAAAA);
    }

    @Override
    public void close() {
        if (client != null) client.setScreen(parent);
    }
}
