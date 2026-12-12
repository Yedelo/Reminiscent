package at.yedel.reminiscen.mixin;



import at.yedel.reminiscen.config.ReminiscenConfig;
import at.yedel.reminiscen.features.ClientSideAutoBlock;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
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

    @Inject(method = "submitArmWithItem", at = @At("HEAD"))
    private void reminiscen$shouldAutoBlock(PlayerRenderState playerState, FirstPersonHandsAndItemsRenderState state, float partialTicks, float xRot, InteractionHand hand, float attack, ItemStack itemStack, float inverseArmHeight, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, int lightCoords, CallbackInfo ci) {
        if (ReminiscenConfig.getInstance().enabled) {
            if (ReminiscenConfig.getInstance().clientSideAutoBlockConfig.enabled && ReminiscenConfig.getInstance().clientSideAutoBlockConfig.enabledInFirstPerson) {
                if (ClientSideAutoBlock.getInstance().shouldAutoBlock(itemStack)) {
                    reminiscen$shouldAutoBlock = true;
                }
            }
        }
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;isUsingItem:Z"))
    private boolean reminiscen$isUsingItem(boolean original, @Local(argsOnly = true) ItemStack itemStack) {
        if (reminiscen$shouldAutoBlock) return true;
        return original;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/state/level/FirstPersonHandsAndItemsRenderState;useItemRemainingTicks:I"))
    private int reminiscen$useItemRemainingTicks(int original, @Local(argsOnly = true) ItemStack itemStack) {
        if (reminiscen$shouldAutoBlock) return 1;
        return original;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "FIELD", target = "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;useItemHand:Lnet/minecraft/world/InteractionHand;"))
    private InteractionHand reminiscen$hand(InteractionHand original, @Local(argsOnly = true) ItemStack itemStack, @Local(argsOnly = true) InteractionHand hand) {
        if (reminiscen$shouldAutoBlock) return hand;
        return original;
    }

    @ModifyExpressionValue(method = "submitArmWithItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;getUseAnimation()Lnet/minecraft/world/item/ItemUseAnimation;"))
    private ItemUseAnimation reminiscen$useAnimation(ItemUseAnimation original, @Local(argsOnly = true) ItemStack itemStack) {
        if (reminiscen$shouldAutoBlock) return ItemUseAnimation.BLOCK;
        return original;
    }
}
