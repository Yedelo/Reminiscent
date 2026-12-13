/*? if fabric {*/

package at.yedel.reminiscent.utils;



import at.yedel.reminiscent.config.ReminiscentConfig;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;



public class ReminiscentModMenu implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ReminiscentConfig::getScreen;
    }
}

/*?}*/
