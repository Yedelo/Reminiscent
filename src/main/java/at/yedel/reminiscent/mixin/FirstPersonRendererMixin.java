package at.yedel.reminiscent.mixin;



//~ if 26.3 'ItemInHandRenderer' -> 'FirstPersonHandsAndItemsRenderer' {
import at.yedel.reminiscent.config.ReminiscentConfig;
import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

//? if >=26.3



@Mixin(FirstPersonHandsAndItemsRenderer.class)
public abstract class FirstPersonRendererMixin {
    @Unique private boolean reminiscent$shouldShowUsingItem = false;
    @Unique private boolean reminiscent$doingShieldHandPass = false;

    //@TODO make compile for 26.2 and below
    //~ if >=26.2 'renderArmWithItem' -> 'submitArmWithItem' {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void reminiscent$decideUsingItem(CallbackInfo ci, @Local(argsOnly = true) /*? if >=26.3 {*/ FirstPersonHandsAndItemsRenderState state, @Local(argsOnly = true) PlayerRenderState playerRenderState /*?} else {*//*AbstractClientPlayer player*//*?}*/, @Local(argsOnly = true) ItemStack itemStack, @Local(argsOnly = true) InteractionHand hand) {
        ReminiscentConfig config = ReminiscentConfig.getInstance();
        reminiscent$shouldShowUsingItem = false;
        reminiscent$doingShieldHandPass = false;
        if (config.enabled && config.enabledOnSelf && config.enabledInFirstPerson) {
            boolean usingItem = state.useItemRemainingTicks > 0;
            InteractionHand useItemHand = playerRenderState.avatarRenderState.useItemHand;
            ItemStack mainHandItem = state.mainHandItem;
            ItemStack offHandItem = state.offHandItem;
            switch (config.selfMode) {
                case CLASSIC:
                    if (!usingItem && Minecraft.getInstance().options.keyUse.isDown() && config.selfPredicate.test(itemStack)) {
                        reminiscent$shouldShowUsingItem = true;
                    }
                    break;
                case SHIELD:
                    if (usingItem) {
                        boolean mainHandShield = mainHandItem.getItem() instanceof ShieldItem;

                        boolean offHandShield = offHandItem.getItem() instanceof ShieldItem;
                        if (hand == InteractionHand.MAIN_HAND) {
                            if (useItemHand == InteractionHand.OFF_HAND) {
                                if (offHandShield && config.selfPredicate.test(mainHandItem)) reminiscent$shouldShowUsingItem = true;
                            }
                            else {
                                if (mainHandShield && config.selfPredicate.test(offHandItem)) reminiscent$doingShieldHandPass = true;
                            }
                        }
                        else {
                            if (useItemHand == InteractionHand.MAIN_HAND) {
                                if (mainHandShield && config.selfPredicate.test(offHandItem)) reminiscent$shouldShowUsingItem = true;
                            }
                            else {
                                if (offHandShield && config.selfPredicate.test(mainHandItem)) reminiscent$doingShieldHandPass = true;
                            }
                        }
                    }
                    break;
                case AUTOBLOCK:
                    if (config.selfPredicate.test(itemStack)) {
                        reminiscent$shouldShowUsingItem = true;
                    }
                    break;
            }
        }
    }

    @Definition(id = "isUsingItem", field = "isUsingItem:Z")
    @Expression("?.isUsingItem")
    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 1))
    private boolean reminiscent$1(boolean original) {
        if (reminiscent$doingShieldHandPass) return false;
        if (reminiscent$shouldShowUsingItem) return true;
        return original;
    }

    @Definition(id = "useItemRemainingTicks", field = "useItemRemainingTicks:I")
    @Expression("?.useItemRemainingTicks > 0")
    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 1))
    private boolean reminiscent$2(boolean original) {
        if (reminiscent$doingShieldHandPass) return false;
        if (reminiscent$shouldShowUsingItem) return true;
        return original;
    }

    @Definition(id = "useItemHand", field = "useItemHand:Lnet/minecraft/world/InteractionHand;")
    @Expression("?.useItemHand == ?")
    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 1))
    private boolean reminiscent$3(boolean original) {
        if (reminiscent$doingShieldHandPass) return false;
        if (reminiscent$shouldShowUsingItem) return true;
        return original;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getUseAnimation()Lnet/minecraft/world/item/ItemUseAnimation;"))
    private ItemUseAnimation reminiscent$useAnimation(ItemUseAnimation original) {
        if (reminiscent$doingShieldHandPass) return ItemUseAnimation.NONE;
        if (reminiscent$shouldShowUsingItem) return ItemUseAnimation.BLOCK;
        return original;
    }
    //~}
}
//~}
