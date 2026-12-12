/*? if fabric {*/

package at.yedel.reminiscen.utils;



import at.yedel.reminiscen.config.ReminiscenConfig;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;



public class ReminiscenModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ReminiscenConfig::getScreen;
    }
}

/*?}*/
