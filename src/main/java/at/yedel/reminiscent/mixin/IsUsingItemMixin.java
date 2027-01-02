package at.yedel.reminiscent.mixin;



import at.yedel.reminiscent.config.BlockingMode;
import at.yedel.reminiscent.config.ReminiscentConfig;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.properties.conditional.IsUsingItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;



@Mixin(IsUsingItem.class)
public abstract class IsUsingItemMixin {
    @ModifyExpressionValue(method = "get", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isUsingItem()Z"))
    private boolean reminiscent$dropShieldWhenSwordBlocking(boolean original, @Local(argsOnly = true) ItemStack itemStack, @Local(argsOnly = true) LivingEntity owner, @Local(argsOnly = true) ItemDisplayContext context) {
        ReminiscentConfig config = ReminiscentConfig.getInstance();
        if (config.enabled) {
            if (context.firstPerson()) {
                if (config.enabledOnSelf && config.enabledInFirstPerson && config.selfMode == BlockingMode.SHIELD && itemStack.getItem() instanceof ShieldItem && owner.isUsingItem()) {
                    // we might be cancelling this
                    if (config.selfPredicate.test(owner.getUsedItemHand() == InteractionHand.MAIN_HAND ? owner.getOffhandItem() : owner.getMainHandItem())) return false;
                }
            }
        }
        return original;
    }
}
