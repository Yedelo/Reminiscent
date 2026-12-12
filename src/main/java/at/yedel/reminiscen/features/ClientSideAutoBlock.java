package at.yedel.reminiscen.features;



import at.yedel.reminiscen.config.ReminiscenConfig;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;



public class ClientSideAutoBlock {
    public static final ClientSideAutoBlock INSTANCE = new ClientSideAutoBlock();

    public static ClientSideAutoBlock getInstance() {
        return INSTANCE;
    }

    private ClientSideAutoBlock() {}

    public boolean shouldAutoBlock(ItemStack itemStack) {
        return switch (ReminiscenConfig.getInstance().clientSideAutoBlockConfig.predicate) {
            case SWORD -> itemStack.is(ItemTags.SWORDS);
            case SWORD_OR_NONE -> itemStack.is(ItemTags.SWORDS) || itemStack.getUseAnimation() == ItemUseAnimation.NONE;
            case ANY -> !itemStack.isEmpty();
        };
    }
}
