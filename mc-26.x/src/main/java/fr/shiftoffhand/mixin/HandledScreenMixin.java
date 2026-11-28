package fr.shiftoffhand.mixin;

import fr.shiftoffhand.ShiftOffhandConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.lang.reflect.Method;

@Mixin(AbstractContainerScreen.class)
public abstract class HandledScreenMixin {
    @Shadow @Final protected AbstractContainerMenu menu;

    private static Method shiftoffhand$clickMethod;

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void shiftoffhand$onClick(Slot slot, int slotId, int button, @Coerce Object type, CallbackInfo ci) {
        if (slot == null || button != 0) return;
        if (!(type instanceof Enum<?> action) || !action.name().equals("QUICK_MOVE")) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) return;
        if (!mc.player.getOffhandItem().isEmpty()) return;   // seconde main occupee -> shift-clic classique
        if (!(slot.container instanceof Inventory)) return;
        if (slot.getContainerSlot() > 35) return;
        ItemStack stack = slot.getItem();
        if (!ShiftOffhandConfig.accepts(stack)) return;

        Object swap = null;
        for (Object c : action.getDeclaringClass().getEnumConstants()) {
            if (((Enum<?>) c).name().equals("SWAP")) swap = c;
        }
        if (swap == null) return;

        try {
            if (shiftoffhand$clickMethod == null) {
                for (Method m : mc.gameMode.getClass().getMethods()) {
                    Class<?>[] p = m.getParameterTypes();
                    if (p.length == 5 && p[0] == int.class && p[1] == int.class
                            && p[2] == int.class && p[3] == action.getDeclaringClass()) {
                        shiftoffhand$clickMethod = m;
                        break;
                    }
                }
            }
            if (shiftoffhand$clickMethod == null) return;
            shiftoffhand$clickMethod.invoke(mc.gameMode, menu.containerId, slotId, 40, swap, mc.player);
            ci.cancel();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
