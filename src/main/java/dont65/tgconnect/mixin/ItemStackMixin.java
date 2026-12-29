package dont65.tgconnect.mixin;

import dont65.tgconnect.TgConnect;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

/** @author Dont65 */
// приём из мода Show & Tell (CC0): своя картинка в подсказке предмета
@Mixin(ItemStack.class)
public class ItemStackMixin {
    @Inject(method = "getTooltipImage", at = @At("HEAD"), cancellable = true)
    private void tgconnect$picture(CallbackInfoReturnable<Optional<TooltipComponent>> cir) {
        TgConnect.pictureTooltip((ItemStack) (Object) this).ifPresent(t -> cir.setReturnValue(Optional.of(t)));
    }
}
