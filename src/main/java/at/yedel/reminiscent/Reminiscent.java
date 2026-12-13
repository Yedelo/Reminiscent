package at.yedel.reminiscent;



import at.yedel.reminiscent.config.ReminiscentConfig;
/*? if fabric {*/
import net.fabricmc.api.ClientModInitializer;
/*?} else if neoforge {*/
/*import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
    *//*?}*/



// Maud
/*? if neoforge */ //@Mod("reminiscent")
public class Reminiscent /*? if fabric {*/implements ClientModInitializer/*?}*/ {
	/*? if fabric {*/
	@Override
	public void onInitializeClient() {
		ReminiscentConfig.init();
	}
	/*?} elif neoforge {*/
	/*public Reminiscent(ModContainer container) {
		ReminiscentConfig.init();
		container.registerExtensionPoint(IConfigScreenFactory.class, (tainer, parent) -> ReminiscentConfig.getScreen(parent));
	}
	*//*?}*/
}