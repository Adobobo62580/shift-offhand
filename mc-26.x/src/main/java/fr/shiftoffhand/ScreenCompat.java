package fr.shiftoffhand;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/** Ouvre un ecran quelle que soit la version 26.x (setScreen a ete renomme en setScreenAndShow en 26.2). */
final class ScreenCompat {
    private ScreenCompat() {}

    static void show(Screen screen) {
        Minecraft mc = Minecraft.getInstance();
        if (tryCall(mc, screen)) return;
        try {
            Field f = Minecraft.class.getField("gui");
            Object gui = f.get(mc);
            if (gui != null) tryCall(gui, screen);
        } catch (Exception ignored) {
        }
    }

    private static boolean tryCall(Object target, Screen screen) {
        for (String name : new String[]{"setScreenAndShow", "setScreen"}) {
            for (Method m : target.getClass().getMethods()) {
                if (!m.getName().equals(name) || m.getParameterCount() != 1) continue;
                if (!m.getParameterTypes()[0].isAssignableFrom(Screen.class)) continue;
                try {
                    m.invoke(target, screen);
                    return true;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
        return false;
    }
}
