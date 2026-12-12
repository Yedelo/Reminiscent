/*? if fabric {*/
package at.yedel.reminiscen.utils;



import at.yedel.reminiscen.config.ReminiscenConfig;
import org.polyfrost.oneconfig.api.toggle.v1.ModToggle;



public class ReminiscenModToggle implements ModToggle {
    @Override
    public boolean isEnabled() {
        return ReminiscenConfig.getInstance().enabled;
    }

    @Override
    public void setEnabled(boolean enabled) {
        ReminiscenConfig.getInstance().enabled = enabled;
        ReminiscenConfig.HANDLER.save();
    }
}/*?}*/