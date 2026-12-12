/*? if fabric {*/
package at.yedel.advantimations.utils;



import at.yedel.advantimations.config.AdvantimationsConfig;
import org.polyfrost.oneconfig.api.toggle.v1.ModToggle;



public class AdvantimationsModToggle implements ModToggle {
    @Override
    public boolean isEnabled() {
        return AdvantimationsConfig.getInstance().enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        AdvantimationsConfig.getInstance().enabled = enabled;
        AdvantimationsConfig.HANDLER.save();
    }
}/*?}*/