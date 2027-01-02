package at.yedel.reminiscent.config;



import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import dev.isxander.yacl3.config.v2.api.ConfigClassHandler;
import dev.isxander.yacl3.config.v2.api.SerialEntry;
import dev.isxander.yacl3.config.v2.api.serializer.GsonConfigSerializerBuilder;
/*? if fabric {*/
import net.fabricmc.loader.api.FabricLoader;
/*?} elif neoforge {*/
/*import net.neoforged.fml.loading.FMLPaths;
*//*?}*/
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.nio.file.Path;



public class ReminiscentConfig {
    /*? if fabric {*/
    private static final Path CONFIG_FILE_PATH = FabricLoader.getInstance().getConfigDir().resolve("reminiscent.json");
    /*?} else if neoforge {*/
    /*private static final Path CONFIG_FILE_PATH = FMLPaths.CONFIGDIR.get().resolve("reminiscent.json");
    *//*?}*/
    public static final ConfigClassHandler<ReminiscentConfig> HANDLER = ConfigClassHandler.createBuilder(ReminiscentConfig.class)
        .id(Identifier.fromNamespaceAndPath("reminiscent", "reminiscent-config"))
        .serializer(
            config -> GsonConfigSerializerBuilder.create(config)
                .setPath(CONFIG_FILE_PATH)
                .setJson5(false)
                .build()
        )
        .build();

    public static ReminiscentConfig getInstance() {
        return HANDLER.instance();
    }

    public static void init() {
        HANDLER.load();
    }

    @SerialEntry public boolean enabled = true;
    @SerialEntry public boolean enabledOnSelf = false;
    @SerialEntry public BlockingMode selfMode = BlockingMode.CLASSIC;
    @SerialEntry public BlockingItemPredicate selfPredicate = BlockingItemPredicate.SWORD;
    @SerialEntry public boolean enabledInFirstPerson = true;
    @SerialEntry public boolean enabledInThirdPerson = true;
    @SerialEntry public boolean enabledOnOtherPlayers = false;
    //@TODO prevent this from being classic since it doesn't apply to other players
    @SerialEntry public BlockingMode otherMode = BlockingMode.SHIELD;
    @SerialEntry public BlockingItemPredicate otherPredicate = BlockingItemPredicate.SWORD;

    public static Screen getScreen(Screen parent) {
        return YetAnotherConfigLib.create(HANDLER, (defaults, config, builder) -> {
            builder.title(Component.literal("Reminiscent Config"));
            builder.category(ConfigCategory.createBuilder().name(Component.literal("General"))
                .option(Option.<Boolean>createBuilder()
                    .name(Component.literal("Enabled"))
                    .description(OptionDescription.of(Component.literal("Global toggle for the mod.")))
                    .binding(
                        defaults.enabled,
                        () -> config.enabled,
                        (enabled) -> config.enabled = enabled
                    )
                    .controller(BooleanControllerBuilder::create)
                    .build()
                )
                .build()
            );
            builder.category(ConfigCategory.createBuilder().name(Component.literal("Self"))
                .option(Option.<Boolean>createBuilder()
                    .name(Component.literal("Enabled on Self"))
                    .description(OptionDescription.of(Component.literal("Enables sword blocking features on yourself.")))
                    .binding(
                        defaults.enabledOnSelf,
                        () -> config.enabledOnSelf,
                        (enabledOnSelf) -> config.enabledOnSelf = enabledOnSelf
                    )
                    .controller(BooleanControllerBuilder::create)
                    .build()
                )
                .option(Option.<BlockingMode>createBuilder()
                    .name(Component.literal("Blocking Mode"))
                    .description(OptionDescription.of(Component.literal("When sword blocking activates.\nClassic: Sword blocking shows when right clicking.\nShield: Sword blocking shows as a substitute for the shield.\nAutoblock: Sword blocking always shows.")))
                    .binding(
                        defaults.selfMode,
                        () -> config.selfMode,
                        (selfMode) -> config.selfMode = selfMode
                    )
                    .controller((option) -> EnumControllerBuilder.create(option).enumClass(BlockingMode.class))
                    .build()
                )
                .option(BlockingItemPredicate.createOption(Binding.generic(defaults.selfPredicate, () -> config.selfPredicate, (selfPredicate) -> config.selfPredicate = selfPredicate)))
                .option(Option.<Boolean>createBuilder()
                    .name(Component.literal("Enabled in First Person"))
                    .description(OptionDescription.of(Component.literal("Shows sword blocking in first person.")))
                    .binding(
                        defaults.enabledInFirstPerson,
                        () -> config.enabledInFirstPerson,
                        (enabledInFirstPerson) -> config.enabledInFirstPerson = enabledInFirstPerson
                    )
                    .controller(TickBoxControllerBuilder::create)
                    .build()
                )
                .option(Option.<Boolean>createBuilder()
                    .name(Component.literal("Enabled in Third Person"))
                    .description(OptionDescription.of(Component.literal("Shows sword blocking in third person.")))
                    .binding(
                        defaults.enabledInThirdPerson,
                        () -> config.enabledInThirdPerson,
                        (enabledInThirdPerson) -> config.enabledInThirdPerson = enabledInThirdPerson
                    )
                    .controller(TickBoxControllerBuilder::create)
                    .build()
                )
                .build()
            );
            builder.category(ConfigCategory.createBuilder().name(Component.literal("Others"))
                .option(Option.<Boolean>createBuilder()
                    .name(Component.literal("Enabled on Other Players"))
                    .description(OptionDescription.of(Component.literal("Enables sword blocking features on other players.")))
                    .binding(
                        defaults.enabledOnOtherPlayers,
                        () -> config.enabledOnOtherPlayers,
                        (enabledOnOtherPlayers) -> config.enabledOnOtherPlayers = enabledOnOtherPlayers
                    )
                    .controller(BooleanControllerBuilder::create)
                    .build()
                )
                .option(Option.<BlockingMode>createBuilder()
                    .name(Component.literal("Blocking Mode"))
                    .description(OptionDescription.of(Component.literal("When sword blocking activates.\nShield: Sword blocking shows as a substitute for the shield.\nAutoblock: Sword blocking always shows.")))
                    .binding(
                        defaults.otherMode,
                        () -> config.otherMode,
                        (otherMode) -> config.otherMode = otherMode
                    )
                    .controller((option) -> EnumControllerBuilder.create(option).enumClass(BlockingMode.class))
                    .build()
                )
                .option(BlockingItemPredicate.createOption(Binding.generic(defaults.otherPredicate, () -> config.otherPredicate, (otherPredicate) -> config.otherPredicate = otherPredicate)))
                .build()
            );
            return builder;
        }).generateScreen(parent);
    }
}