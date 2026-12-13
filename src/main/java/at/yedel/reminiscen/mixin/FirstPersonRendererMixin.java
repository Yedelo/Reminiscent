package at.yedel.reminiscen.mixin;



//~ if 26.3 'ItemInHandRenderer' -> 'FirstPersonHandsAndItemsRenderer' {
import at.yedel.reminiscen.config.ReminiscenConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;



@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonRendererMixin {
    @Unique private boolean reminiscen$shouldShieldSwordBlock = false;
    @Unique private boolean reminiscen$passingOffHandAnimation = false;
    @Unique private boolean reminiscen$shouldAutoBlock = false;

    //~ if >=26.2 'renderArmWithItem' -> 'submitArmWithItem' {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void reminiscen$shouldAutoBlock(CallbackInfo ci, @Local(argsOnly = true) FirstPersonHandsAndItemsRenderState state, @Local(argsOnly = true) ItemStack itemStack, @Local(argsOnly = true) InteractionHand hand) {
        reminiscen$shouldShieldSwordBlock = ReminiscenConfig.getInstance().enabled
            && ReminiscenConfig.getInstance().shieldSwordBlockingConfig.enabled
            && ReminiscenConfig.getInstance().shieldSwordBlockingConfig.enabledInFirstPerson
            && state.offHandItem.getItem() instanceof ShieldItem // Holding shield in off-hand
            && state.useItemRemainingTicks > 0 // Using item
            && ReminiscenConfig.getInstance().shieldSwordBlockingConfig.predicate.test(state.mainHandItem); // Holding sword in main hand
        reminiscen$passingOffHandAnimation = reminiscen$shouldShieldSwordBlock && hand == InteractionHand.OFF_HAND;

        reminiscen$shouldAutoBlock = ReminiscenConfig.getInstance().enabled
            && ReminiscenConfig.getInstance().clientSideAutoBlockConfig.enabled
            && ReminiscenConfig.getInstance().clientSideAutoBlockConfig.enabledInFirstPerson
            && ReminiscenConfig.getInstance().clientSideAutoBlockConfig.predicate.test(itemStack) // Holding sword
            && hand == InteractionHand.MAIN_HAND; // in main hand
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;isUsingItem:Z"))
    private boolean reminiscen$isUsingItem(boolean original) {
        if (reminiscen$passingOffHandAnimation) return false;
        if (reminiscen$shouldAutoBlock || reminiscen$shouldShieldSwordBlock) return true;
        return original;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;useItemRemainingTicks:I"))
    private int reminiscen$useItemRemainingTicks(int original) {
        if (reminiscen$passingOffHandAnimation) return 0;
        if (reminiscen$shouldAutoBlock || reminiscen$shouldShieldSwordBlock) return 1;
        return original;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;useItemHand:Lnet/minecraft/world/InteractionHand;"))
    private InteractionHand reminiscen$hand(InteractionHand original, @Local(argsOnly = true) InteractionHand hand) {
        if (reminiscen$passingOffHandAnimation) return null;
        if (reminiscen$shouldAutoBlock || reminiscen$shouldShieldSwordBlock) return hand;
        return original;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getUseAnimation()Lnet/minecraft/world/item/ItemUseAnimation;"))
    private ItemUseAnimation reminiscen$useAnimation(ItemUseAnimation original) {
        if (reminiscen$passingOffHandAnimation) return ItemUseAnimation.NONE;
        if (reminiscen$shouldAutoBlock || reminiscen$shouldShieldSwordBlock) return ItemUseAnimation.BLOCK;
        return original;
    }
    //~}
}
//~}
