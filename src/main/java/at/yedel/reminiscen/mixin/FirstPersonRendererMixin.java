package at.yedel.reminiscent.mixin;



//~ if 26.3 'ItemInHandRenderer' -> 'FirstPersonHandsAndItemsRenderer' {
import at.yedel.reminiscent.config.ReminiscentConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
//? if >=26.3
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
    @Unique private boolean reminiscent$shouldShieldSwordBlock = false;
    @Unique private boolean reminiscent$passingOffHandAnimation = false;
    @Unique private boolean reminiscent$shouldAutoBlock = false;

    //~ if >=26.2 'renderArmWithItem' -> 'submitArmWithItem' {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void reminiscent$shouldAutoBlock(CallbackInfo ci, @Local(argsOnly = true) /*? if >=26.3 {*/ FirstPersonHandsAndItemsRenderState state/*?} else {*//*AbstractClientPlayer player*//*?}*/, @Local(argsOnly = true) ItemStack itemStack, @Local(argsOnly = true) InteractionHand hand) {
        reminiscent$shouldShieldSwordBlock = ReminiscentConfig.getInstance().enabled
            && ReminiscentConfig.getInstance().shieldSwordBlockingConfig.enabled
            && ReminiscentConfig.getInstance().shieldSwordBlockingConfig.enabledInFirstPerson
            //~ if >=26.3 'player.getOffhandItem()' -> 'state.offHandItem'
            && state.offHandItem.getItem() instanceof ShieldItem // Holding shield in off-hand
            //~ if >=26.3 'player.getUseItemRemainingTicks()' -> 'state.useItemRemainingTicks'
            && state.useItemRemainingTicks > 0 // Using item
            //~ if >=26.3 'player.getMainHandItem()' -> 'state.mainHandItem'
            && ReminiscentConfig.getInstance().shieldSwordBlockingConfig.predicate.test(state.mainHandItem); // Holding sword in main hand
        reminiscent$passingOffHandAnimation = reminiscent$shouldShieldSwordBlock && hand == InteractionHand.OFF_HAND;

        reminiscent$shouldAutoBlock = ReminiscentConfig.getInstance().enabled
            && ReminiscentConfig.getInstance().clientSideAutoBlockConfig.enabled
            && ReminiscentConfig.getInstance().clientSideAutoBlockConfig.enabledInFirstPerson
            && ReminiscentConfig.getInstance().clientSideAutoBlockConfig.predicate.test(itemStack) // Holding sword
            && hand == InteractionHand.MAIN_HAND; // in main hand
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(/*? if >=26.3 {*/value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;isUsingItem:Z"/*?} else {*//*value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;isUsingItem()Z"*//*?}*/))
    private boolean reminiscent$isUsingItem(boolean original) {
        if (reminiscent$passingOffHandAnimation) return false;
        if (reminiscent$shouldAutoBlock || reminiscent$shouldShieldSwordBlock) return true;
        return original;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(/*? if >=26.3 {*/value = "FIELD", target = "Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;useItemRemainingTicks:I"/*?} else {*//*value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;getUseItemRemainingTicks()I"*//*?}*/))
    private int reminiscent$useItemRemainingTicks(int original) {
        if (reminiscent$passingOffHandAnimation) return 0;
        if (reminiscent$shouldAutoBlock || reminiscent$shouldShieldSwordBlock) return 1;
        return original;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = /*? if >=26.3 {*/@At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;useItemHand:Lnet/minecraft/world/InteractionHand;")/*?} else {*//*@At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;getUsedItemHand()Lnet/minecraft/world/InteractionHand;")*//*?}*/)
    private InteractionHand reminiscent$hand(InteractionHand original, @Local(argsOnly = true) InteractionHand hand) {
        if (reminiscent$passingOffHandAnimation) return null;
        if (reminiscent$shouldAutoBlock || reminiscent$shouldShieldSwordBlock) return hand;
        return original;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getUseAnimation()Lnet/minecraft/world/item/ItemUseAnimation;"))
    private ItemUseAnimation reminiscent$useAnimation(ItemUseAnimation original) {
        if (reminiscent$passingOffHandAnimation) return ItemUseAnimation.NONE;
        if (reminiscent$shouldAutoBlock || reminiscent$shouldShieldSwordBlock) return ItemUseAnimation.BLOCK;
        return original;
    }
    //~}
}
//~}
