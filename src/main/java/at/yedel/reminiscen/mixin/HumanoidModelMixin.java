package at.yedel.reminiscen.mixin;



import at.yedel.reminiscen.config.ReminiscenConfig;
import at.yedel.reminiscen.utils.LocalPlayerPredicate;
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
    @Unique private boolean reminiscen$shouldShieldSwordBlock = false;
    @Unique private boolean reminiscen$shouldAutoBlock = false;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("HEAD"))
    private void reminiscen$shouldAutoBlock(T state, CallbackInfo ci) {
        ItemStack offHandItem = state.mainArm == HumanoidArm.LEFT ? state.leftHandItemStack : state.rightHandItemStack;
        reminiscen$shouldShieldSwordBlock = ReminiscenConfig.getInstance().enabled
            && ReminiscenConfig.getInstance().shieldSwordBlockingConfig.enabled
            && reminiscen$entityMatches(state) // Correct entity
            && offHandItem.getItem() instanceof ShieldItem // is holding shield
            && state.isUsingItem // is using that shield
            && ReminiscenConfig.getInstance().shieldSwordBlockingConfig.predicate.test(state.getMainHandItemStack()); // is sword in main hand

        reminiscen$shouldAutoBlock = ReminiscenConfig.getInstance().enabled
            && ReminiscenConfig.getInstance().clientSideAutoBlockConfig.enabled
            && reminiscen$entityMatches(state) // correct entity
            && ReminiscenConfig.getInstance().clientSideAutoBlockConfig.predicate.test(state.getMainHandItemStack()); // is sword in main hand
    }

    @ModifyExpressionValue(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;isUsingItem:Z"))
    private boolean reminiscen$isUsingItem(boolean original) {
        if (reminiscen$shouldAutoBlock) return true;
        return original;
    }

    @ModifyReceiver(method = "poseLeftArm", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/HumanoidModel$ArmPose;ordinal()I"))
    private HumanoidModel.ArmPose reminiscen$leftArmPose(HumanoidModel.ArmPose original, @Local(argsOnly = true) HumanoidRenderState state) {
        if (reminiscen$shouldShieldSwordBlock && state.mainArm == HumanoidArm.RIGHT) return HumanoidModel.ArmPose.EMPTY;
        if ((reminiscen$shouldAutoBlock || reminiscen$shouldShieldSwordBlock) && state.mainArm == HumanoidArm.LEFT) return HumanoidModel.ArmPose.BLOCK;
        return original;
    }

    @ModifyReceiver(method = "poseRightArm", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/HumanoidModel$ArmPose;ordinal()I"))
    private HumanoidModel.ArmPose reminiscen$rightArmPose(HumanoidModel.ArmPose original, @Local(argsOnly = true) HumanoidRenderState state) {
        if (reminiscen$shouldShieldSwordBlock && state.mainArm == HumanoidArm.LEFT) return HumanoidModel.ArmPose.EMPTY;
        if ((reminiscen$shouldAutoBlock || reminiscen$shouldShieldSwordBlock) && state.mainArm == HumanoidArm.RIGHT) return HumanoidModel.ArmPose.BLOCK;
        return original;
    }

    @Unique
    private boolean reminiscen$entityMatches(HumanoidRenderState state) {
        boolean isLocalPlayer = LocalPlayerPredicate.isLocalPlayer(state);
        return isLocalPlayer
            ? ReminiscenConfig.getInstance().clientSideAutoBlockConfig.enabledOnSelf
            : ReminiscenConfig.getInstance().clientSideAutoBlockConfig.enabledOnOtherPlayers;
    }
}
