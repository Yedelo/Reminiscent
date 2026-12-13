package at.yedel.reminiscent.mixin;



import at.yedel.reminiscent.config.ReminiscentConfig;
import at.yedel.reminiscent.utils.LocalPlayerPredicate;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.item.properties.conditional.IsUsingItem;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;



@Mixin(IsUsingItem.class)
public abstract class IsUsingItemMixin {
    @ModifyExpressionValue(method = "get", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isUsingItem()Z"))
    private boolean reminiscent$dropShieldWhenSwordBlocking(boolean original, @Local(argsOnly = true) ItemStack itemStack, @Local(argsOnly = true) LivingEntity owner) {
        if (ReminiscentConfig.getInstance().enabled
            && ReminiscentConfig.getInstance().shieldSwordBlockingConfig.enabled
            && ReminiscentConfig.getInstance().shieldSwordBlockingConfig.enabledInFirstPerson || reminiscent$entityMatches(owner) // Entity is correct
            && itemStack.getItem() instanceof ShieldItem // item being tested for use is shield
            && original // is using that shield
            && ReminiscentConfig.getInstance().shieldSwordBlockingConfig.predicate.test(owner.getMainHandItem()) // and holding sword in main hand
        ) {
            return false;
        }
        return original;
    }

    @Unique
    private boolean reminiscent$entityMatches(Entity entity) {
        return entity instanceof LocalPlayer
            ? ReminiscentConfig.getInstance().clientSideAutoBlockConfig.enabledOnSelf
            : ReminiscentConfig.getInstance().clientSideAutoBlockConfig.enabledOnOtherPlayers;
    }
}
