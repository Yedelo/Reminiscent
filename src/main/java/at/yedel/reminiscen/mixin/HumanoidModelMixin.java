package at.yedel.reminiscent.mixin;



import at.yedel.reminiscent.config.ReminiscentConfig;
import at.yedel.reminiscent.utils.LocalPlayerPredicate;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;



@Mixin(HumanoidModel.class)
public abstract class HumanoidModelMixin<T extends HumanoidRenderState> {
    @Unique private boolean reminiscent$shouldShieldSwordBlock = false;
    @Unique private boolean reminiscent$shouldAutoBlock = false;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("HEAD"))
    private void reminiscent$shouldAutoBlock(T state, CallbackInfo ci) {
        ItemStack offHandItem = state.mainArm == HumanoidArm.LEFT ? state.leftHandItemStack : state.rightHandItemStack;
        reminiscent$shouldShieldSwordBlock = ReminiscentConfig.getInstance().enabled
            && ReminiscentConfig.getInstance().shieldSwordBlockingConfig.enabled
            && reminiscent$entityMatches(state) // Correct entity
            && offHandItem.getItem() instanceof ShieldItem // is holding shield
            && state.isUsingItem // is using that shield
            && ReminiscentConfig.getInstance().shieldSwordBlockingConfig.predicate.test(state.getMainHandItemStack()); // is sword in main hand

        reminiscent$shouldAutoBlock = ReminiscentConfig.getInstance().enabled
            && ReminiscentConfig.getInstance().clientSideAutoBlockConfig.enabled
            && reminiscent$entityMatches(state) // correct entity
            && ReminiscentConfig.getInstance().clientSideAutoBlockConfig.predicate.test(state.getMainHandItemStack()); // is sword in main hand
    }

    @ModifyExpressionValue(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;isUsingItem:Z"))
    private boolean reminiscent$isUsingItem(boolean original) {
        if (reminiscent$shouldAutoBlock) return true;
        return original;
    }

    @ModifyReceiver(method = "poseLeftArm", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/HumanoidModel$ArmPose;ordinal()I"))
    private HumanoidModel.ArmPose reminiscent$leftArmPose(HumanoidModel.ArmPose original, @Local(argsOnly = true) HumanoidRenderState state) {
        if (reminiscent$shouldShieldSwordBlock && state.mainArm == HumanoidArm.RIGHT) return HumanoidModel.ArmPose.EMPTY;
        if ((reminiscent$shouldAutoBlock || reminiscent$shouldShieldSwordBlock) && state.mainArm == HumanoidArm.LEFT) return HumanoidModel.ArmPose.BLOCK;
        return original;
    }

    @ModifyReceiver(method = "poseRightArm", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/HumanoidModel$ArmPose;ordinal()I"))
    private HumanoidModel.ArmPose reminiscent$rightArmPose(HumanoidModel.ArmPose original, @Local(argsOnly = true) HumanoidRenderState state) {
        if (reminiscent$shouldShieldSwordBlock && state.mainArm == HumanoidArm.LEFT) return HumanoidModel.ArmPose.EMPTY;
        if ((reminiscent$shouldAutoBlock || reminiscent$shouldShieldSwordBlock) && state.mainArm == HumanoidArm.RIGHT) return HumanoidModel.ArmPose.BLOCK;
        return original;
    }

    @Unique
    private boolean reminiscent$entityMatches(HumanoidRenderState state) {
        boolean isLocalPlayer = LocalPlayerPredicate.isLocalPlayer(state);
        return isLocalPlayer
            ? ReminiscentConfig.getInstance().clientSideAutoBlockConfig.enabledOnSelf
            : ReminiscentConfig.getInstance().clientSideAutoBlockConfig.enabledOnOtherPlayers;
    }
}
