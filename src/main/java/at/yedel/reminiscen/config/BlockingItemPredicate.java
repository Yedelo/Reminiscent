package at.yedel.reminiscent.config;



import dev.isxander.yacl3.api.Binding;
import dev.isxander.yacl3.api.NameableEnum;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.controller.ControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;



public enum BlockingItemPredicate implements NameableEnum {
    SWORD("Sword"),
    SWORD_OR_NONE("Sword or None"),
    ANY("Any");

    final String name;

    BlockingItemPredicate(String name) {
        this.name = name;
    }

    public boolean test(ItemStack itemStack) {
        return switch (this) {
            case SWORD -> itemStack.is(ItemTags.SWORDS);
            case SWORD_OR_NONE -> itemStack.is(ItemTags.SWORDS) || itemStack.getUseAnimation() == ItemUseAnimation.NONE;
            case ANY -> !itemStack.isEmpty();
        };
    }

    public static Option<BlockingItemPredicate> createOption(Binding<BlockingItemPredicate> binding) {
        return Option.<BlockingItemPredicate>createBuilder()
            .name(Component.literal("Blocking Item Predicate"))
            .description(OptionDescription.of(Component.literal("Controls which items are considered as blocking.\n\nSword: Only swords are considered as blocking.\nSword or None: Swords or items with no use animation are considered as blocking.\nAny: All items are considered as blocking.")))
            .binding(binding)
            .controller((option) -> EnumControllerBuilder.create(option).enumClass(BlockingItemPredicate.class))
            .build();
    }

    @Override
    public Component getDisplayName() {
        return Component.literal(name);
    }
}
