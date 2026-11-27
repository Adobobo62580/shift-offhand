package fr.shiftoffhand.mixin;

import fr.shiftoffhand.ShiftOffhandConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class HandledScreenMixin {
    @Shadow @Final protected AbstractContainerMenu menu;

    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void shiftoffhand$onClick(Slot slot, int slotId, int button, ClickType type, CallbackInfo ci) {
        if (slot == null || type != ClickType.QUICK_MOVE || button != 0) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.gameMode == null) return;
        if (!(slot.container instanceof Inventory)) return;
        if (slot.getContainerSlot() > 35) return;
        ItemStack stack = slot.getItem();
        if (!ShiftOffhandConfig.accepts(stack)) return;
        mc.gameMode.handleInventoryMouseClick(menu.containerId, slotId, 40, ClickType.SWAP, mc.player);
        ci.cancel();
    }
}
