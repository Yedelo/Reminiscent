package at.yedel.reminiscen;



import at.yedel.reminiscen.config.ReminiscenConfig;
/*? if fabric {*/
import net.fabricmc.api.ClientModInitializer;
/*?} else if neoforge {*/
/*import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
    *//*?}*/



// Maud
/*? if neoforge */ //@Mod("reminiscen")
public class Reminiscen /*? if fabric {*/implements ClientModInitializer/*?}*/ {
	/*? if fabric {*/
	@Override
	public void onInitializeClient() {
		ReminiscenConfig.init();
	}
	/*?} elif neoforge {*/
	/*public Reminiscen(ModContainer container) {
		ReminiscenConfig.init();
		container.registerExtensionPoint(IConfigScreenFactory.class, (tainer, parent) -> ReminiscenConfig.getScreen(parent));
	}
	*//*?}*/
}