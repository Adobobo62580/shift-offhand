package fr.shiftoffhand.mixin;

import fr.shiftoffhand.ShiftOffhandConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
    @Shadow @org.spongepowered.asm.mixin.Final protected ScreenHandler handler;

    @Inject(method = "onMouseClick(Lnet/minecraft/screen/slot/Slot;IILnet/minecraft/screen/slot/SlotActionType;)V",
            at = @At("HEAD"), cancellable = true)
    private void shiftoffhand$onClick(Slot slot, int slotId, int button, SlotActionType type, CallbackInfo ci) {
        if (slot == null || type != SlotActionType.QUICK_MOVE || button != 0) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.interactionManager == null) return;
        if (!mc.player.getOffHandStack().isEmpty()) return;        // seconde main occupee -> shift-clic classique
        if (!(slot.inventory instanceof PlayerInventory)) return;  // seulement l'inventaire du joueur
        if (slot.getIndex() > 35) return;                          // pas armure / seconde main
        ItemStack stack = slot.getStack();
        if (!ShiftOffhandConfig.accepts(stack)) return;
        mc.interactionManager.clickSlot(handler.syncId, slotId, 40, SlotActionType.SWAP, mc.player);
        ci.cancel();
    }
}
