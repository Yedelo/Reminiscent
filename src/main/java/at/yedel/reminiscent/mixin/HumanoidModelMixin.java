package at.yedel.reminiscent.mixin;



import at.yedel.reminiscent.config.ReminiscentConfig;
import at.yedel.reminiscent.utils.LocalPlayerPredicate;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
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


    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("HEAD"))
    private void reminiscent$shouldAutoBlock(T state, CallbackInfo ci) {

    }

    @ModifyExpressionValue(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;isUsingItem:Z"))
    private boolean reminiscent$isUsingItem(boolean original) {
        return original;
    }

    @ModifyReceiver(method = "poseLeftArm", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/HumanoidModel$ArmPose;ordinal()I"))
    private HumanoidModel.ArmPose reminiscent$leftArmPose(HumanoidModel.ArmPose original, @Local(argsOnly = true) HumanoidRenderState state) {
        return original;
    }

    @ModifyReceiver(method = "poseRightArm", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/HumanoidModel$ArmPose;ordinal()I"))
    private HumanoidModel.ArmPose reminiscent$rightArmPose(HumanoidModel.ArmPose original, @Local(argsOnly = true) HumanoidRenderState state) {
        return original;
    }
}
