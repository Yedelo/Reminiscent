package at.yedel.reminiscent.config;



import dev.isxander.yacl3.api.Binding;
import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import net.minecraft.network.chat.Component;



public class ShieldSwordBlockingConfig {
    @SerialEntry public boolean enabled = false;
    @SerialEntry public boolean enabledInFirstPerson = true;
    @SerialEntry public boolean enabledOnSelf = false;
    @SerialEntry public boolean enabledOnOtherPlayers = false;
    @SerialEntry public BlockingItemPredicate predicate = BlockingItemPredicate.SWORD;

    public static ConfigCategory createCategory(ShieldSwordBlockingConfig config, ShieldSwordBlockingConfig defaults) {
        return ConfigCategory.createBuilder()
            .name(Component.literal("Shield Sword Blocking"))
            .tooltip(Component.literal("Show the sword blocking animation in the main hand when using a shield in the off hand."))
            .option(Option.<Boolean>createBuilder()
                .name(Component.literal("Enabled"))
                .binding(
                    defaults.enabled,
                    () -> config.enabled,
                    (enabled) -> config.enabled = enabled
                )
                .controller(BooleanControllerBuilder::create)
                .build()
            )
            .option(Option.<Boolean>createBuilder()
                .name(Component.literal("Enabled in First Person"))
                .description(OptionDescription.of(Component.literal("Enable this option for yourself in first person.")))
                .binding(
                    defaults.enabledInFirstPerson,
                    () -> config.enabledInFirstPerson,
                    (enabledInFirstPerson) -> config.enabledInFirstPerson = enabledInFirstPerson
                )
                .controller(TickBoxControllerBuilder::create)
                .build()
            )
            .option(Option.<Boolean>createBuilder()
                .name(Component.literal("Enabled on Self"))
                .description(OptionDescription.of(Component.literal("Enable this option for yourself in third person.")))
                .binding(
                    defaults.enabledOnSelf,
                    () -> config.enabledOnSelf,
                    (enabledOnSelf) -> config.enabledOnSelf = enabledOnSelf
                )
                .controller(TickBoxControllerBuilder::create)
                .available(false)
                .build()
            )
            .option(Option.<Boolean>createBuilder()
                .name(Component.literal("Enabled on Other Players"))
                .description(OptionDescription.of(Component.literal("Enable this option for other players.")))
                .binding(
                    defaults.enabledOnOtherPlayers,
                    () -> config.enabledOnOtherPlayers,
                    (enabledOnOtherPlayers) -> config.enabledOnOtherPlayers = enabledOnOtherPlayers
                )
                .controller(TickBoxControllerBuilder::create)
                .available(false)
                .build()
            )
            .option(BlockingItemPredicate.createOption(Binding.generic(defaults.predicate, () -> config.predicate, (predicate) -> config.predicate = predicate)))
            .build();
    }
}
