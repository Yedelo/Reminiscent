package at.yedel.reminiscent.config;



import dev.isxander.yacl3.api.Binding;
import dev.isxander.yacl3.api.NameableEnum;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.controller.EnumControllerBuilder;
import net.minecraft.network.chat.Component;



public enum BlockingMode implements NameableEnum {
    CLASSIC,
    SHIELD,
    AUTOBLOCK;

    final Component displayName;

    BlockingMode() {
        displayName = Component.literal(name().charAt(0) + name().toLowerCase().substring(1));
    }

    @Override
    public Component getDisplayName() {
        return displayName;
    }
}
