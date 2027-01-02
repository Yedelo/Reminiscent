package at.yedel.reminiscent.mixin;



//~ if 26.3 'ItemInHandRenderer' -> 'FirstPersonHandsAndItemsRenderer' {
import at.yedel.reminiscent.config.ReminiscentConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
//? if >=26.3
 import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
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
    //~ if >=26.2 'renderArmWithItem' -> 'submitArmWithItem' {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void reminiscent$shouldAutoBlock(CallbackInfo ci, @Local(argsOnly = true) /*? if >=26.3 {*/ FirstPersonHandsAndItemsRenderState state/*?} else {*//*AbstractClientPlayer player*//*?}*/, @Local(argsOnly = true) ItemStack itemStack, @Local(argsOnly = true) InteractionHand hand) {

    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(/*? if >=26.3 {*/value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;isUsingItem:Z"/*?} else {*//*value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;isUsingItem()Z"*//*?}*/))
    private boolean reminiscent$isUsingItem(boolean original) {
        return original;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(/*? if >=26.3 {*/value = "FIELD", target = "Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;useItemRemainingTicks:I"/*?} else {*//*value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;getUseItemRemainingTicks()I"*//*?}*/))
    private int reminiscent$useItemRemainingTicks(int original) {
        return original;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = /*? if >=26.3 {*/@At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;useItemHand:Lnet/minecraft/world/InteractionHand;")/*?} else {*//*@At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;getUsedItemHand()Lnet/minecraft/world/InteractionHand;")*//*?}*/)
    private InteractionHand reminiscent$hand(InteractionHand original, @Local(argsOnly = true) InteractionHand hand) {
        return original;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getUseAnimation()Lnet/minecraft/world/item/ItemUseAnimation;"))
    private ItemUseAnimation reminiscent$useAnimation(ItemUseAnimation original) {
        return original;
    }
    //~}
}
//~}
