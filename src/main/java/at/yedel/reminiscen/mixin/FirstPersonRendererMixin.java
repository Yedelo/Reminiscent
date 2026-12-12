package at.yedel.reminiscen.mixin;



//~ if 26.3 'ItemInHandRenderer' -> 'FirstPersonHandsAndItemsRenderer' {
import at.yedel.reminiscen.config.ReminiscenConfig;
import at.yedel.reminiscen.features.ClientSideAutoBlock;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;



@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonRendererMixin {
    @Unique private boolean reminiscen$shouldAutoBlock = false;

    //~ if >=26.2 'renderArmWithItem' -> 'submitArmWithItem' {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void reminiscen$shouldAutoBlock(CallbackInfo ci, @Local(argsOnly = true) ItemStack itemStack, @Local(argsOnly = true) InteractionHand hand) {
        reminiscen$shouldAutoBlock = ReminiscenConfig.getInstance().enabled
            && ReminiscenConfig.getInstance().clientSideAutoBlockConfig.enabled
            && ReminiscenConfig.getInstance().clientSideAutoBlockConfig.enabledInFirstPerson
            && ClientSideAutoBlock.getInstance().shouldAutoBlock(itemStack)
            && hand == InteractionHand.MAIN_HAND;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;isUsingItem:Z"))
    private boolean reminiscen$isUsingItem(boolean original) {
        if (reminiscen$shouldAutoBlock) return true;
        return original;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;useItemRemainingTicks:I"))
    private int reminiscen$useItemRemainingTicks(int original) {
        if (reminiscen$shouldAutoBlock) return 1;
        return original;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;useItemHand:Lnet/minecraft/world/InteractionHand;"))
    private InteractionHand reminiscen$hand(InteractionHand original, @Local(argsOnly = true) InteractionHand hand) {
        if (reminiscen$shouldAutoBlock) return hand;
        return original;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getUseAnimation()Lnet/minecraft/world/item/ItemUseAnimation;"))
    private ItemUseAnimation reminiscen$useAnimation(ItemUseAnimation original) {
        if (reminiscen$shouldAutoBlock) return ItemUseAnimation.BLOCK;
        return original;
    }
    //~}
}
//~}
