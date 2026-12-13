package at.yedel.reminiscent.config;



import dev.isxander.yacl3.api.*;
import dev.isxander.yacl3.api.controller.BooleanControllerBuilder;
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
import java.util.function.Consumer;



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
    @SerialEntry public ShieldSwordBlockingConfig shieldSwordBlockingConfig = new ShieldSwordBlockingConfig();
    @SerialEntry public ClientSideAutoBlockConfig clientSideAutoBlockConfig = new ClientSideAutoBlockConfig();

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
            builder.category(ShieldSwordBlockingConfig.createCategory(config.shieldSwordBlockingConfig, defaults.shieldSwordBlockingConfig));
            builder.category(ClientSideAutoBlockConfig.createCategory(config.clientSideAutoBlockConfig, defaults.clientSideAutoBlockConfig));
            return builder;
        }).generateScreen(parent);
    }
}